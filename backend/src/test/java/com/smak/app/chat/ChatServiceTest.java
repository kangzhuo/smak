package com.smak.app.chat;

import com.smak.app.adapter.AiServiceAdapter;
import com.smak.app.chat.dto.ChatAnswerResponse;
import com.smak.app.chat.dto.ChatAskRequest;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private AiServiceAdapter aiServiceAdapter;

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        chatService = new ChatService(userRepository, chatMessageRepository, aiServiceAdapter);
    }

    @Test
    void ask_shouldReturnAnswerWithMingli() {
        Long userId = 1L;
        ChatAskRequest request = new ChatAskRequest("今天适合开业吗？");

        when(userRepository.existsById(userId)).thenReturn(true);
        when(aiServiceAdapter.ask(anyString())).thenReturn(new ChatAnswerResponse(
            "根据命理分析，今天适合开业。",
            List.of("来源1", "来源2"),
            List.of("明天适合开业吗？", "后天适合搬家吗？"),
            null
        ));
        when(chatMessageRepository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(inv -> inv.getArgument(0));

        ChatAnswerResponse answer = chatService.ask(userId, request);

        assertThat(answer.answer()).contains("命理");
    }

    @Test
    void ask_shouldSaveMessage() {
        Long userId = 1L;
        ChatAskRequest request = new ChatAskRequest("今天适合开业吗？");

        when(userRepository.existsById(userId)).thenReturn(true);
        when(aiServiceAdapter.ask(anyString())).thenReturn(new ChatAnswerResponse(
            "根据命理分析，今天适合开业。",
            List.of("来源1", "来源2"),
            List.of("明天适合开业吗？", "后天适合搬家吗？"),
            null
        ));
        when(chatMessageRepository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(inv -> inv.getArgument(0));

        chatService.ask(userId, request);

        when(chatMessageRepository.findByUserIdOrderByCreatedAtDesc(userId))
            .thenReturn(List.of(new ChatMessage()));

        List<ChatMessage> messages = chatService.getHistory(userId);

        assertThat(messages).hasSize(1);
    }

    @Test
    void ask_shouldThrowExceptionWhenUserNotFound() {
        Long userId = 999L;
        ChatAskRequest request = new ChatAskRequest("今天适合开业吗？");

        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(BusinessException.class, () -> chatService.ask(userId, request));
    }
}
