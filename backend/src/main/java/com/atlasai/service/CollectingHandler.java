package com.atlasai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.atlasai.dto.ChatInput;
import com.atlasai.dto.ChatRequest;
import com.atlasai.dto.ChatResponse;
import com.atlasai.dto.ConfirmationRequest;
import com.atlasai.dto.DetailsRequest;
import com.atlasai.model.Case;
import com.atlasai.model.CustomerInfo;
import com.atlasai.model.OrderId;
import com.atlasai.session.ChatSession;
import com.atlasai.session.SessionState;

@Component
public class CollectingHandler implements StateHandler {
    @Override
    public SessionState state() {
        return SessionState.COLLECTING;
    }

    @Override
    public ChatResponse handleMessage(ChatSession session, ChatInput input) {
        Case activeCase = session.getActiveCase();
        if (activeCase == null) {
            return ChatResponse.reply(session.getChatId(),
                    "Sorry, something went wrong. Could you tell me what you need help with?", session.getState(),
                    List.of(), Map.of());
        }
        return switch (input) {
            case ChatRequest r -> ChatResponse.reply(session.getChatId(),
                    "Invalid Request Type", session.getState(), List.of(), Map.of());
            case DetailsRequest d -> handleDetails(session, activeCase, d);
            case ConfirmationRequest c -> ChatResponse.reply(session.getChatId(),
                    "Invalid Request Type", session.getState(), List.of(), Map.of());
        };
    }

    private ChatResponse handleDetails(ChatSession session, Case activeCase, DetailsRequest d) {
        // Assign CustomerInfo object to customer and set available values
        CustomerInfo customer = session.getCustomerInfo();
        if (clean(d.firstName()) != null)
            customer.setFirstName(clean(d.firstName()));
        if (clean(d.lastName()) != null)
            customer.setLastName(clean(d.lastName()));
        if (clean(d.email()) != null)
            customer.setEmail(clean(d.email()));
        if (clean(d.phoneNumber()) != null)
            customer.setPhoneNumber(clean(d.phoneNumber()));
        activeCase.setCustomerInfo(customer);

        // Assign OrderId object to order and set available values
        OrderId orderId = new OrderId();
        orderId.setContractId(clean(d.contractId()));
        orderId.setPurchaseOrder(clean(d.purchaseOrder()));
        orderId.setOrderNumber(clean(d.orderNumber()));
        if (orderId.isValid())
            activeCase.setOrderId(orderId);

        if (clean(d.description()) != null)
            activeCase.setDescription(clean(d.description()));
        if (d.skus() != null)
            activeCase.setSkus(d.skus());

        List<String> missing = new ArrayList<>();

        if (customer.getFirstName() == null)
            missing.add("firstName");
        if (customer.getLastName() == null)
            missing.add("lastName");
        if (customer.getEmail() == null)
            missing.add("email");
        if (activeCase.getOrderId() == null || !activeCase.getOrderId().isValid())
            missing.add("orderId");
        if (activeCase.getDescription() == null)
            missing.add("description");

        if (!missing.isEmpty()) {
            return ChatResponse.reply(session.getChatId(),
                    "Still need: " + String.join(", ", missing), session.getState(), missing,
                    Map.of());
        }

        session.setState(SessionState.CONFIRMATION);
        Map<String, Object> detailsMap = new HashMap<>();
        detailsMap.put("firstName", customer.getFirstName());
        detailsMap.put("lastName", customer.getLastName());
        detailsMap.put("email", customer.getEmail());

        detailsMap.put("phoneNumber", customer.getPhoneNumber() == null ? "" : customer.getPhoneNumber());

        detailsMap.put("contractId",
                activeCase.getOrderId().getContractId() == null ? "" : activeCase.getOrderId().getContractId());
        detailsMap.put("purchaseOrder",
                activeCase.getOrderId().getPurchaseOrder() == null ? "" : activeCase.getOrderId().getPurchaseOrder());
        detailsMap.put("orderNumber",
                activeCase.getOrderId().getOrderNumber() == null ? "" : activeCase.getOrderId().getOrderNumber());

        detailsMap.put("skus",
                activeCase.getSkus() == null ? List.of() : activeCase.getSkus());

        detailsMap.put("description", activeCase.getDescription());

        return ChatResponse.reply(session.getChatId(),
                "Thanks, for providing the required details. Kindly confirm the information.", session.getState(),
                List.of(),
                detailsMap);
    }

    private static String clean(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
