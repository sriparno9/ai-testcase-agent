package com.agent.model;

import java.util.List;

public record TestCase(
        String tcId,                 // e.g. TC01, TC02
        String title,                // Short descriptive title
        String fileSlug,             // Underscore filename slug, e.g. Export_standard_checklist
        List<String> coveredAcs,     // e.g. ["AC1", "AC2", "AC3"]
        List<String> preconditions,  // Setup needed before Step 1
        List<TestStep> steps,        // Ordered Action / Data / Expected Result rows
        List<DatasetEntry> dataset   // Every ${...} placeholder used in this TC
) {}