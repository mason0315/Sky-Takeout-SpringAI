package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.AddressBookService;
import com.sky.service.OrderService;
import com.sky.service.ShoppingCartService;
import com.sky.vo.OrderSubmitVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-20
 */
@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private AddressBookService addressBookService;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 订单提交
     */
    @Transactional
    @Override
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        // 处理各种异常
        // 检查地址ID是否为空
        Long addressBookId = ordersSubmitDTO.getAddressBookId();
        if (addressBookId == null || addressBookId <= 0) {
            // 如果地址ID为空或无效，尝试获取用户的默认地址
            AddressBook defaultAddress = new AddressBook();
            defaultAddress.setUserId(BaseContext.getCurrentId());
            defaultAddress.setIsDefault(1); // 默认地址
            List<AddressBook> defaultAddresses = addressBookService.list(defaultAddress);
            if (defaultAddresses != null && !defaultAddresses.isEmpty()) {
                addressBookId = defaultAddresses.get(0).getId();
            } else {
                // 如果没有默认地址，尝试获取用户的第一条地址
                AddressBook userAddress = new AddressBook();
                userAddress.setUserId(BaseContext.getCurrentId());
                List<AddressBook> userAddresses = addressBookService.list(userAddress);
                if (userAddresses != null && !userAddresses.isEmpty()) {
                    addressBookId = userAddresses.get(0).getId();
                }
            }
        }

        // 再次检查地址ID是否有效
        if (addressBookId == null || addressBookId <= 0) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        // 获取地址信息
        AddressBook addressBook = addressBookService.getById(addressBookId);
        if (addressBook == null) {
            throw new AddressBookBusinessException("指定的地址不存在，不能下单");
        }

        // 验证地址是否属于当前用户
        Long userId = BaseContext.getCurrentId();
        if (!addressBook.getUserId().equals(userId)) {
            throw new AddressBookBusinessException("所选地址不属于当前用户，不能下单");
        }

        //处理购物车为空
        ShoppingCart shoppingCart=new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        if(list==null||list.size()==0){
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        //向订单表中插入一条数据
        Orders orders=new Orders();
        // 先手动设置容易出错的字段
        if (ordersSubmitDTO.getPackAmount() != null) {
            orders.setPackAmount(ordersSubmitDTO.getPackAmount());
        } else {
            orders.setPackAmount(0); // 设置默认值
        }
        if (ordersSubmitDTO.getTablewareNumber() != null) {
            orders.setTablewareNumber(ordersSubmitDTO.getTablewareNumber());
        } else {
            orders.setTablewareNumber(0); // 设置默认值
        }
        if (ordersSubmitDTO.getTablewareStatus() != null) {
            orders.setTablewareStatus(ordersSubmitDTO.getTablewareStatus());
        } else {
            orders.setTablewareStatus(0); // 设置默认值
        }
        if (ordersSubmitDTO.getDeliveryStatus() != null) {
            orders.setDeliveryStatus(ordersSubmitDTO.getDeliveryStatus());
        } else {
            orders.setDeliveryStatus(1); // 设置默认值为立即送出
        }
        // 复制其他属性，排除已经处理的字段
        orders.setAddressBookId(ordersSubmitDTO.getAddressBookId());
        orders.setPayMethod(ordersSubmitDTO.getPayMethod());
        orders.setRemark(ordersSubmitDTO.getRemark());
        orders.setEstimatedDeliveryTime(ordersSubmitDTO.getEstimatedDeliveryTime());
        orders.setAmount(ordersSubmitDTO.getAmount());
        
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserId(userId);
        orderMapper.insert(orders);
        //向订单明细表中插入多条数据
        List<OrderDetail> orderDetails=new ArrayList<>();
        for(ShoppingCart cart:list){
            OrderDetail orderDetail=new OrderDetail();
            BeanUtils.copyProperties(cart,orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderDetails.add(orderDetail);
        }
        orderMapper.insertBatch(orderDetails);
        //清空购物车
        shoppingCartMapper.deleteByUserId(userId);
        //封装订单数据
        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                .id(orders.getId())
                .orderNumber(orders.getNumber())
                .orderTime(orders.getOrderTime())
                .orderAmount(orders.getAmount())
                .build();
        //返回订单数据
        return orderSubmitVO;
    }
}
