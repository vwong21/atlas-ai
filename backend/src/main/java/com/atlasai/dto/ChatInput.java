package com.atlasai.dto;

public sealed interface ChatInput permits ChatRequest, DetailsRequest, ConfirmationRequest {
    String chatId();
}
