
package com.expenseanalyzer.backend;

import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@Service
public class GeminiService {

    private final Client client;

    private static final String MODEL_NAME = "gemini-3.5-flash-lite";

    public GeminiService() {
        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY environment variable is not set."
            );
        }

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public String analyzeSpending(String expenseData) {

        if (expenseData == null || expenseData.isBlank()) {
            throw new IllegalArgumentException(
                    "No expense data was provided for analysis."
            );
        }

        String prompt = """
                You are a personal finance assistant for SpendWise.

                Analyze only the expense data provided below.
                Do not invent missing transactions or amounts.

                Expense data:
                %s

                Provide a concise and easy-to-understand analysis:

                1. Highest spending category
                2. Total spending observation
                3. Spending pattern
                4. Two practical suggestions
                5. One short saving tip

                Use Indian Rupees (₹) for amounts.
                Do not make investment recommendations.
                """.formatted(expenseData);

        try {
            GenerateContentResponse response =
                    client.models.generateContent(
                            MODEL_NAME,
                            prompt,
                            null
                    );

            String result = response.text();

            if (result == null || result.isBlank()) {
                throw new IllegalStateException(
                        "Gemini returned an empty response."
                );
            }

            return result;

        } catch (Exception e) {
            System.err.println(
                    "Gemini API error: "
                    + e.getClass().getSimpleName()
                    + ": "
                    + e.getMessage()
            );

            throw new IllegalStateException(
                    "Gemini analysis failed. Check backend logs and API configuration.",
                    e
            );
        }
    }
}
