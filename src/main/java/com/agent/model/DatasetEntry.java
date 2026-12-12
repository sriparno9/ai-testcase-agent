package com.agent.model;

public record DatasetEntry(
        String placeholder,     // e.g. ${Button_Submit}
        String value            // Exact UI text or test value from the story, or "UNKNOWN" if missing
) {}