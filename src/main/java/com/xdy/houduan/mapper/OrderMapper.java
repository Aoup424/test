package com.xdy.houduan.mapper;

import com.xdy.houduan.model.Order;
import com.xdy.houduan.model.OrderItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {

    @Insert("INSERT INTO t_order(order_no, user_id, total_amount, status, receiver_name, receiver_phone, address, pay_method) " +
            "VALUES(#{orderNo}, #{userId}, #{totalAmount}, #{status}, #{receiverName}, #{receiverPhone}, #{address}, #{payMethod})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertOrder(Order order);

    @Insert("INSERT INTO t_order_item(order_id, product_id, product_name, product_photo, price, quantity) " +
            "VALUES(#{orderId}, #{productId}, #{productName}, #{productPhoto}, #{price}, #{quantity})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertOrderItem(OrderItem item);

    @Select("SELECT * FROM t_order WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Order> findByUserId(Integer userId);

    @Select("SELECT * FROM t_order WHERE id = #{id}")
    Order findById(Integer id);

    @Select("SELECT * FROM t_order_item WHERE order_id = #{orderId}")
    List<OrderItem> findItemsByOrderId(Integer orderId);

    @Update("UPDATE t_order SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    @Update("UPDATE t_order SET status = 'paid', paid_at = NOW() WHERE id = #{id} AND status = 'pending'")
    int markPaid(Integer id);

    @Select("SELECT COUNT(*) FROM t_order WHERE user_id = #{userId}")
    int countByUserId(Integer userId);

    @Select("SELECT * FROM t_order WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Order> findByUserIdWithLimit(@Param("userId") Integer userId, @Param("limit") int limit);

    @Delete("DELETE FROM t_order WHERE id = #{id}")
    int deleteById(Integer id);
}
