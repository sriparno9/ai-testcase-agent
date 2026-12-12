package com.agent.ai;

import com.agent.input.JiraFetcher;
import com.agent.input.PdfReader;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

public class InputTools {
    private final JiraFetcher jira = new JiraFetcher();
    private final PdfReader pdf = new PdfReader();

    @Tool("Fetches user story details and acceptance criteria from Jira using a ticket key like QA-1")
    public String getJiraStory(
            @P(name = "ticketKey", description = "The Jira issue key, for example QA-1") String ticketKey) throws Exception {
        return jira.fetchTicketText(ticketKey);
    }

    @Tool("Extracts requirement text from a local PRD PDF file given its file path")
    public String getPrdFromPdf(
            @P(name = "filePath", description = "Path to the local PDF file") String filePath) throws Exception {
        return pdf.readPdf(filePath);
    }
}