package com.atlasai.service;

import java.util.ArrayList;
import java.util.List;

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
        if (clean(d.firstName()) != null)
            customer.setFirstName(clean(d.firstName()));
        if (clean(d.lastName()) != null)
            customer.setLastName(clean(d.lastName()));
        if (clean(d.email()) != null)
            customer.setEmail(clean(d.email()));
        if (clean(d.phoneNumber()) != null)
            customer.setPhoneNumber(clean(d.phoneNumber()));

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
            return HandlerResult.reply("Still need: " + String.join(", ", missing));
        }

        session.setState(SessionState.CONFIRMATION);

        return HandlerResult.reply("Thanks, I have everything I need.");
    }

    private static String clean(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
