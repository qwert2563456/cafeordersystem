package com.example.cafeordersystem.controller;

import java.io.Serializable;
import java.security.Principal;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

import com.example.cafeordersystem.entity.Order;
import com.example.cafeordersystem.form.OrderForm;
import com.example.cafeordersystem.model.Cart;
import com.example.cafeordersystem.service.CartService;
import com.example.cafeordersystem.service.OrderPreparationService;
import com.example.cafeordersystem.service.OrderService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.Validator;

@Controller
@RequestMapping("/customer/order")
public class OrderController {

    private static final String CHECKOUT_KEY = "checkoutToken";
    private static final String LAST_ORDER_KEY = "lastOrder";
    private static final String CART = "redirect:/customer/cart";
    private static final String FORM = "redirect:/customer/order";
    private static final String CONFIRM = "redirect:/customer/order/confirm";
    private static final String SAVED = "redirect:/customer/order/saved";

    private final CartService cartService;
    private final OrderPreparationService preparationService;
    private final OrderService orderService;
    private final Validator validator;

    public OrderController(CartService cartService, OrderPreparationService preparationService,
            OrderService orderService, Validator validator) {
        this.cartService = cartService;
        this.preparationService = preparationService;
        this.orderService = orderService;
        this.validator = validator;
    }

    @GetMapping
    public String showOrderForm(HttpSession session, Model model) {
        synchronized (WebUtils.getSessionMutex(session)) {
            Cart cart = cartService.getCart(session);
            if (cart.isEmpty()) {
                return CART;
            }

            OrderForm draft = preparationService.getDraft(session);
            model.addAttribute("orderForm", draft == null ? new OrderForm() : draft);
            addCartAttributes(model, cart);
            return "customer/order_form";
        }
    }

    @PostMapping("/confirm")
    public String validateOrder(@Valid @ModelAttribute("orderForm") OrderForm form, BindingResult result,
            HttpSession session, Model model) {
        synchronized (WebUtils.getSessionMutex(session)) {
            Cart cart = cartService.getCart(session);
            if (cart.isEmpty()) {
                return CART;
            }
            if (result.hasErrors()) {
                addCartAttributes(model, cart);
                return "customer/order_form";
            }

            preparationService.saveDraft(form, session);
            session.removeAttribute(CHECKOUT_KEY);
            return CONFIRM;
        }
    }

    @GetMapping("/confirm")
    public String showOrderConfirmation(HttpSession session, Model model) {
        synchronized (WebUtils.getSessionMutex(session)) {
            Cart cart = cartService.getCart(session);
            if (cart.isEmpty()) {
                return CART;
            }
            OrderForm draft = preparationService.getDraft(session);
            if (draft == null) {
                return FORM;
            }

            Checkout checkout = getCheckout(session);
            if (checkout == null || !checkout.matchesCart(cart)) {
                checkout = new Checkout(UUID.randomUUID().toString(), cart, cart.getRevision());
                session.setAttribute(CHECKOUT_KEY, checkout);
            }

            model.addAttribute("orderForm", draft);
            model.addAttribute("requestToken", checkout.token());
            addCartAttributes(model, cart);
            return "customer/order_confirm";
        }
    }

    @PostMapping("/place")
    public String placeOrder(@RequestParam("requestToken") String requestToken, Principal principal,
            HttpSession session, RedirectAttributes flash) {
        synchronized (WebUtils.getSessionMutex(session)) {
            if (session.getAttribute(LAST_ORDER_KEY) instanceof CompletedOrder lastOrder
                    && lastOrder.token().equals(requestToken)) {
                return SAVED;
            }

            Checkout checkout = getCheckout(session);
            if (checkout == null || !checkout.token().equals(requestToken)) {
                flash.addFlashAttribute("orderError", "確認画面から注文をやり直してください。");
                return CONFIRM;
            }

            Cart cart = cartService.getCart(session);
            if (cart.isEmpty()) {
                return CART;
            }
            if (!checkout.matchesCart(cart)) {
                flash.addFlashAttribute("orderError", "カートが変更されました。注文内容を再確認してください。");
                return CONFIRM;
            }

            OrderForm draft = preparationService.getDraft(session);
            if (draft == null) {
                return FORM;
            }
            if (!validator.validate(draft).isEmpty()) {
                flash.addFlashAttribute("orderError", "注文者情報を再確認してください。");
                return FORM;
            }

            String username = principal.getName();
            Order saved;
            try {
                saved = orderService.placeOrder(draft, cart.getItems(), username, requestToken);
            } catch (DataIntegrityViolationException ex) {
                saved = orderService.findOwnedOrderByToken(requestToken, username).orElse(null);
                if (saved == null) {
                    flash.addFlashAttribute("orderError", "注文を保存できませんでした。入力内容をご確認ください。");
                    return CONFIRM;
                }
            } catch (IllegalStateException ex) {
                flash.addFlashAttribute("orderError", ex.getMessage());
                return CONFIRM;
            }

            session.setAttribute(LAST_ORDER_KEY, new CompletedOrder(saved.getId(), requestToken));
            cartService.clearCart(session);
            preparationService.clearDraft(session);
            session.removeAttribute(CHECKOUT_KEY);
            return SAVED;
        }
    }

    @GetMapping("/saved")
    public String showSavedOrder(Principal principal, HttpSession session, Model model) {
        if (!(session.getAttribute(LAST_ORDER_KEY) instanceof CompletedOrder lastOrder)) {
            return CART;
        }

        Order order = orderService.getOrderForCustomer(lastOrder.id(), principal.getName()).orElse(null);
        if (order == null) {
            return CART;
        }

        model.addAttribute("order", order);
        model.addAttribute("orderItems", orderService.getOrderItems(order.getId()));
        return "customer/order_saved";
    }

    private Checkout getCheckout(HttpSession session) {
        return session.getAttribute(CHECKOUT_KEY) instanceof Checkout checkout ? checkout : null;
    }

    private void addCartAttributes(Model model, Cart cart) {
        model.addAttribute("cartItems", cart.getItems());
        model.addAttribute("itemCount", cart.getItemCount());
        model.addAttribute("totalQuantity", cart.getTotalQuantity());
        model.addAttribute("totalAmount", cart.getTotalAmount());
    }

    private record Checkout(String token, Cart cart, long revision) implements Serializable {
        boolean matchesCart(Cart current) {
            return cart == current && revision == current.getRevision();
        }
    }

    private record CompletedOrder(Long id, String token) implements Serializable {
    }
}
