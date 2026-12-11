package com.atlasai.dto;

import java.util.Map;

public record ConfirmationRequest(String chatId, Boolean confirmed, Map<String, Object> corrected,
        Map<String, Object> details) implements ChatInput {

}
