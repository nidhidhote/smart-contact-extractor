package com.nidhi.extractor;

import java.io.IOException;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) throws IOException, InterruptedException {
        String input = """
                Hi, my name is Rahul Sharma.
                You can reach me at rahul.sharma@gmail.com.
                My phone number is +91 9876543210.
                """;
        System.out.println("input " + input);
        GeminiClient geminiClient = new GeminiClient();
        ContactExtractor extractor = new ContactExtractor(geminiClient);
        Contact contact = extractor.extract(input);
        System.out.println("Extracted text\n");
        System.out.println(contact.getName());
        System.out.println(contact.getEmailString());
        System.out.println(contact.getPhoneNumber());
    }
}
