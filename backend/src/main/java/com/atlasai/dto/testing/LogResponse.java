package com.atlasai.dto.testing;

import com.atlasai.model.CaseStatus;
import com.atlasai.model.CaseType;

public record LogResponse(String chatId, CaseType caseType, CaseStatus caseStatus) {

}
