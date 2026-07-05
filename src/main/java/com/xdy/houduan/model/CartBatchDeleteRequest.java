package com.xdy.houduan.model;

import lombok.Data;
import java.util.List;

@Data
public class CartBatchDeleteRequest {
    private List<Integer> cartIds;

    public void validate() {
        if (cartIds == null || cartIds.isEmpty()) {
            throw new IllegalArgumentException("请选择要删除的商品");
        }
        if (cartIds.size() > 50) {
            throw new IllegalArgumentException("单次最多删除50件商品");
        }
        for (Integer id : cartIds) {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("购物车项ID不合法");
            }
        }
    }
}
