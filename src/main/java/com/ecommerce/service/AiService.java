package com.ecommerce.service;

import com.ecommerce.model.AiChatHistory;
import com.ecommerce.repository.AiChatHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiService {

    private final AiChatHistoryRepository chatHistoryRepository;

    @Value("${app.huggingface.api-key}")
    private String hfApiKey;

    @Value("${app.huggingface.base-url}")
    private String hfBaseUrl;

    private static final String MODEL = "mistralai/Mistral-7B-Instruct-v0.2";

    // ── Chat Assistant ────────────────────────────────────────────────────────
    public Map<String, Object> chat(String userId, String message, String sessionId) {
        String sid = sessionId != null ? sessionId : UUID.randomUUID().toString();

        AiChatHistory session = chatHistoryRepository
                .findByUserIdAndSessionIdAndFeatureType(userId, sid, "chatbot")
                .orElseGet(() -> {
                    AiChatHistory s = new AiChatHistory();
                    s.setUserId(userId);
                    s.setSessionId(sid);
                    s.setFeatureType("chatbot");
                    return chatHistoryRepository.save(s);
                });

        List<AiChatHistory.Message> history = session.getMessages();
        String reply = callHuggingFace(buildChatPrompt(message, history));

        AiChatHistory.Message userMsg = new AiChatHistory.Message();
        userMsg.setRole("user");
        userMsg.setContent(message);

        AiChatHistory.Message assistantMsg = new AiChatHistory.Message();
        assistantMsg.setRole("assistant");
        assistantMsg.setContent(reply);

        session.getMessages().add(userMsg);
        session.getMessages().add(assistantMsg);
        session.setTotalTokensUsed(session.getTotalTokensUsed() + (message.length() + reply.length()) / 4);
        chatHistoryRepository.save(session);

        return Map.of("reply", reply, "sessionId", sid, "model", MODEL,
                "messageCount", session.getMessages().size());
    }

    // ── Style Recommendation ──────────────────────────────────────────────────
    public Map<String, Object> styleRecommend(String userId, String prompt, String occasion, String gender) {
        String fullPrompt = String.format(
                "[INST] You are a professional fashion stylist. A %s customer needs style advice.\n" +
                "Occasion: %s\nRequest: %s\n\n" +
                "Provide a concise outfit recommendation with: top wear, bottom wear, footwear, accessories, and color palette. [/INST]",
                gender != null ? gender : "unisex",
                occasion != null ? occasion : "general",
                prompt
        );

        String recommendation = callHuggingFace(fullPrompt);

        AiChatHistory log = new AiChatHistory();
        log.setUserId(userId);
        log.setSessionId(UUID.randomUUID().toString());
        log.setFeatureType("style_recommendation");
        AiChatHistory.Message um = new AiChatHistory.Message(); um.setRole("user"); um.setContent(prompt);
        AiChatHistory.Message am = new AiChatHistory.Message(); am.setRole("assistant"); am.setContent(recommendation);
        log.getMessages().add(um);
        log.getMessages().add(am);
        chatHistoryRepository.save(log);

        return Map.of("recommendation", recommendation, "model", MODEL, "prompt", prompt,
                "occasion", occasion != null ? occasion : "", "gender", gender != null ? gender : "unisex");
    }

    // ── Size Predictor (algorithmic — no API needed) ──────────────────────────
    public Map<String, Object> predictSize(double height, double weight, Double chest,
                                            Double waist, Double hips, String gender) {
        double bmi = weight / Math.pow(height / 100.0, 2);

        String topSize;
        if (chest != null) {
            if (chest < 84) topSize = "XS";
            else if (chest < 92) topSize = "S";
            else if (chest < 100) topSize = "M";
            else if (chest < 108) topSize = "L";
            else if (chest < 116) topSize = "XL";
            else topSize = "XXL";
        } else {
            if (bmi < 18.5) topSize = "XS";
            else if (bmi < 21) topSize = "S";
            else if (bmi < 24) topSize = "M";
            else if (bmi < 27) topSize = "L";
            else if (bmi < 30) topSize = "XL";
            else topSize = "XXL";
        }

        String bottomSize;
        if (waist != null) {
            bottomSize = String.valueOf((int) Math.round(waist / 2.54));
        } else {
            if (bmi < 18.5) bottomSize = "male".equals(gender) ? "28" : "26";
            else if (bmi < 21) bottomSize = "male".equals(gender) ? "30" : "28";
            else if (bmi < 24) bottomSize = "male".equals(gender) ? "32" : "30";
            else if (bmi < 27) bottomSize = "male".equals(gender) ? "34" : "32";
            else bottomSize = "male".equals(gender) ? "36" : "34";
        }

        int shoeNum = (int) Math.round("male".equals(gender) ? height / 16.7 : height / 17.5);
        String shoeSize = String.valueOf(Math.max(6, Math.min(shoeNum, "male".equals(gender) ? 14 : 12)));

        String bmiCategory = bmi < 18.5 ? "Underweight" : bmi < 25 ? "Normal" : bmi < 30 ? "Overweight" : "Obese";

        return Map.of("topSize", topSize, "bottomSize", bottomSize, "shoeSize", shoeSize,
                "bmi", String.format("%.1f", bmi), "bmiCategory", bmiCategory,
                "confidence", "85%", "note", "Sizes may vary by brand. Try before you buy!");
    }

    public List<AiChatHistory> getChatHistory(String userId) {
        return chatHistoryRepository.findByUserIdAndFeatureType(userId, "chatbot");
    }

    public void deleteChatSession(String userId, String sessionId) {
        chatHistoryRepository.findByUserIdAndSessionIdAndFeatureType(userId, sessionId, "chatbot")
                .ifPresent(chatHistoryRepository::delete);
    }

    public Map<String, Object> getAnalytics() {
        long chatCount = chatHistoryRepository.countByFeatureType("chatbot");
        long styleCount = chatHistoryRepository.countByFeatureType("style_recommendation");
        long sizeCount = chatHistoryRepository.countByFeatureType("size_predictor");
        return Map.of("usage", Map.of("chatbot", chatCount, "styleRecommendation", styleCount, "sizePredictor", sizeCount));
    }

    // ── Internal: Call Hugging Face API ──────────────────────────────────────
    private String callHuggingFace(String prompt) {
        try {
            WebClient client = WebClient.builder()
                    .baseUrl(hfBaseUrl)
                    .defaultHeader("Authorization", "Bearer " + hfApiKey)
                    .defaultHeader("Content-Type", "application/json")
                    .build();

            Map<String, Object> requestBody = Map.of(
                    "inputs", prompt,
                    "parameters", Map.of("max_new_tokens", 300, "temperature", 0.7, "return_full_text", false)
            );

            Object result = client.post()
                    .uri("/" + MODEL)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .timeout(Duration.ofSeconds(30))
                    .onErrorResume(e -> Mono.just(List.of(Map.of("generated_text", getFallbackResponse(prompt)))))
                    .block();

            if (result instanceof List<?> list && !list.isEmpty()) {
                Object first = list.get(0);
                if (first instanceof Map<?, ?> map && map.containsKey("generated_text")) {
                    return ((String) map.get("generated_text")).trim();
                }
            }
            return getFallbackResponse(prompt);
        } catch (Exception e) {
            return getFallbackResponse(prompt);
        }
    }

    private String buildChatPrompt(String message, List<AiChatHistory.Message> history) {
        StringBuilder sb = new StringBuilder("[INST] You are a helpful AI shopping assistant for a fashion e-commerce platform. ");
        sb.append("Help customers with product recommendations, rental advice, size guidance, and order questions.\n\n");
        int start = Math.max(0, history.size() - 8);
        for (int i = start; i < history.size(); i++) {
            AiChatHistory.Message m = history.get(i);
            sb.append("user".equals(m.getRole()) ? "Customer: " : "Assistant: ").append(m.getContent()).append("\n");
        }
        sb.append("Customer: ").append(message).append(" [/INST]");
        return sb.toString();
    }

    private String getFallbackResponse(String prompt) {
        String lower = prompt.toLowerCase();
        if (lower.contains("size")) return "I recommend checking our Size Predictor tool for personalized size recommendations!";
        if (lower.contains("rent")) return "We offer flexible rentals from 1–30 days. Premium members get 20% off all rentals!";
        if (lower.contains("return")) return "Returns are easy — go to your rental dashboard and click 'Return Item'.";
        if (lower.contains("discount") || lower.contains("offer")) return "Earn points with every purchase and rental through our Loyalty Program!";
        return "Thanks for reaching out! I'm here to help with products, rentals, sizes, and more. What would you like to know?";
    }
}
