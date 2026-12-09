package com.example.cafeordersystem.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.cafeordersystem.model.Cart;
import com.example.cafeordersystem.service.CartService;

@Controller
public class CartController {

	private final CartService cartService;

	public CartController(
			CartService cartService) {

		this.cartService = cartService;
	}

	// =====================================
	// 8.8 カート追加
	// =====================================

	@PostMapping("/customer/cart/add")
	public String addToCart(
			@RequestParam("productId") Long productId,
			@RequestParam(name = "quantity", defaultValue = "1") int quantity,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		boolean added = cartService.addProduct(
				productId,
				quantity,
				session);

		if (added) {

			redirectAttributes.addFlashAttribute(
					"cartMessage",
					"商品をカートに追加しました。");

		} else {

			redirectAttributes.addFlashAttribute(
					"cartError",
					"商品を追加できませんでした。"
							+ "販売状態や数量をご確認ください。");
		}

		return "redirect:/customer/products/" + productId;
	}

	// =====================================
	// 8.9 カート一覧
	// =====================================

	@GetMapping("/customer/cart")
	public String showCart(
			HttpSession session,
			Model model) {

		Cart cart = cartService.getCart(session);

		model.addAttribute(
				"cartItems",
				cart.getItems());

		model.addAttribute(
				"itemCount",
				cart.getItemCount());

		model.addAttribute(
				"totalQuantity",
				cart.getTotalQuantity());

		model.addAttribute(
				"totalAmount",
				cart.getTotalAmount());

		model.addAttribute(
				"cartEmpty",
				cart.isEmpty());

		return "customer/cart";
	}

	// =====================================
	// 8.9 数量変更
	// =====================================

	@PostMapping("/customer/cart/update")
	public String updateQuantity(
			@RequestParam("productId") Long productId,
			@RequestParam("quantity") int quantity,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		boolean updated = cartService.updateQuantity(
				productId,
				quantity,
				session);

		if (updated) {

			redirectAttributes.addFlashAttribute(
					"cartMessage",
					"数量を変更しました。");

		} else {

			redirectAttributes.addFlashAttribute(
					"cartError",
					"数量を変更できませんでした。"
							+ "数量は1〜99個で指定してください。");
		}

		return "redirect:/customer/cart";
	}

	// =====================================
	// 8.9 商品削除
	// =====================================

	@PostMapping("/customer/cart/remove")
	public String removeProduct(
			@RequestParam("productId") Long productId,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		boolean removed = cartService.removeProduct(
				productId,
				session);

		if (removed) {

			redirectAttributes.addFlashAttribute(
					"cartMessage",
					"商品を削除しました。");

		} else {

			redirectAttributes.addFlashAttribute(
					"cartError",
					"商品を削除できませんでした。");
		}

		return "redirect:/customer/cart";
	}

	// =====================================
	// 8.9 全件クリア
	// =====================================

	@PostMapping("/customer/cart/clear")
	public String clearCart(
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		cartService.clearCart(session);

		redirectAttributes.addFlashAttribute(
				"cartMessage",
				"カートを空にしました。");

		return "redirect:/customer/cart";
	}
}