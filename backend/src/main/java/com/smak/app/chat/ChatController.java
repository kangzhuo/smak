package com.smak.app.chat;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smak.app.chat.dto.ChatAnswerResponse;
import com.smak.app.chat.dto.ChatAskRequest;
import com.smak.app.chat.dto.ChatHistoryResponse;
import com.smak.app.common.api.ApiResponse;
import com.smak.app.common.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final ObjectMapper objectMapper;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
        this.objectMapper = new ObjectMapper();
    }

    @PostMapping("/ask")
    public ApiResponse<ChatAnswerResponse> ask(
            @CurrentUser Long userId,
            @Valid @RequestBody ChatAskRequest request
    ) {
        return ApiResponse.success(chatService.ask(userId, request));
    }

    @GetMapping("/history")
    public ApiResponse<List<ChatHistoryResponse>> getHistory(@CurrentUser Long userId) {
        List<ChatMessage> messages = chatService.getHistory(userId);
        List<ChatHistoryResponse> responses = messages.stream().map(message -> {
            try {
                List<String> sources = objectMapper.readValue(
                    message.getSourcesJson(),
                    new TypeReference<List<String>>() {}
                );
                List<String> relatedQuestions = objectMapper.readValue(
                    message.getRelatedQuestionsJson(),
                    new TypeReference<List<String>>() {}
                );
                return new ChatHistoryResponse(
                    message.getId(),
                    message.getQuestion(),
                    message.getAnswer(),
                    sources,
                    relatedQuestions,
                    message.getCreatedAt()
                );
            } catch (Exception e) {
                return new ChatHistoryResponse(
                    message.getId(),
                    message.getQuestion(),
                    message.getAnswer(),
                    List.of(),
                    List.of(),
                    message.getCreatedAt()
                );
            }
        }).toList();
        return ApiResponse.success(responses);
    }
}
