package com.sky.controller.notify;

import com.sky.service.OrderService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-21
 */
@RestController
@RequestMapping("/user/order")
@Slf4j
@Api(tags = "支付回调接口")
public class PayNotifyController {
    @Autowired
    private OrderService orderService;
    @RequestMapping("/payment/{id}")
    public void paySuccessNotify(@PathVariable("id") Long id) {
        log.info("支付成功回调，订单ID：{}", id);
        orderService.payment(id);
    }

}
