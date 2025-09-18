package com.example.ollamaAI;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
public class Controller {
    private final String userUID = UUID.randomUUID().toString();
    private final OllamaChatModel chatModel;
    private final ChatMemory chatMemory = MessageWindowChatMemory.builder().maxMessages(100).build();

    @PostMapping("/ask")
    public String ask(@RequestBody String question) {
        return chatModel.call(question);
    }

    @PostMapping("/askWithMemory")
    public Flux<String> askWithMemory(@RequestBody UserRequest request) {

        chatMemory.add(userUID, UserMessage.builder().text(request.getQuestion()).build());
        log.info("User id: " + userUID + ", chat memory: " + chatMemory.get(userUID));
        var prompt = new Prompt(chatMemory.get(userUID));
        var responses = chatModel.stream(prompt).map(chunk -> chunk.getResult().getOutput().getText());
        responses.collectList().subscribe(fullResponse -> {
            var assistantMessage = new AssistantMessage(String.join("", fullResponse));
            chatMemory.add(userUID, assistantMessage);
        });
        log.info("response: " + chatMemory.get(userUID));
        return responses;
    }

    @Data
    public static class UserRequest {
        private String question;
        private String[] images;
    }
}
