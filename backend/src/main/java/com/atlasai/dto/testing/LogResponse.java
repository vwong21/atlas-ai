package com.atlasai.dto.testing;

import java.util.List;

import com.atlasai.model.Case;
import com.atlasai.session.SessionState;

public record LogResponse(String chatId, SessionState state, List<Case> cases, Case activeCase) {

}
