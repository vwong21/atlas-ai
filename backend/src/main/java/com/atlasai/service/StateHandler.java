package com.atlasai.service;

import com.atlasai.dto.ChatInput;
import com.atlasai.dto.ChatResponse;
import com.atlasai.session.ChatSession;
import com.atlasai.session.SessionState;

public interface StateHandler {
    SessionState state();

    ChatResponse handleMessage(ChatSession session, ChatInput input);
}