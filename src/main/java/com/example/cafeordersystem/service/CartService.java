package com.example.cafeordersystem.service;

import org.springframework.stereotype.Service;
import org.springframework.web.util.WebUtils;

import com.example.cafeordersystem.entity.Product;
import com.example.cafeordersystem.model.Cart;

import jakarta.servlet.http.HttpSession;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "cart";

    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public Cart getCart(HttpSession session) {
        synchronized (WebUtils.getSessionMutex(session)) {
            if (session.getAttribute(CART_SESSION_KEY) instanceof Cart cart) {
                return cart;
            }

            Cart cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
            return cart;
        }
    }

    public boolean addProduct(Long productId, int quantity, HttpSession session) {
        if (productId == null || quantity < 1 || quantity > 10) {
            return false;
        }

        Product product = productService.getActiveProductById(productId);
        if (product == null) {
            return false;
        }

        synchronized (WebUtils.getSessionMutex(session)) {
            return getCart(session).addProduct(product, quantity);
        }
    }

    public boolean updateQuantity(Long productId, int quantity, HttpSession session) {
        synchronized (WebUtils.getSessionMutex(session)) {
            return getCart(session).updateQuantity(productId, quantity);
        }
    }

    public boolean removeProduct(Long productId, HttpSession session) {
        synchronized (WebUtils.getSessionMutex(session)) {
            return getCart(session).removeProduct(productId);
        }
    }

    public void clearCart(HttpSession session) {
        synchronized (WebUtils.getSessionMutex(session)) {
            session.removeAttribute(CART_SESSION_KEY);
        }
    }
}
