package com.agent.export;

import com.agent.model.DatasetEntry;
import com.agent.model.TestCase;
import com.agent.model.TestStep;
import com.agent.model.TestSuite;
import com.opencsv.CSVWriter;

import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ManualTestCaseExporter {

    public List<Path> export(TestSuite suite, Path ticketDir) throws Exception {
        Path datasetDir = ticketDir.resolve("dataset");
        Files.createDirectories(ticketDir);
        Files.createDirectories(datasetDir);

        String reqId = sanitize(suite.requirementId(), "REQ");
        List<Path> createdCsvFiles = new ArrayList<>();

        // 1. Write compact .spec.txt audit file (AC mapping + steps + datasets + open questions)
        writeSpecFile(suite, ticketDir.resolve(reqId + ".spec.txt"));

        // 2. Write one CSV + one dataset CSV per TestCase
        int index = 1;
        for (TestCase tc : safeList(suite.testCases())) {
            String tcId = (tc.tcId() == null || tc.tcId().isBlank())
                    ? String.format("TC%02d", index)
                    : sanitize(tc.tcId(), String.format("TC%02d", index));
            String slug = truncate(sanitize(
                    (tc.fileSlug() != null && !tc.fileSlug().isBlank()) ? tc.fileSlug() : tc.title(),
                    "TestCase"), 45);

            String baseFileName = reqId + "_" + tcId + "_" + slug + ".csv";
            Path tcCsvPath = ticketDir.resolve(baseFileName);
            Path datasetCsvPath = datasetDir.resolve("dataset_" + baseFileName);

            writeTestCaseCsv(tc, tcCsvPath);
            writeDatasetCsv(tc, datasetCsvPath);
            createdCsvFiles.add(tcCsvPath);
            index++;
        }

        return createdCsvFiles;
    }

    private void writeTestCaseCsv(TestCase tc, Path path) throws Exception {
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            bw.write('\uFEFF'); // UTF-8 BOM so Excel opens umlauts/special characters cleanly
            try (CSVWriter writer = new CSVWriter(bw)) {
                writer.writeNext(new String[]{"Action", "Data", "Expected Result"});
                for (TestStep step : safeList(tc.steps())) {
                    writer.writeNext(new String[]{
                            safe(step.action()),
                            safe(step.data()),
                            safe(step.expectedResult())
                    });
                }
            }
        }
    }

    private void writeDatasetCsv(TestCase tc, Path path) throws Exception {
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            bw.write('\uFEFF');
            try (CSVWriter writer = new CSVWriter(bw)) {
                writer.writeNext(new String[]{"Parameter", "Value"});
                for (DatasetEntry entry : safeList(tc.dataset())) {
                    writer.writeNext(new String[]{
                            safe(entry.placeholder()),
                            safe(entry.value())
                    });
                }
            }
        }
    }

    private void writeSpecFile(TestSuite suite, Path path) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REQUIREMENT: ").append(safe(suite.requirementId())).append(" ===\n\n");

        for (TestCase tc : safeList(suite.testCases())) {
            sb.append("=== ").append(safe(tc.tcId())).append(": ").append(safe(tc.title())).append(" ===\n");
            sb.append("Covered ACs: ").append(String.join(", ", safeList(tc.coveredAcs()))).append("\n");
            if (!safeList(tc.preconditions()).isEmpty()) {
                sb.append("Preconditions:\n");
                for (String p : tc.preconditions()) {
                    sb.append("  - ").append(p).append("\n");
                }
            }
            sb.append("\nSteps:\n");
            int stepNum = 1;
            for (TestStep step : safeList(tc.steps())) {
                sb.append("  ").append(stepNum++).append(". Action: ").append(safe(step.action())).append("\n");
                if (!safe(step.data()).isBlank()) {
                    sb.append("     Data: ").append(step.data()).append("\n");
                }
                sb.append("     Expected: ").append(safe(step.expectedResult()).replace("\n", "\n               ")).append("\n");
            }
            if (!safeList(tc.dataset()).isEmpty()) {
                sb.append("\n=== DATA ===\n");
                for (DatasetEntry d : tc.dataset()) {
                    sb.append("  ").append(safe(d.placeholder())).append(" = ").append(safe(d.value())).append("\n");
                }
            }
            sb.append("\n------------------------------------------------------------\n\n");
        }

        if (!safeList(suite.openQuestions()).isEmpty()) {
            sb.append("=== OPEN QUESTIONS ===\n");
            for (String q : suite.openQuestions()) {
                sb.append("  - ").append(q).append("\n");
            }
        }

        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }

    public static String sanitize(String input, String fallback) {
        if (input == null || input.isBlank()) return fallback;
        String cleaned = input.trim().replaceAll("[^a-zA-Z0-9-]+", "_").replaceAll("_+", "_");
        cleaned = cleaned.replaceAll("^_+|_+$", "");
        return cleaned.isBlank() ? fallback : cleaned;
    }

    public static String truncate(String s, int maxLen) {
        return s.length() <= maxLen ? s : s.substring(0, maxLen).replaceAll("_+$", "");
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private static <T> List<T> safeList(List<T> list) {
        return list == null ? List.of() : list;
    }
}