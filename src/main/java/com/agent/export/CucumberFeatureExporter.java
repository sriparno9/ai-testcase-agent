package com.agent.export;

import com.agent.model.TestCase;
import com.agent.model.TestStep;
import com.agent.model.TestSuite;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CucumberFeatureExporter {

    public void export(TestSuite suite, Path ticketDir) throws Exception {
        Path featureDir = ticketDir.resolve("features");
        Files.createDirectories(featureDir);

        String reqId = ManualTestCaseExporter.sanitize(suite.requirementId(), "REQ");
        List<TestCase> cases = suite.testCases() == null ? List.of() : suite.testCases();

        int index = 1;
        for (TestCase tc : cases) {
            String tcId = (tc.tcId() == null || tc.tcId().isBlank())
                    ? String.format("TC%02d", index)
                    : ManualTestCaseExporter.sanitize(tc.tcId(), String.format("TC%02d", index));
            String slug = ManualTestCaseExporter.truncate(ManualTestCaseExporter.sanitize(
                    (tc.fileSlug() != null && !tc.fileSlug().isBlank()) ? tc.fileSlug() : tc.title(),
                    "TestCase"), 45);

            StringBuilder sb = new StringBuilder();
            sb.append("Feature: ").append(reqId).append(" - ").append(tc.title()).append("\n\n");

            if (tc.coveredAcs() != null && !tc.coveredAcs().isEmpty()) {
                sb.append("  ");
                for (String ac : tc.coveredAcs()) {
                    sb.append("@").append(ac.replaceAll("\\s+", "")).append(" ");
                }
                sb.append("\n");
            }

            sb.append("  Scenario: ").append(tcId).append(" - ").append(tc.title()).append("\n");

            if (tc.preconditions() != null) {
                for (int i = 0; i < tc.preconditions().size(); i++) {
                    String kw = (i == 0) ? "    Given " : "    And ";
                    sb.append(kw).append(tc.preconditions().get(i)).append("\n");
                }
            }

            if (tc.steps() != null) {
                for (TestStep step : tc.steps()) {
                    if (step.action() != null && !step.action().isBlank()) {
                        sb.append("    When ").append(step.action().replace("\n", " ")).append("\n");
                    }
                    if (step.expectedResult() != null && !step.expectedResult().isBlank()) {
                        for (String line : step.expectedResult().split("\\R")) {
                            if (!line.isBlank()) {
                                sb.append("    Then ").append(line.trim()).append("\n");
                            }
                        }
                    }
                }
            }

            Path outPath = featureDir.resolve(reqId + "_" + tcId + "_" + slug + ".feature");
            Files.writeString(outPath, sb.toString(), StandardCharsets.UTF_8);
            index++;
        }
    }
}