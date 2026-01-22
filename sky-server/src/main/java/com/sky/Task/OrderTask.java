package com.sky.Task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import io.netty.channel.ChannelHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-21
 */
@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;
    /**
     * 订单超时取消任务
     */
    @Scheduled(cron = "0 0/1 * * * ?")
    public void orderTimeOutCancelTask() {
        log.info("订单超时取消任务执行了");
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.TO_BE_CONFIRMED, time);
        if (ordersList != null && !ordersList.isEmpty()) {
            for (Orders orders : ordersList) {
                orders.setStatus(Orders.CANCELLED);
                orders.setCancelReason("订单超时取消");
                orders.setCancelTime(LocalDateTime.now());
                orderMapper.update(orders);
            }
        }
    }


    /**
     * 处理一直处于派送中的订单
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void orderConfirm() {
        log.info("处理一直处于派送中的订单");
        LocalDateTime confirmTime = LocalDateTime.now().plusMinutes(-60);
        orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, confirmTime);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, confirmTime);
        if (ordersList != null && !ordersList.isEmpty()) {
            for (Orders orders : ordersList) {
                orders.setStatus(Orders.COMPLETED);
                orderMapper.update(orders);
            }
        }
    }
}
