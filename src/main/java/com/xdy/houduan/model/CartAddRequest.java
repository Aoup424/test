package com.xdy.houduan.model;

import lombok.Data;

@Data
public class CartAddRequest {
    private Integer productId;
    private Integer quantity = 1;

    public void validate() {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("商品ID不合法");
        }
        if (quantity == null || quantity < 1 || quantity > 999) {
            throw new IllegalArgumentException("数量应在1-999之间");
        }
    }
}
