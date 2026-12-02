package com.atlasai.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.atlasai.dto.ChatInput;
import com.atlasai.dto.ChatRequest;
import com.atlasai.dto.DetailsRequest;
import com.atlasai.dto.HandlerResult;
import com.atlasai.model.Case;
import com.atlasai.model.CustomerInfo;
import com.atlasai.model.OrderId;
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
    public HandlerResult handleMessage(ChatSession session, ChatInput input) {
        Case activeCase = session.getActiveCase();
        if (activeCase == null) {
            return HandlerResult.reply("Sorry, something went wrong. Could you tell me what you need help with?");
        }
        return switch (input) {
            case ChatRequest r -> HandlerResult.reply("Please use the form to submit requested details");
            case DetailsRequest d -> handleDetails(session, activeCase, d);
        };
    }

    private HandlerResult handleDetails(ChatSession session, Case activeCase, DetailsRequest d) {
        CustomerInfo customer = session.getCustomerInfo();
        OrderId order = activeCase.getOrderId();
        String firstName = clean(d.firstName());
        if (firstName != null)
            customer.setFirstName(firstName);

        String lastName = clean(d.lastName());
        if (lastName != null)
            customer.setLastName(lastName);

        String email = clean(d.email());
        if (email != null)
            customer.setEmail(email);

        String phoneNumber = clean(d.phoneNumber());
        if (phoneNumber != null)
            customer.setPhoneNumber(phoneNumber);

        String contractId = clean(d.contractId());
        if (contractId != null)
            order.setContractId(contractId);

        String purchaseOrder = clean(d.purchaseOrder());
        if (purchaseOrder != null)
            order.setPurchaseOrder(purchaseOrder);

        String orderNumber = clean(d.orderNumber());
        if (orderNumber != null)
            order.setOrderNumber(orderNumber);

        if (d.skus() != null && !d.skus().isEmpty()) {
            activeCase.setSkus(d.skus().stream()
                    .map(CollectingHandler::clean)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList());
        }

        String description = clean(d.description());
        if (description != null)
            activeCase.setDescription(description);

        List<String> missing = missingFields(session, activeCase);

        if (missing.isEmpty()) {
            session.setState(SessionState.AWAITING);
            return HandlerResult.reply("Placeholder: summary for confirmation");
        }

        return new HandlerResult("The following fields are missing. Please provide the requested fields", missing,
                List.of());
    }

    private List<String> missingFields(ChatSession session, Case activeCase) {
        List<String> missing = new ArrayList<>();

        switch (activeCase.getCaseType()) {
            case CANCELLATION -> {
                // Check for missing data
                return missing;
            }
            case RETURN_EXCHANGE -> {
                return missing;
            }
            case APPLIANCE_CONDITION -> {
                return missing;
            }
            case SERVICE_REQUEST -> {
                return missing;
            }
            case UNKNOWN, OFF_TOPIC, GENERAL_QUESTION ->
                throw new IllegalStateException("Case opened with type " + activeCase.getCaseType());
        }
        return missing;
    }

    private static String clean(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
