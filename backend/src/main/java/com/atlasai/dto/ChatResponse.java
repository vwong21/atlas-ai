package com.atlasai.dto;

import java.util.List;

import com.atlasai.session.SessionState;

public record ChatResponse(String chatId, String reply, SessionState state,
        List<String> missingFields, List<String> invalidFields) {
}
