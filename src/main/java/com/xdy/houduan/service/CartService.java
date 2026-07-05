package com.xdy.houduan.service;

import com.xdy.houduan.model.Cart;

import java.util.List;

public interface CartService {

    List<Cart> findByUserId(Integer userId);

    Cart addItem(Integer userId, Integer productId, Integer quantity);

    boolean updateQuantity(Integer userId, Integer cartId, Integer quantity);

    boolean deleteItem(Integer userId, Integer cartId);

    int batchDelete(Integer userId, List<Integer> cartIds);

    void clearCart(Integer userId);

    int countByUserId(Integer userId);
}
