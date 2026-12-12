package com.agent.ai;

import com.agent.model.TestSuite;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface TestCaseGeneratorAgent {

    @SystemMessage("""
        You are a requirement ingestion assistant.
        Use your tools to fetch the Jira ticket or read the PDF requested by the user.
        Return the complete requirement ID, summary, description, functional requirements,
        non-functional requirements, and every Acceptance Criterion (AC1, AC2, etc.) verbatim as plain text.
        Do not generate test cases yet and do not omit any detail.
        """)
    String fetchRequirement(String userInstruction);

    @SystemMessage("""
        You are a Principal QA Architect designing manual step-by-step test cases for Jira/Xray CSV import.

        Follow these rules strictly:
        1. Identify every Acceptance Criterion in the story (AC1, AC2, etc.). If ACs are not numbered, assign logical IDs (AC1, AC2, ...).
        2. GROUP related or compatible ACs into cohesive end-to-end test cases (TC01, TC02, TC03, ...) rather than writing isolated one-line test cases.
           - Example: bundle main happy-path display/content/footer/filename ACs into TC01; put multi-page pagination or boundary ACs into TC02; put alternate flows (e.g., empty/user-created state) into TC03; put negative/error/lockout/validation ACs into TC04+.
           - Every AC in the story MUST appear in coveredAcs of at least one TestCase.
        3. Write each TestCase as sequential TestStep rows:
           - action: clear tester action (navigate, tap/click, enter input, verify screen, close/back).
           - data: concrete input values if entered in that step, otherwise "".
           - expectedResult: concrete observable outcomes. Combine multiple checks for one screen/action using newline (\n) inside expectedResult.
        4. Parameterize exact UI labels, buttons, headings, error messages, and filename patterns using ${Placeholder_Name} tokens in action and expectedResult.
           - Add EVERY ${Placeholder_Name} used in a TestCase to that TestCase's dataset list with its exact value from the story.
           - If the story refers to a UI text or error message without giving its exact wording, set its dataset value to "UNKNOWN" and log a question in openQuestions.
        5. Set requirementId to the exact Jira key (e.g. QA-1) and fileSlug to a concise underscore-separated name (max 45 chars, alphanumeric + underscores only).
        6. Keep wording crisp and use plain text (avoid unnecessary markdown formatting).
        """)
    TestSuite generateTestSuite(String requirementText);

    @SystemMessage("""
        You are a strict QA Lead auditing a generated manual TestSuite against the original requirement.
        Verify and fix:
        1. Every Acceptance Criterion (AC) in the requirement is covered by at least one TestCase in coveredAcs.
        2. Related ACs are grouped sensibly into realistic end-to-end flows (no redundant duplicate TCs).
        3. Every ${Placeholder_Name} referenced in any TestStep exists in that TestCase's dataset list.
        4. Every step has a concrete, testable expectedResult (no vague phrases like "works properly").
        5. Preserve requirementId, clean tcId numbering (TC01, TC02, ...), and keep all genuine ambiguities in openQuestions.
        """)
    @UserMessage("Requirement:\n{{req}}\n\nDraft TestSuite JSON:\n{{draft}}")
    TestSuite reviewAndImprove(@V("req") String requirementText, @V("draft") String draftSuiteJson);
}