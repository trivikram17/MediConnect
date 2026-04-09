package com.mediconnect.controller;

import com.mediconnect.service.AiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@Slf4j
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> request) {
        try {
            String userMessage = request.get("message");
            String response = aiService.chatWithAi(userMessage);
            return ResponseEntity.ok(Map.of("response", response));
        } catch (Exception e) {
            log.error("Error in chat", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/symptom-analyzer")
    public ResponseEntity<Map<String, String>> analyzeSymptoms(@RequestBody Map<String, String> request) {
        try {
            String symptoms = request.get("symptoms");
            String analysis = aiService.analyzeSymptoms(symptoms);
            return ResponseEntity.ok(Map.of("analysis", analysis));
        } catch (Exception e) {
            log.error("Error analyzing symptoms", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/health-advice")
    public ResponseEntity<Map<String, String>> getHealthAdvice(@RequestBody Map<String, String> request) {
        try {
            String topic = request.get("topic");
            String advice = aiService.getHealthAdvice(topic);
            return ResponseEntity.ok(Map.of("advice", advice));
        } catch (Exception e) {
            log.error("Error getting health advice", e);
            return ResponseEntity.status(500).build();
        }
    }
}
