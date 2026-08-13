package com.nidhi.extractor;

import java.io.IOException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ContactExtractor {
    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ContactExtractor(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    public Contact extract(String input)
            throws IOException, InterruptedException {

        String response = geminiClient.generate(input);

        JsonNode root = objectMapper.readTree(response);

        String extractedJson = root
                .get("candidates")
                .get(0)
                .get("content")
                .get("parts")
                .get(0)
                .get("text")
                .asText();

        Contact contact = objectMapper.readValue(
                extractedJson,
                Contact.class);

        return contact;
    }
}
