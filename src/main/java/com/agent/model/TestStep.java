package com.agent.model;

public record TestStep(
        String action,          // Step performed by the tester (can use ${placeholder} tokens)
        String data,            // Input data for this step (empty string "" if none)
        String expectedResult   // Expected outcome(s); use \n for multiple checks in one step
) {}