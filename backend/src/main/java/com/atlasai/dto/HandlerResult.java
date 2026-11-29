package com.atlasai.dto;

import java.util.List;

public record HandlerResult(String reply, List<String> missingFields, List<String> invalidFields) {

    public static HandlerResult reply(String reply) {
        return new HandlerResult(reply, List.of(), List.of());
    }
}