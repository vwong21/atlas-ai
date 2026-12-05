package com.atlasai.dto;

import java.util.List;

public record DetailsRequest(String chatId, String firstName, String lastName, String email, String phoneNumber,
        String contractId, String purchaseOrder, String orderNumber, List<String> skus, String description,
        List<String> photos)
        implements ChatInput {

}
