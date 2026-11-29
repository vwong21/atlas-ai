package com.atlasai.service;

import com.atlasai.dto.ChatInput;
import com.atlasai.dto.HandlerResult;
import com.atlasai.session.ChatSession;
import com.atlasai.session.SessionState;

public interface StateHandler {
    SessionState state();

    HandlerResult handleMessage(ChatSession session, ChatInput input);
}