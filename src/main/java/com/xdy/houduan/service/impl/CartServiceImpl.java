package com.xdy.houduan.service.impl;

import com.xdy.houduan.mapper.CartMapper;
import com.xdy.houduan.mapper.ProductMapper;
import com.xdy.houduan.model.Cart;
import com.xdy.houduan.model.Product;
import com.xdy.houduan.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public List<Cart> findByUserId(Integer userId) {
        return cartMapper.findByUserId(userId);
    }

    @Override
    public Cart addItem(Integer userId, Integer productId, Integer quantity) {
        // 校验商品是否存在
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }

        // 直接使用 insertOrUpdate，利用数据库 ON DUPLICATE KEY 实现原子操作
        // 避免先查再更新的竞态条件导致数量双重计算
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        cartMapper.insertOrUpdate(cart);

        // 查询最终状态返回（包含关联的商品信息）
        return cartMapper.findByUserAndProduct(userId, productId);
    }

    @Override
    public boolean updateQuantity(Integer userId, Integer cartId, Integer quantity) {
        Cart existing = cartMapper.findByIdAndUserId(cartId, userId);
        if (existing == null) {
            return false;
        }
        return cartMapper.updateQuantity(cartId, userId, quantity) > 0;
    }

    @Override
    public boolean deleteItem(Integer userId, Integer cartId) {
        return cartMapper.deleteByIdAndUserId(cartId, userId) > 0;
    }

    @Override
    public int batchDelete(Integer userId, List<Integer> cartIds) {
        if (cartIds == null || cartIds.isEmpty()) return 0;
        return cartMapper.deleteByIdsAndUserId(userId, cartIds);
    }

    @Override
    public void clearCart(Integer userId) {
        cartMapper.deleteByUserId(userId);
    }

    @Override
    public int countByUserId(Integer userId) {
        return cartMapper.countByUserId(userId);
    }
}
