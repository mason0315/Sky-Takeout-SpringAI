package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.vo.SalesTop10ReportVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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

    /**
     * 根据id查询订单
     * @param id
     */
    @Select("select * from orders where id=#{id}")
    Orders getById(Long id);

    /**
     * 根据状态统计订单数量
     * @param status
     */
    @Select("select count(id) from orders where status = #{status}")
    Integer countStatus(Integer status);
    
    void update(Orders orders);
    
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);
    @Select("select * from orders where status = #{status} and order_time < #{time}")
    List<Orders> getByStatusAndOrderTimeLT(Integer status, LocalDateTime time);

    Double sumByMap(Map<String, Object> map);

    @Select("select count(id) from orders where order_time >= #{beginTime} and order_time <= #{endTime} and status=#{status}")
    Integer countValid(Map<String, Object> map);

    @Select("select count(id) from orders where order_time >= #{beginTime} and order_time <= #{endTime}")
    Integer countTotal(Map<String, Object> map);

    @Select("select od.name,sum(od.number) as number from order_detail od,orders o where od.order_id=o.id and o.order_time >= #{beginTime} and o.order_time <= #{endTime} and o.status=#{status} group by od.name order by number desc limit 10")
    List<Map<String, Object>> getSalesTop10ByTime(Map<String, Object> map);

}
