package com.sky.task;



import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;
@Component
@Slf4j
public class OrderTask {

    @Autowired
    public OrderMapper orderMapper;
    /*
    处理超时未支付订单
    * */
    @Scheduled(cron = "0 * * * * ?")//每分钟自动检查有没有超时未支付订单
    public void processTimeOrder(){
        log.info("定时处理超时未支付订单：{}", LocalDateTime.now());
        //查询超时的未支付订单
        LocalDateTime orderTime = LocalDateTime.now().plusMinutes(-15);
        List<Orders> ordersList = orderMapper.overTimeOrders(Orders.PENDING_PAYMENT, orderTime);
        if(ordersList != null && ordersList.size() > 0){
            for (Orders orders : ordersList) {
                orders.setStatus(Orders.CANCELLED);
                //订单取消原因
                orders.setCancelReason("订单超时，自动取消");
                orders.setCancelTime(LocalDateTime.now());
                //更新订单数据
                orderMapper.update(orders);
            }
        }
    }
    /*
    * 处理超时派送中订单
    *
    * */
    @Scheduled(cron = "0 0 1 * * ?")//每天凌晨1点自动检查有没有超时派送中订单
    public void processTime(){
        log.info("定时处理一直在派送中订单：{}", LocalDateTime.now());
        //查询超时的派送中订单
        LocalDateTime orderTime = LocalDateTime.now().plusMinutes(-60);
        List<Orders> ordersList = orderMapper.overTimeOrders(Orders.DELIVERY_IN_PROGRESS,orderTime);
        if(ordersList != null && ordersList.size() > 0){
            for (Orders orders : ordersList){
                /*
                * 设置
                * */
                orders.setStatus(Orders.COMPLETED);
                //更新订单数据
                orderMapper.update(orders);
            }
        }
    }
}
