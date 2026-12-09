package com.example.cafeordersystem.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.cafeordersystem.entity.Order;
import com.example.cafeordersystem.entity.OrderItem;
import com.example.cafeordersystem.entity.Product;
import com.example.cafeordersystem.entity.User;
import com.example.cafeordersystem.form.OrderForm;
import com.example.cafeordersystem.model.CartItem;
import com.example.cafeordersystem.repository.OrderItemRepository;
import com.example.cafeordersystem.repository.OrderRepository;
import com.example.cafeordersystem.repository.ProductRepository;
import com.example.cafeordersystem.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
            ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Order placeOrder(OrderForm form, List<CartItem> cartItems, String username, String requestToken) {
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("カートが空です。");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("ログインユーザーが見つかりません。"));

        List<Product> products = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new IllegalStateException("商品が見つかりません。"));
            if (!product.isActive()) {
                throw new IllegalStateException("販売停止の商品が含まれています。");
            }
            if (item.getQuantity() < 1 || item.getQuantity() > 99) {
                throw new IllegalStateException("商品の数量が不正です。");
            }
            if (product.getPrice().compareTo(item.getUnitPrice()) != 0) {
                throw new IllegalStateException("商品価格が変更されました。カートに入れ直してください。");
            }

            products.add(product);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        Order order = orderRepository.save(new Order(user.getId(), form.getCustomerName(),
				form.getEmail(), form.getPhoneNumber(), total, requestToken));

		Order savedOrder = orderRepository.saveAndFlush(order);

        List<OrderItem> orderItems = new ArrayList<>();
        for (int i = 0; i < cartItems.size(); i++) {
            orderItems.add(new OrderItem(order.getId(), products.get(i), cartItems.get(i).getQuantity()));
        }
        orderItemRepository.saveAllAndFlush(orderItems);
        return order;
    }

    @Transactional(readOnly = true)
    public Optional<Order> getOrderForCustomer(Long orderId, String username) {
        return userRepository.findByUsername(username)
                .flatMap(user -> orderRepository.findByIdAndUserId(orderId, user.getId()));
    }

    @Transactional(readOnly = true)
    public Optional<Order> findOwnedOrderByToken(String requestToken, String username) {
        return userRepository.findByUsername(username)
				.flatMap(user -> orderRepository.findByRequestTokenAndUserId(requestToken, user.getId()));
    }

    @Transactional(readOnly = true)
    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
    }
}
