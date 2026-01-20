package com.sky.mapper;

import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

import java.util.List;

@Mapper
public interface OrderMapper {
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("INSERT INTO orders (number, status, pay_status, order_time, amount, user_id, address_book_id, phone, consignee, address, remark, cancel_reason, rejection_reason, cancel_time, estimated_delivery_time, delivery_status, delivery_time, pack_amount, tableware_number, tableware_status, checkout_time, user_name) " +
            "VALUES (#{number}, #{status}, #{payStatus}, #{orderTime}, #{amount}, #{userId}, #{addressBookId}, #{phone}, #{consignee}, #{address}, #{remark}, #{cancelReason}, #{rejectionReason}, #{cancelTime}, #{estimatedDeliveryTime}, #{deliveryStatus}, #{deliveryTime}, #{packAmount}, #{tablewareNumber}, #{tablewareStatus}, #{checkoutTime}, #{userName})")
    void insert(Orders order);

    /**
     * 批量插入订单详情数据
     */
    @Insert("<script>" +
            "INSERT INTO order_detail (order_id, dish_id, name, number, amount, image) VALUES " +
            "<foreach collection='list' item='orderDetail' separator=','> " +
            "(#{orderDetail.orderId}, #{orderDetail.dishId}, #{orderDetail.name}, #{orderDetail.number}, #{orderDetail.amount}, #{orderDetail.image}) " +
            "</foreach>" +
            "</script>")
    void insertBatch(List<OrderDetail> orderDetails);
}
