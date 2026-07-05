package com.xdy.houduan.model;

import lombok.Data;

@Data
public class CartUpdateRequest {
    private Integer cartId;
    private Integer quantity;

    public void validate() {
        if (cartId == null || cartId <= 0) {
            throw new IllegalArgumentException("购物车项ID不合法");
        }
        if (quantity == null || quantity < 1 || quantity > 999) {
            throw new IllegalArgumentException("数量应在1-999之间");
        }
    }
}
