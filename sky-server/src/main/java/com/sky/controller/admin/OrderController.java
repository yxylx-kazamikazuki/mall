package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.bind.annotation.*;

@RestController("adminOrderController")
@Slf4j
@RequestMapping("/admin/order")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping("/conditionSearch")
    //订单搜索
    public Result<PageResult> pageOrder(OrdersPageQueryDTO ordersPageQueryDTO) {
        return Result.success(orderService.pageOrder(ordersPageQueryDTO));
    }

    @GetMapping("/statistics")
    //各个状态订单数量查询
    public Result<OrderStatisticsVO> countStatus() {
        return Result.success(orderService.countStatus());
    }

    //取消订单
    @PutMapping("/cancel")
    public Result cancelOrder(@RequestBody OrdersCancelDTO ordersCancelDTO) {
        orderService.cancelOrder(ordersCancelDTO);
        return Result.success();
    }

    //完成订单
    @PutMapping("/complete/{id}")
    public Result completeOrderById(@PathVariable Long id) {
        orderService.completeOrderById(id);
        return Result.success();
    }

    //接单
    @PutMapping("/confirm")
    public Result confirmOrderById(@RequestBody Long id) {
        orderService.confirmOrderById(id);
        return Result.success();
    }

    //查询订单详情
    @GetMapping("/details/{id}")
    public Result<OrderVO> details(@PathVariable Long id) {
        log.info("查询订单id为：{}的详情", id);
        return Result.success(orderService.detailOrderById(id));
    }

    //派送订单
    @PutMapping("/delivery/{id}")
    public Result deliveryOrder(@PathVariable Long id) {
        log.info("派送订单:{}",id);
        orderService.deliveryOrder(id);
        return Result.success();
    }

}
