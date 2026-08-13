package com.nidhi.extractor;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeminiClient {

    private static final String SYSTEM_INSTRUCTION = """
            You are a precise data extraction assistant.

            Extract the person's name, email, and phone number from the given text.

            Always respond with only valid JSON in this exact format:
            {
              "name": "<name or null>",
              "email": "<email or null>",
              "phone": "<phone or null>"
            }

            Rules:
            - Use null (not the string "null") when a field is missing.
            - If multiple emails or phones are present, pick the most complete/primary one.
            - Do not add any extra text, markdown, or explanation outside the JSON.
            - Keep the JSON keys exactly as shown: name, email, phone.
            """;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeminiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public String generate(String prompt)
            throws IOException, InterruptedException {

        String apiKey = System.getenv("GEMINI_API_KEY");

        Map<String, Object> systemInstruction = new HashMap<>();

        systemInstruction.put(
                "parts",
                List.of(
                        Map.of("text", SYSTEM_INSTRUCTION)));

        Map<String, Object> userContent = new HashMap<>();

        userContent.put(
                "parts",
                List.of(
                        Map.of("text", prompt)));

        Map<String, Object> request = new HashMap<>();

        request.put("system_instruction", systemInstruction);
        request.put("contents", List.of(userContent));

        String requestBody = objectMapper.writeValueAsString(request);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.6-flash:generateContent"))
                .header("x-goog-api-key", apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString());

        return response.body();
    }
}