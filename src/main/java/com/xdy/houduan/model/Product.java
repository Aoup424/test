package com.xdy.houduan.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Product {
    private Integer id;
    private String name;
    private String photoUrl;
    private Double price;
    private String descp;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date releaseDate;
    private Integer catId;
    /** 关联查询的分类名称 */
    private String categoryName;
    /** 该商品的总购买数量 */
    private Long orderCount;
}
