package com.agent.input;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class JiraFetcher {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public String fetchTicketText(String ticketKey) throws Exception {
        String baseUrl = System.getenv("JIRA_BASE_URL");
        String auth = System.getenv("JIRA_EMAIL") + ":" + System.getenv("JIRA_API_TOKEN");
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));

        // 1. Build the GET request (like typing the URL in a browser + logging in)
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/api/3/issue/" + ticketKey))
                .header("Authorization", "Basic " + encodedAuth)
                .header("Accept", "application/json")
                .GET()
                .build();

        // 2. Send request and get response
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Jira Error " + response.statusCode() + ": " + response.body());
        }

        // 3. Pull out the Summary and Description fields from the JSON
        JsonNode fields = mapper.readTree(response.body()).path("fields");
        String summary = fields.path("summary").asText();
        String description = fields.path("description").toString(); // LLM reads Jira JSON directly

        return "Ticket: " + ticketKey + "\nSummary: " + summary + "\nDetails: " + description;
    }
}