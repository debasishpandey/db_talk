package org.dbtalk.dbtalkbackend.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiService {

    @Value("${groq.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String generateSql(String userQuery) {
        System.out.println(userQuery);
        String url = "https://api.groq.com/openai/v1/chat/completions";

        Map<String, Object> request = new HashMap<>();
        request.put("model", "llama-3.1-8b-instant");

        List<Map<String, String>> messages = new ArrayList<>();

        messages.add(Map.of(
                "role", "system",
                "content", "You are an AI that converts natural language to SQL. Only return SQL query. No explanation."
        ));

        messages.add(Map.of(
                "role", "user",
                "content", userQuery
        ));

        request.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        try {
            Map response = restTemplate.postForObject(url, entity, Map.class);

            System.out.println("FULL RESPONSE: " + response);

            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");

            return message.get("content").toString();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AI API failed: " + e.getMessage());
        }
    }
}