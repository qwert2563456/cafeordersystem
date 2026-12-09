package com.example.cafeordersystem.service;

import org.springframework.stereotype.Service;

import com.example.cafeordersystem.form.OrderForm;

import jakarta.servlet.http.HttpSession;

@Service
public class OrderPreparationService {

    private static final String ORDER_DRAFT_KEY = "orderDraft";

    public void saveDraft(OrderForm form, HttpSession session) {
        session.setAttribute(ORDER_DRAFT_KEY, form);
    }

    public OrderForm getDraft(HttpSession session) {
        return session.getAttribute(ORDER_DRAFT_KEY) instanceof OrderForm draft ? draft : null;
    }

    public void clearDraft(HttpSession session) {
        session.removeAttribute(ORDER_DRAFT_KEY);
    }
}
