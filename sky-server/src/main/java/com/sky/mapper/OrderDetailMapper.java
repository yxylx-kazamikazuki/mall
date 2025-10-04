package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderDetailMapper {

    //批量添加
    void insertList(List<OrderDetail> orderDetailList);

    //根据orderId查询
    @Select("select * from order_detail where order_id = #{orderId}")
    List<OrderDetail> selectListByOrderId(Long orderId);
}
