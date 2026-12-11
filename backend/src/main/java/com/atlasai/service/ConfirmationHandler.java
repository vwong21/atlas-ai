package com.atlasai.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.atlasai.dto.ChatInput;
import com.atlasai.dto.ChatRequest;
import com.atlasai.dto.ChatResponse;
import com.atlasai.dto.ConfirmationRequest;
import com.atlasai.dto.DetailsRequest;
import com.atlasai.session.ChatSession;
import com.atlasai.session.SessionState;

@Component
public class ConfirmationHandler implements StateHandler {

    @Override
    public SessionState state() {
        return SessionState.CONFIRMATION;
    }

    @Override
    public ChatResponse handleMessage(ChatSession session, ChatInput input) {
        return switch (input) {
            case ChatRequest r -> ChatResponse.reply(session.getChatId(),
                    "Invalid Request Type", session.getState(), List.of(), Map.of());
            case DetailsRequest d -> ChatResponse.reply(session.getChatId(),
                    "Invalid Request Type", session.getState(), List.of(), Map.of());
            case ConfirmationRequest c -> handleConfirmation(session, input);
        };
    }

    public ChatResponse handleConfirmation(ChatSession session, ChatInput input) {
        return new ChatResponse();
    }

}
