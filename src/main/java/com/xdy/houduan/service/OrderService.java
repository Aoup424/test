package com.xdy.houduan.service;

import com.xdy.houduan.mapper.CartMapper;
import com.xdy.houduan.mapper.OrderMapper;
import com.xdy.houduan.model.Cart;
import com.xdy.houduan.model.Order;
import com.xdy.houduan.model.OrderItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CartMapper cartMapper;

    @Transactional
    public Order createOrder(Integer userId, List<Cart> cartItems,
                             String receiverName, String receiverPhone,
                             String address, String payMethod) {
        double total = 0;
        for (Cart c : cartItems) {
            total += c.getProductPrice() * c.getQuantity();
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus("pending");
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setAddress(address);
        order.setPayMethod(payMethod);
        orderMapper.insertOrder(order);

        for (Cart c : cartItems) {
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(c.getProductId());
            item.setProductName(c.getProductName());
            item.setProductPhoto(c.getProductPhotoUrl());
            item.setPrice(c.getProductPrice());
            item.setQuantity(c.getQuantity());
            orderMapper.insertOrderItem(item);
        }

        // 删除购物车中已结算的商品
        java.util.List<Integer> cartIds = new java.util.ArrayList<>();
        for (Cart c : cartItems) {
            cartIds.add(c.getId());
        }
        cartMapper.deleteByIdsAndUserId(userId, cartIds);

        return order;
    }

    public Order getOrderWithItems(Integer orderId) {
        Order order = orderMapper.findById(orderId);
        if (order != null) {
            order.setItems(orderMapper.findItemsByOrderId(orderId));
        }
        return order;
    }

    public String generateOrderNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String ts = sdf.format(new Date());
        int rand = new Random().nextInt(9000) + 1000;
        return ts + rand;
    }
}
