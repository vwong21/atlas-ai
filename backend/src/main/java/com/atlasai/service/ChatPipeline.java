package com.atlasai.service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.atlasai.dto.ChatInput;
import com.atlasai.dto.ChatRequest;
import com.atlasai.dto.ChatResponse;
import com.atlasai.dto.HandlerResult;
import com.atlasai.session.ChatSession;
import com.atlasai.session.Message;
import com.atlasai.session.Role;
import com.atlasai.session.SessionState;
import com.atlasai.session.SessionStore;

@Service
public class ChatPipeline {
    // Create map to map SessionState with it's handler methods
    private final Map<SessionState, StateHandler> handlers = new EnumMap<>(SessionState.class);
    private final SessionStore sessionStore;

    // sessionStore and handlerList is automatically created by Spring
    public ChatPipeline(SessionStore sessionStore, List<StateHandler> handlerList) {
        this.sessionStore = sessionStore;
        for (StateHandler h : handlerList) {
            // Adds handler to map and checks if already exists
            if (handlers.put(h.state(), h) != null) {
                throw new IllegalStateException("More than one handler for state " + h.state());
            }
        }
        // Checks if every state has a handler in handlers
        for (SessionState s : SessionState.values()) {
            if (!handlers.containsKey(s)) {
                throw new IllegalStateException("No handler for state " + s);
            }
        }
    }

    public ChatResponse handle(ChatInput input) {
        // Search for chat in session store. If doesn't exist, create new one
        String chatId = input.chatId();
        ChatSession session = sessionStore.getOrCreate(chatId);
        session.touch();

        // Add customer's latest message
        if (input instanceof ChatRequest r) {
            session.addMessage(new Message(Role.CUSTOMER, r.message()));
        }

        // Calls appropriate handler for the given state
        HandlerResult reply = handlers.get(session.getState()).handleMessage(session, input);

        // Add response to messages and save the session
        session.addMessage(new Message(Role.ASSISTANT, reply.reply()));
        sessionStore.save(session);

        return new ChatResponse(chatId, reply.reply(), session.getState(),
                reply.missingFields(), reply.invalidFields());
    }
}