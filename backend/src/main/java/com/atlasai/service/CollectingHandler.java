package com.atlasai.service;

import org.springframework.stereotype.Component;

import com.atlasai.session.ChatSession;
import com.atlasai.session.SessionState;

@Component
public class CollectingHandler implements StateHandler {
    public CollectingHandler() {

    }

    @Override
    public SessionState state() {
        return SessionState.COLLECTING;
    }

    @Override
    public String handleMessage(ChatSession session, String message) {
        // TODO Auto-generated method stub
        return null;
    }
}
