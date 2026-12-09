package com.example.cafeordersystem.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.cafeordersystem.entity.Product;

public class Cart implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final int MAX_QUANTITY = 99;

	private final Map<Long, CartItem> items = new LinkedHashMap<>();
	private long revision;

	// 8.8 商品追加

	public synchronized boolean addProduct(
			Product product,
			int quantity) {

		if (product == null || !product.isActive()) {

			return false;
		}

		if (quantity < 1 || quantity > 10) {

			return false;
		}

		CartItem existingItem = items.get(product.getId());

		if (existingItem == null) {

			items.put(
					product.getId(),
					new CartItem(product, quantity));
			revision++;

			return true;
		}

		if (existingItem.getQuantity() > MAX_QUANTITY - quantity) {

			return false;
		}

		existingItem.increaseQuantity(quantity);
		revision++;

		return true;
	}

	// 8.9 数量変更

	public synchronized boolean updateQuantity(
			Long productId,
			int quantity) {

		if (productId == null) {

			return false;
		}

		if (quantity < 1 || quantity > MAX_QUANTITY) {

			return false;
		}

		CartItem item = items.get(productId);

		if (item == null) {

			return false;
		}

		if (item.getQuantity() != quantity) {
			item.setQuantity(quantity);
			revision++;
		}

		return true;
	}

	// 8.9 商品削除

	public synchronized boolean removeProduct(
			Long productId) {

		if (productId == null) {

			return false;
		}

		CartItem removedItem = items.remove(productId);

		if (removedItem != null) {
			revision++;
		}
		return removedItem != null;
	}

	// 8.9 全件クリア

	public synchronized void clear() {

		items.clear();
		revision++;
	}

	public synchronized long getRevision() {
		return revision;
	}

	// 商品一覧取得

	public synchronized List<CartItem> getItems() {

		return new ArrayList<>(items.values());
	}

	// 合計数量

	public synchronized int getTotalQuantity() {

		int total = 0;

		for (CartItem item : items.values()) {

			total += item.getQuantity();
		}

		return total;
	}

	// 商品種類数

	public synchronized int getItemCount() {

		return items.size();
	}

	// 合計金額

	public synchronized BigDecimal getTotalAmount() {

		BigDecimal total = BigDecimal.ZERO;

		for (CartItem item : items.values()) {

			total = total.add(
					item.getSubtotal());
		}

		return total;
	}

	// 8.9 カートが空か判定

	public synchronized boolean isEmpty() {

		return items.isEmpty();
	}
}