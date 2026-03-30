package com.ecommerce.controller;

import com.ecommerce.dto.AiDto;
import com.ecommerce.dto.ApiResponse;
import com.ecommerce.model.AiChatHistory;
import com.ecommerce.model.User;
import com.ecommerce.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<Map<String, Object>>> chat(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AiDto.ChatRequest req) {
        Map<String, Object> result = aiService.chat(user.getId(), req.getMessage(), req.getSessionId());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/chat/history")
    public ResponseEntity<ApiResponse<List<AiChatHistory>>> getChatHistory(
            @AuthenticationPrincipal User user) {
        List<AiChatHistory> history = aiService.getChatHistory(user.getId());
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @DeleteMapping("/chat/history/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deleteChatSession(
            @AuthenticationPrincipal User user,
            @PathVariable String sessionId) {
        aiService.deleteChatSession(user.getId(), sessionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Chat session deleted."));
    }

    @PostMapping("/style-recommend")
    public ResponseEntity<ApiResponse<Map<String, Object>>> styleRecommend(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AiDto.StyleRequest req) {
        Map<String, Object> result = aiService.styleRecommend(
                user.getId(), req.getPrompt(), req.getOccasion(), req.getGender());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/size-predict")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sizePredict(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AiDto.SizeRequest req) {
        Map<String, Object> result = aiService.predictSize(
                req.getHeight(), req.getWeight(),
                req.getChest(), req.getWaist(), req.getHips(), req.getGender());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.success(aiService.getAnalytics()));
    }
}
