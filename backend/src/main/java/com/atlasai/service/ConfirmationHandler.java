package com.atlasai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.atlasai.dto.ChatInput;
import com.atlasai.dto.ChatRequest;
import com.atlasai.dto.ChatResponse;
import com.atlasai.dto.ConfirmationRequest;
import com.atlasai.dto.DetailsRequest;
import com.atlasai.model.Case;
import com.atlasai.model.CaseStatus;
import com.atlasai.model.CustomerInfo;
import com.atlasai.model.OrderId;
import com.atlasai.session.ChatSession;
import com.atlasai.session.SessionState;

@Component
public class ConfirmationHandler implements StateHandler {

    private static final Set<String> ORDER_ID_KEYS = Set.of("contractId", "purchaseOrder", "orderNumber");

    @Override
    public SessionState state() {
        return SessionState.CONFIRMATION;
    }

    @Override
    public ChatResponse handleMessage(ChatSession session, ChatInput input) {
        return switch (input) {
            case ChatRequest r -> ChatResponse.reply(session.getChatId(),
                    "Invalid Request Type", session.getState(), List.of(), Map.of());
            case DetailsRequest d -> ChatResponse.reply(session.getChatId(),
                    "Invalid Request Type", session.getState(), List.of(), Map.of());
            case ConfirmationRequest c -> handleConfirmation(session, c);
        };
    }

    public ChatResponse handleConfirmation(ChatSession session, ConfirmationRequest c) {
        Case activeCase = session.getActiveCase();
        CustomerInfo customer = session.getCustomerInfo();
        if (activeCase == null) {
            return ChatResponse.reply(session.getChatId(),
                    "Sorry, something went wrong. Could you tell me what you need help with?",
                    session.getState(), List.of(), Map.of());
        }

        // customer confirmed, submit
        if (Boolean.TRUE.equals(c.confirmed())) {
            // TODO: finalize the case (copy customer info onto it, send it on)
            session.setState(SessionState.CHATTING);
            session.getActiveCase().setCaseStatus(CaseStatus.SUBMITTED);
            return ChatResponse.reply(session.getChatId(), "Case has been submitted", session.getState(),
                    List.of(), Map.of());
        }

        // not confirmed, but nothing to change
        Map<String, Object> corrected = c.corrected();
        if (corrected == null || corrected.isEmpty()) {
            return ChatResponse.reply(session.getChatId(), "Tell me which details you would like to change.",
                    session.getState(), List.of(), buildDetails(customer, activeCase));
        }

        // work out the new values first, so a bad correction saves nothing
        String firstName = pick(corrected, "firstName", customer.getFirstName());
        String lastName = pick(corrected, "lastName", customer.getLastName());
        String email = pick(corrected, "email", customer.getEmail());
        String phone = pick(corrected, "phoneNumber", customer.getPhoneNumber());
        String description = pick(corrected, "description", activeCase.getDescription());

        List<String> blank = new ArrayList<>();

        OrderId orderId = activeCase.getOrderId();
        if (ORDER_ID_KEYS.stream().anyMatch(corrected::containsKey)) {
            OrderId fresh = new OrderId();
            fresh.setContractId(str(corrected.get("contractId")));
            fresh.setPurchaseOrder(str(corrected.get("purchaseOrder")));
            fresh.setOrderNumber(str(corrected.get("orderNumber")));
            if (fresh.isValid())
                orderId = fresh;
            else
                blank.add("orderId");
        }

        List<String> skus = activeCase.getSkus();
        if (corrected.containsKey("skus")) {
            List<String> parsed = strList(corrected.get("skus"));
            if (parsed != null)
                skus = parsed; // [] is allowed
        }

        if (firstName == null)
            blank.add("firstName");
        if (lastName == null)
            blank.add("lastName");
        if (email == null)
            blank.add("email");
        if (description == null)
            blank.add("description");

        if (!blank.isEmpty()) {
            return ChatResponse.reply(session.getChatId(),
                    "These can't be empty: " + String.join(", ", blank), session.getState(), blank,
                    buildDetails(customer, activeCase));
        }

        // all good, apply
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setPhoneNumber(phone);
        activeCase.setOrderId(orderId);
        activeCase.setDescription(description);
        activeCase.setSkus(skus);

        // stay in CONFIRMATION and show the updated details
        return ChatResponse.reply(session.getChatId(), "Updated. Please confirm the information.",
                session.getState(), List.of(), buildDetails(customer, activeCase));
    }

    // same keys CollectingHandler sends, so the form can render either response
    private Map<String, Object> buildDetails(CustomerInfo customer, Case activeCase) {
        OrderId orderId = activeCase.getOrderId();
        Map<String, Object> m = new HashMap<>();
        m.put("firstName", nz(customer.getFirstName()));
        m.put("lastName", nz(customer.getLastName()));
        m.put("email", nz(customer.getEmail()));
        m.put("phoneNumber", nz(customer.getPhoneNumber()));
        m.put("contractId", orderId == null ? "" : nz(orderId.getContractId()));
        m.put("purchaseOrder", orderId == null ? "" : nz(orderId.getPurchaseOrder()));
        m.put("orderNumber", orderId == null ? "" : nz(orderId.getOrderNumber()));
        m.put("skus", activeCase.getSkus() == null ? List.of() : activeCase.getSkus());
        m.put("description", nz(activeCase.getDescription()));
        return m;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    // key not in corrected = unchanged, blank value = cleared
    private static String pick(Map<String, Object> corrected, String key, String current) {
        return corrected.containsKey(key) ? str(corrected.get(key)) : current;
    }

    private static String str(Object o) {
        if (o == null)
            return null;
        String s = o.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private static List<String> strList(Object o) {
        if (!(o instanceof List<?> list))
            return null;
        List<String> out = new ArrayList<>();
        for (Object item : list) {
            String s = str(item);
            if (s != null)
                out.add(s);
        }
        return out;
    }
}