package com.xdy.houduan.mapper;

import com.xdy.houduan.model.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("SELECT p.*, c.name as categoryName, " +
            "(SELECT IFNULL(SUM(oi.quantity), 0) FROM t_order_item oi WHERE oi.product_id = p.id) AS orderCount " +
            "FROM product p LEFT JOIN category c ON p.cat_id = c.id ORDER BY p.id DESC")
    List<Product> findAllWithCategory();

    @Select("SELECT p.*, c.name as categoryName, " +
            "(SELECT IFNULL(SUM(oi.quantity), 0) FROM t_order_item oi WHERE oi.product_id = p.id) AS orderCount " +
            "FROM product p LEFT JOIN category c ON p.cat_id = c.id WHERE p.id = #{id}")
    Product findByIdWithCategory(@Param("id") Integer id);

    @Select("SELECT * FROM product WHERE id = #{id}")
    Product findById(@Param("id") Integer id);

    @Insert("INSERT INTO product (name, photo_url, price, descp, release_date, cat_id) " +
            "VALUES (#{name}, #{photoUrl}, #{price}, #{descp}, #{releaseDate}, #{catId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("UPDATE product SET name=#{name}, photo_url=#{photoUrl}, price=#{price}, " +
            "descp=#{descp}, release_date=#{releaseDate}, cat_id=#{catId} WHERE id=#{id}")
    int update(Product product);

    @Delete("DELETE FROM product WHERE id=#{id}")
    int deleteById(@Param("id") Integer id);

    @Select("SELECT COUNT(*) FROM product")
    long count();

    List<Product> search(@Param("name") String name,
                         @Param("catId") Integer catId,
                         @Param("minPrice") Double minPrice,
                         @Param("maxPrice") Double maxPrice,
                         @Param("offset") Integer offset,
                         @Param("size") Integer size);

    int searchCount(@Param("name") String name,
                    @Param("catId") Integer catId,
                    @Param("minPrice") Double minPrice,
                    @Param("maxPrice") Double maxPrice);
}
