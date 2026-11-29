package com.atlasai.dto;

public record ChatRequest(String chatId, String message) implements ChatInput {

}
