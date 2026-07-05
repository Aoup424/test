package com.xdy.houduan.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Cart {
    private Integer id;
    private Integer userId;
    private Integer productId;
    private Integer quantity;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createdAt;

    /** 关联查询的商品名称 */
    private String productName;
    /** 关联查询的商品价格 */
    private Double productPrice;
    /** 关联查询的商品图片 */
    private String productPhotoUrl;
    /** 关联查询的商品描述 */
    private String productDescp;
    /** 关联查询的商品分类名称 */
    private String productCategoryName;
}
