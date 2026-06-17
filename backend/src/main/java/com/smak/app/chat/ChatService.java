package com.smak.app.chat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smak.app.adapter.AiServiceAdapter;
import com.smak.app.chat.dto.ChatAnswerResponse;
import com.smak.app.chat.dto.ChatAskRequest;
import com.smak.app.common.api.ErrorCode;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private final UserRepository userRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final AiServiceAdapter aiServiceAdapter;
    private final ObjectMapper objectMapper;

    public ChatService(
            UserRepository userRepository,
            ChatMessageRepository chatMessageRepository,
            AiServiceAdapter aiServiceAdapter
    ) {
        this.userRepository = userRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.aiServiceAdapter = aiServiceAdapter;
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public ChatAnswerResponse ask(Long userId, ChatAskRequest request) {
        if (!userRepository.existsById(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }

        ChatAnswerResponse aiResponse = aiServiceAdapter.ask(request.question());

        String sourcesJson;
        String relatedQuestionsJson;
        try {
            sourcesJson = objectMapper.writeValueAsString(aiResponse.sources());
            relatedQuestionsJson = objectMapper.writeValueAsString(aiResponse.relatedQuestions());
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "数据处理失败");
        }

        ChatMessage message = new ChatMessage();
        message.setUserId(userId);
        message.setQuestion(request.question());
        message.setAnswer(aiResponse.answer());
        message.setSourcesJson(sourcesJson);
        message.setRelatedQuestionsJson(relatedQuestionsJson);
        chatMessageRepository.save(message);

        return aiResponse;
    }

    public List<ChatMessage> getHistory(Long userId) {
        return chatMessageRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
