package com.mediconnect.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Service
@Slf4j
public class AiService {

    @Value("${groq.api-key:}")
    private String groqApiKey;

    @Value("${groq.api-url}")
    private String groqApiUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String chatWithAi(String userMessage) {
        // If no Groq API key or using placeholder, return a mock response
        if (groqApiKey == null || groqApiKey.isEmpty() || groqApiKey.contains("placeholder")) {
            return getMockAiResponse(userMessage);
        }

        try {
            Map<String, Object> request = new HashMap<>();
            request.put("model", "mixtral-8x7b-32768");
            request.put("messages", List.of(
                    Map.of("role", "user", "content", userMessage)
            ));
            request.put("temperature", 0.7);
            request.put("max_tokens", 1024);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + groqApiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            Map<String, Object> response = restTemplate.postForObject(groqApiUrl, entity, Map.class);

            // Extract message from response
            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    return (String) message.get("content");
                }
            }

            return getMockAiResponse(userMessage);
        } catch (Exception e) {
            log.error("Error calling Groq API", e);
            return getMockAiResponse(userMessage);
        }
    }

    public String analyzeSymptoms(String symptoms) {
        String prompt = "As a medical AI assistant, analyze these symptoms and provide preliminary insights: " + symptoms;
        return chatWithAi(prompt);
    }

    public String getHealthAdvice(String topic) {
        String prompt = "Provide general health advice about: " + topic;
        return chatWithAi(prompt);
    }

    private String getMockAiResponse(String userMessage) {
        if (userMessage.toLowerCase().contains("symptom")) {
            return "Based on your symptoms, I'd recommend consulting with a healthcare professional for proper diagnosis. " +
                   "In the meantime, ensure adequate rest, hydration, and monitor any changes in your condition.";
        } else if (userMessage.toLowerCase().contains("health")) {
            return "Maintaining good health requires a balanced diet, regular exercise, adequate sleep, and stress management. " +
                   "Consider consulting with healthcare professionals for personalized advice.";
        }
        return "I'm here to help with health-related queries. Please describe your symptoms or health concerns, " +
               "and I'll provide guidance. Remember to consult with a real doctor for serious medical issues.";
    }
}
