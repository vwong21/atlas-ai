package com.atlasai.service;

import org.springframework.stereotype.Component;

import com.atlasai.dto.ChatInput;
import com.atlasai.dto.ChatResponse;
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
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'handleMessage'");
    }

}
