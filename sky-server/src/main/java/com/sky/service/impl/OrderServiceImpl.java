package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    OrderDetailMapper orderDetailMapper;

    //订单搜索
    @Override
    public PageResult pageOrder(OrdersPageQueryDTO ordersPageQueryDTO) {
        Integer start = (ordersPageQueryDTO.getPage() - 1) * ordersPageQueryDTO.getPageSize();
        ordersPageQueryDTO.setPage(start);
        Integer count = orderMapper.countOrders();
        List<Orders> orders = orderMapper.pageOrders(ordersPageQueryDTO);
        return new PageResult(count, orders);
    }
    //各个状态订单数量查询
    @Override
    public OrderStatisticsVO countStatus() {
        OrderStatisticsVO orderStatisticsVO = new OrderStatisticsVO();
        //待派送
        Integer countThree = orderMapper.countOrdersStatus(Orders.CONFIRMED);//已接单
        orderStatisticsVO.setToBeConfirmed(countThree);
        //派送中
        Integer countFour = orderMapper.countOrdersStatus(Orders.DELIVERY_IN_PROGRESS);//派送中
        orderStatisticsVO.setConfirmed(countFour);
        //待接单
        Integer countOne = orderMapper.countOrdersStatus(Orders.PENDING_PAYMENT);//待付款
        Integer countTwo = orderMapper.countOrdersStatus(Orders.TO_BE_CONFIRMED);//待接单
        orderStatisticsVO.setDeliveryInProgress(countOne + countTwo);

        return orderStatisticsVO;
        
    }
    //取消订单
    @Transactional//添加事务
    @Override
    public void cancelOrder(OrdersCancelDTO ordersCancelDTO) {
        //修改订单状态来实现
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersCancelDTO, orders);
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    //完成订单
    @Override
    public void completeOrderById(Long id) {
        //修改订单状态
        OrdersConfirmDTO ordersConfirmDTO = new OrdersConfirmDTO();
        ordersConfirmDTO.setId(id);
        ordersConfirmDTO.setStatus(Orders.COMPLETED);
        orderMapper.updateOrdersStatus(ordersConfirmDTO);
    }

    //接单
    @Override
    public void confirmOrderById(Long id) {
        Orders orders = new Orders();
        orders.setId(id);
        orders.setStatus(Orders.CONFIRMED);
        LocalDateTime estimatedDeliveryTime = LocalDateTime.now().plusMinutes(60);
        orders.setEstimatedDeliveryTime(estimatedDeliveryTime);
        orderMapper.update(orders);
    }

    //查询订单详情
    @Override
    public OrderVO detailOrderById(Long id) {
        OrderVO orderVO = new OrderVO();
        //根据id查询订单表
        Orders orders = orderMapper.selectOrdersById(id);
        //根据orderid查询订单明细表
        List<OrderDetail> orderDetailList = orderDetailMapper.selectListByOrderId(id);
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    //派送订单
    @Override
    public void deliveryOrder(Long id) {
        //修改订单状态
        Orders orders = new Orders();
        orders.setId(id);
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);
        orders.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(20));
        orderMapper.update(orders);
    }


    //用户下单

    @Transactional
    @Override
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        //处理各种业务异常(地址簿，购物车为空)
        AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        if(addressBook == null){
            //抛出业务异常
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        //查询当前用户购物车数据
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(shoppingCart);
        if(shoppingCartList == null || shoppingCartList.size() == 0){
            //抛出业务异常
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        //向订单表插入一条数据
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserId(userId);
        orderMapper.insertOrders(orders);
        //向订单明细表插入n条数据
        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : shoppingCartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderDetailList.add(orderDetail);
        }
        //将集合批量添加进订单明细表
        orderDetailMapper.insertList(orderDetailList);

        //清空该用户购物车数据
        shoppingCartMapper.deleteByUserId(shoppingCart);
        //封装VO返回结果
        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                .orderNumber(orders.getNumber())
                .orderTime(orders.getOrderTime())
                .id(orders.getId())
                .orderAmount(orders.getAmount())
                .build();
        return orderSubmitVO;
    }

}
