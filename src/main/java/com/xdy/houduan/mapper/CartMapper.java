package com.xdy.houduan.mapper;

import com.xdy.houduan.model.Cart;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CartMapper {

    @Select("SELECT c.*, p.name as productName, p.price as productPrice, p.photo_url as productPhotoUrl, " +
            "p.descp as productDescp, cat.name as productCategoryName " +
            "FROM cart c INNER JOIN product p ON c.product_id = p.id " +
            "LEFT JOIN category cat ON p.cat_id = cat.id " +
            "WHERE c.user_id = #{userId} ORDER BY c.created_at DESC")
    List<Cart> findByUserId(@Param("userId") Integer userId);

    @Select("SELECT c.*, p.name as productName, p.price as productPrice, p.photo_url as productPhotoUrl, " +
            "p.descp as productDescp, cat.name as productCategoryName " +
            "FROM cart c INNER JOIN product p ON c.product_id = p.id " +
            "LEFT JOIN category cat ON p.cat_id = cat.id " +
            "WHERE c.user_id = #{userId} AND c.product_id = #{productId}")
    Cart findByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    @Select("SELECT c.*, p.name as productName, p.price as productPrice, p.photo_url as productPhotoUrl, " +
            "p.descp as productDescp, cat.name as productCategoryName " +
            "FROM cart c INNER JOIN product p ON c.product_id = p.id " +
            "LEFT JOIN category cat ON p.cat_id = cat.id " +
            "WHERE c.id = #{id} AND c.user_id = #{userId}")
    Cart findByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);

    @Insert("INSERT INTO cart (user_id, product_id, quantity) VALUES (#{userId}, #{productId}, #{quantity}) " +
            "ON DUPLICATE KEY UPDATE quantity = quantity + #{quantity}")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertOrUpdate(Cart cart);

    @Update("UPDATE cart SET quantity = #{quantity} WHERE id = #{id} AND user_id = #{userId}")
    int updateQuantity(@Param("id") Integer id, @Param("userId") Integer userId, @Param("quantity") Integer quantity);

    @Delete("DELETE FROM cart WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);

    @Delete("<script>DELETE FROM cart WHERE user_id = #{userId} AND id IN " +
            "<foreach item='id' collection='ids' open='(' separator=',' close=')'>#{id}</foreach></script>")
    int deleteByIdsAndUserId(@Param("userId") Integer userId, @Param("ids") List<Integer> ids);

    @Delete("DELETE FROM cart WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Integer userId);

    @Select("<script>SELECT c.*, p.name as productName, p.price as productPrice, p.photo_url as productPhotoUrl, " +
            "p.descp as productDescp, cat.name as productCategoryName " +
            "FROM cart c INNER JOIN product p ON c.product_id = p.id " +
            "LEFT JOIN category cat ON p.cat_id = cat.id " +
            "WHERE c.id IN " +
            "<foreach item='id' collection='ids' open='(' separator=',' close=')'>#{id}</foreach></script>")
    List<Cart> findByIds(@Param("ids") List<Integer> ids);

    @Select("SELECT IFNULL(SUM(quantity), 0) FROM cart WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Integer userId);
}
