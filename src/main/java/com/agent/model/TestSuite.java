package com.agent.model;

import java.util.List;

public record TestSuite(
        String requirementId,        // Exact Jira key (e.g. QA-1) or document name
        List<TestCase> testCases,
        List<String> openQuestions   // Ambiguities or missing UI texts found in the story
) {}