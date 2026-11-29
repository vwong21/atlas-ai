package com.atlasai.service;

import org.springframework.stereotype.Component;

import com.atlasai.dto.ChatInput;
import com.atlasai.session.ChatSession;
import com.atlasai.session.SessionState;
import com.atlasai.model.Case;
import com.atlasai.model.CaseType;

@Component
public class CollectingHandler implements StateHandler {
    public CollectingHandler() {

    }

    @Override
    public SessionState state() {
        return SessionState.COLLECTING;
    }

    @Override
    public String handleMessage(ChatSession session, ChatInput input) {
        Case activeCase = session.getActiveCase();
        CaseType caseType = activeCase.getCaseType();
        switch (caseType) {
            case CANCELLATION -> {
                return "Placeholder";
            }
            case RETURN_EXCHANGE -> {
                return "Placeholder";
            }
            case APPLIANCE_CONDITION -> {
                return "Placeholder";
            }
            case SERVICE_REQUEST -> {
                return "Placeholder";
            }
            case UNKNOWN, OFF_TOPIC, GENERAL_QUESTION ->
                throw new IllegalStateException("Case opened with type " + activeCase.getCaseType());
        }
        return null;
    }
}
