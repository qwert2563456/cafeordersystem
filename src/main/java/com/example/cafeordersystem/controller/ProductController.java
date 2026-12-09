package com.example.cafeordersystem.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.cafeordersystem.entity.Product;
import com.example.cafeordersystem.model.Cart;
import com.example.cafeordersystem.service.CartService;
import com.example.cafeordersystem.service.ProductService;
import com.example.cafeordersystem.type.ProductCategory;

@Controller
public class ProductController {

	private final ProductService productService;

	private final CartService cartService;

	public ProductController(
			ProductService productService,
			CartService cartService) {

		this.productService = productService;

		this.cartService = cartService;
	}

	// =====================================
	// 8.5 管理者向け商品確認
	// =====================================

	@GetMapping("/admin/products/preview")
	public String previewProducts(Model model) {

		model.addAttribute(
				"products",
				productService.getAllProducts());

		model.addAttribute(
				"productCount",
				productService.getProductCount());

		model.addAttribute(
				"activeProductCount",
				productService.getActiveProductCount());

		return "admin/product_preview";
	}

	// =====================================
	// 8.6 顧客向け商品一覧
	// =====================================

	@GetMapping("/customer/products")
	public String listProducts(
			@RequestParam(name = "category", required = false) String category,
			Model model) {

		List<Product> products;

		if ("DRINK".equals(category)) {

			products = productService
					.getActiveProductsByCategory(
							ProductCategory.DRINK);

		} else if ("FOOD".equals(category)) {

			products = productService
					.getActiveProductsByCategory(
							ProductCategory.FOOD);

		} else {

			products = productService
					.getActiveProducts();
		}

		model.addAttribute(
				"products",
				products);

		model.addAttribute(
				"selectedCategory",
				category);

		model.addAttribute(
				"productCount",
				products.size());

		return "customer/product_list";
	}

	// =====================================
	// 8.7 商品詳細 + 8.8 カート情報表示
	// =====================================

	@GetMapping("/customer/products/{id}")
	public String showProductDetail(
			@PathVariable("id") Long id,
			Model model,
			HttpServletResponse response,
			HttpSession session) {

		Product product = productService.getActiveProductById(id);

		if (product == null) {

			response.setStatus(
					HttpServletResponse.SC_NOT_FOUND);

			return "customer/product_not_found";
		}

		model.addAttribute(
				"product",
				product);

		Cart cart = cartService.getCart(session);

		model.addAttribute(
				"cartItemCount",
				cart.getItemCount());

		model.addAttribute(
				"cartTotalQuantity",
				cart.getTotalQuantity());

		model.addAttribute(
				"cartTotalAmount",
				cart.getTotalAmount());

		return "customer/product_detail";
	}
}