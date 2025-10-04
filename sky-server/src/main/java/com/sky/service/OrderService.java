package com.sky.service;


import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

public interface OrderService {

    //订单搜索
    PageResult pageOrder(OrdersPageQueryDTO ordersPageQueryDTO);
    //各个状态订单数量查询
    OrderStatisticsVO countStatus();

    //取消订单
    void cancelOrder(OrdersCancelDTO ordersCancelDTO);
    //完成订单
    void completeOrderById(Long id);
    //接单
    void confirmOrderById(Long id);

    //查询订单详情
    OrderVO detailOrderById(Long id);

    //派送订单
    void deliveryOrder(Long id);

    //用户下单
    OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO);

}
