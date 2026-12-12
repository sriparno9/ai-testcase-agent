package com.agent;

import com.agent.ai.InputTools;
import com.agent.ai.TestCaseGeneratorAgent;
import com.agent.export.CucumberFeatureExporter;
import com.agent.export.ManualTestCaseExporter;
import com.agent.model.TestCase;
import com.agent.model.TestSuite;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.Capability;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatRequestParameters;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        String apiKey = System.getenv("GROQ_API_KEY");

        // 1. Fetcher model (Tools ONLY, plain text output)
        ChatModel fetcherModel = OpenAiChatModel.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .apiKey(apiKey)
                .modelName("openai/gpt-oss-20b")
                .maxCompletionTokens(4096)
                .timeout(Duration.ofSeconds(120))
                .temperature(0.0)
                .defaultRequestParameters(OpenAiChatRequestParameters.builder()
                        .reasoningEffort("low")
                        .build())
                .build();

        // 2. Generator model (Strict JSON schema ONLY, no tools)
        ChatModel generatorModel = OpenAiChatModel.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .apiKey(apiKey)
                .modelName("openai/gpt-oss-120b")
                .maxCompletionTokens(16384)
                .timeout(Duration.ofSeconds(120))
                .temperature(0.2)
                .supportedCapabilities(Capability.RESPONSE_FORMAT_JSON_SCHEMA)
                .strictJsonSchema(true)
                .defaultRequestParameters(OpenAiChatRequestParameters.builder()
                        .reasoningEffort("low")
                        .build())
                .build();

        // 3. Reviewer model (Strict JSON schema ONLY, separate 8K TPM quota)
        ChatModel reviewerModel = OpenAiChatModel.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .apiKey(apiKey)
                .modelName("openai/gpt-oss-20b")
                .maxCompletionTokens(16384)
                .timeout(Duration.ofSeconds(120))
                .temperature(0.2)
                .supportedCapabilities(Capability.RESPONSE_FORMAT_JSON_SCHEMA)
                .strictJsonSchema(true)
                .defaultRequestParameters(OpenAiChatRequestParameters.builder()
                        .reasoningEffort("low")
                        .build())
                .build();

        TestCaseGeneratorAgent fetcherAgent = AiServices.builder(TestCaseGeneratorAgent.class)
                .chatModel(fetcherModel)
                .tools(new InputTools())
                .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
                .build();

        TestCaseGeneratorAgent generatorAgent = AiServices.builder(TestCaseGeneratorAgent.class)
                .chatModel(generatorModel)
                .build();

        TestCaseGeneratorAgent reviewerAgent = AiServices.builder(TestCaseGeneratorAgent.class)
                .chatModel(reviewerModel)
                .build();

        String instruction;
        if (args.length > 0) {
            instruction = String.join(" ", args);
        } else {
            Scanner sc = new Scanner(System.in);
            System.out.println("Enter prompt (e.g., 'Generate tests for Jira ticket QA-3' or 'Generate tests for sample-prd.pdf'):");
            instruction = sc.nextLine();
        }

        // 5. Stage 1: Fetch full user story + ACs
        System.out.println("Fetcher agent is retrieving the user story and Acceptance Criteria...");
        String requirementText = fetcherAgent.fetchRequirement(instruction);

        // 6. Stage 2: Group ACs into end-to-end step-based TestCases + Datasets
        System.out.println("Generator agent is grouping ACs into end-to-end test cases...");
        TestSuite draftSuite = generatorAgent.generateTestSuite(requirementText);
        System.out.println("Draft generated: " + draftSuite.testCases().size() + " end-to-end test cases.");

        // 7. Stage 3: QA Reviewer audit (safe fallback if skipped)
        TestSuite finalSuite = draftSuite;
        try {
            System.out.println("QA Reviewer agent is auditing AC coverage and datasets...");
            String draftJson = new ObjectMapper().writeValueAsString(draftSuite);
            TestSuite reviewed = reviewerAgent.reviewAndImprove(requirementText, draftJson);
            if (reviewed != null && reviewed.testCases() != null && !reviewed.testCases().isEmpty()) {
                finalSuite = reviewed;
            }
        } catch (Exception e) {
            System.out.println("Reviewer skipped (" + e.getClass().getSimpleName() + "); exporting draft suite directly.");
        }

        // 8. Export per-ticket folder: .spec.txt, 1 CSV per TC, 1 dataset CSV per TC, 1 .feature per TC
        String rawId = (finalSuite.requirementId() != null && !finalSuite.requirementId().isBlank())
                ? finalSuite.requirementId()
                : draftSuite.requirementId();
        String safeReqId = ManualTestCaseExporter.sanitize(rawId, "REQ_" + System.currentTimeMillis());

        Path ticketDir = Path.of("output", "Generated", safeReqId);
        List<Path> csvFiles = new ManualTestCaseExporter().export(finalSuite, ticketDir);
        new CucumberFeatureExporter().export(finalSuite, ticketDir);

        // 9. Print summary table + Open Questions
        System.out.println("\nOutput folder: " + ticketDir.toAbsolutePath());
        System.out.printf("%-6s | %-20s | %-40s | %s%n", "TC", "Covered ACs", "Title", "CSV File");
        System.out.println("-".repeat(115));

        List<TestCase> cases = finalSuite.testCases();
        for (int i = 0; i < cases.size(); i++) {
            TestCase tc = cases.get(i);
            String acs = (tc.coveredAcs() == null) ? "" : String.join(", ", tc.coveredAcs());
            String csvName = (i < csvFiles.size()) ? csvFiles.get(i).getFileName().toString() : "";
            System.out.printf("%-6s | %-20s | %-40s | %s%n",
                    tc.tcId(),
                    ManualTestCaseExporter.truncate(acs, 20),
                    ManualTestCaseExporter.truncate(tc.title(), 40),
                    csvName);
        }

        if (finalSuite.openQuestions() != null && !finalSuite.openQuestions().isEmpty()) {
            System.out.println("\nOpen Questions:");
            for (String q : finalSuite.openQuestions()) {
                System.out.println("  - " + q);
            }
        }
    }
}