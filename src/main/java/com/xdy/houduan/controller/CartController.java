package com.xdy.houduan.controller;

import com.xdy.houduan.common.Result;
import com.xdy.houduan.mapper.SysUserMapper;
import com.xdy.houduan.model.*;
import com.xdy.houduan.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private SysUserMapper sysUserMapper;

    private Integer getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) return null;
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        return user != null ? user.getId() : null;
    }

    @GetMapping("/list")
    public Result<List<Cart>> list() {
        try {
            Integer userId = getCurrentUserId();
            if (userId == null) return Result.error("未登录或会话已过期");
            return Result.success(cartService.findByUserId(userId));
        } catch (Exception e) {
            return Result.error("加载购物车失败: " + e.getMessage());
        }
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody CartAddRequest req) {
        try {
            req.validate();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }

        Integer userId = getCurrentUserId();
        if (userId == null) return Result.error("未登录");

        try {
            cartService.addItem(userId, req.getProductId(), req.getQuantity());
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
        return Result.success("已添加到购物车", null);
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody CartUpdateRequest req) {
        try {
            req.validate();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }

        Integer userId = getCurrentUserId();
        if (userId == null) return Result.error("未登录");

        boolean updated = cartService.updateQuantity(userId, req.getCartId(), req.getQuantity());
        if (!updated) return Result.error("购物车项不存在或无权操作");
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/delete/{cartId}")
    public Result<Void> delete(@PathVariable Integer cartId) {
        Integer userId = getCurrentUserId();
        if (userId == null) return Result.error("未登录");

        boolean deleted = cartService.deleteItem(userId, cartId);
        if (!deleted) return Result.error("购物车项不存在或无权操作");
        return Result.success("已移除", null);
    }

    @PostMapping("/batch-delete")
    public Result<Integer> batchDelete(@RequestBody CartBatchDeleteRequest req) {
        try {
            req.validate();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }

        Integer userId = getCurrentUserId();
        if (userId == null) return Result.error("未登录");

        int count = cartService.batchDelete(userId, req.getCartIds());
        return Result.success("已移除" + count + "件商品", count);
    }

    @DeleteMapping("/clear")
    public Result<Void> clear() {
        Integer userId = getCurrentUserId();
        if (userId == null) return Result.error("未登录");

        cartService.clearCart(userId);
        return Result.success("购物车已清空", null);
    }

    @GetMapping("/count")
    public Result<Integer> count() {
        Integer userId = getCurrentUserId();
        if (userId == null) return Result.success(0);
        return Result.success(cartService.countByUserId(userId));
    }
}
