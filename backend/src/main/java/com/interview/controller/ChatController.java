package com.interview.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.dto.ChatMessage;
import com.interview.entity.Interview;
import com.interview.repository.InterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ChatController {

    @Autowired
    private InterviewRepository interviewRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MessageMapping("/chat/{interviewId}")
    @SendTo("/topic/interview/{interviewId}")
    public ChatMessage sendMessage(@DestinationVariable Long interviewId, @Payload ChatMessage message) {
        if (message.getType() == ChatMessage.Type.CHAT) {
            try {
                Interview interview = interviewRepository.findById(interviewId).orElse(null);
                if (interview != null) {
                    List<ChatMessage> history = new ArrayList<>();
                    if (interview.getChatLog() != null && !interview.getChatLog().isEmpty()) {
                        try {
                            history = objectMapper.readValue(interview.getChatLog(), new TypeReference<List<ChatMessage>>(){});
                        } catch (Exception e) {
                            // ignore parse error
                        }
                    }
                    history.add(message);
                    interview.setChatLog(objectMapper.writeValueAsString(history));
                    interviewRepository.save(interview);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return message;
    }
}
