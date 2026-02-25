package com.interview.dto;

import lombok.Data;

@Data
public class ChatMessage {
    private String sender;
    private String content;
    private Type type;

    public enum Type {
        CHAT, JOIN, LEAVE, CODE
    }
}
