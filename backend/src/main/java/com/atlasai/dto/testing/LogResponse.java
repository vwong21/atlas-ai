package com.atlasai.dto.testing;

import com.atlasai.model.CaseType;
import com.atlasai.session.SessionState;

public record LogResponse(String chatId, CaseType caseType, SessionState state) {

}
