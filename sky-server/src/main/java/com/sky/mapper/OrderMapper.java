package com.sky.mapper;

import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import net.bytebuddy.description.field.FieldDescription;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    //订单搜索
    List<Orders> pageOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    //查询总个数
    @Select("select count(*) from orders")
    Integer countOrders();

    //查询各种状态的订单个数
    @Select("select count(id) from orders where status = #{status}")
    Integer countOrdersStatus(Integer status);

    //取消订单（修改订单状态）
    @Update("update orders set status = #{status} where id = #{id}")
    void updateOrdersStatus(OrdersConfirmDTO ordersConfirmDTO);
    //取消订单（插入取消原因,时间）
    @Insert("insert into orders(cancel_reason,cancel_time) values " +
            "(#{cancelReason},#{cancelTime})")
    void insertOrdersCancel(String cancelReason, LocalDateTime cancelTime);
    /*//完成订单（插入送达时间）
    void insertOrdersDelivery(Orders orders);*/

    //插入订单
    void insertOrders(Orders orders);

    //查询超时订单
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> overTimeOrders(Integer status,LocalDateTime orderTime);

    //根据主键id查询
    @Select("select * from orders where id = #{id}")
    Orders selectOrdersById(Long id);


    //更新订单数据
    void update(Orders orders);

    //统计指定时间的额营业额（已完成订单）

    Double sumByMap(Map map);



}
