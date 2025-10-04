package com.sky.mapper;


import com.sky.annontation.AutoFill;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {

    //添加口味
    //@AutoFill(OperationType.INSERT)
    @Insert("insert into dish_flavor(dish_id,name,value) values (#{dishId},#{name},#{value})")
    void addDishFlavor(DishFlavor flavor);

    //根据dishId查询
    @Select("select id,dish_id,name,value from dish_flavor where dish_id = #{dishId}")
    List<DishFlavor> getAllDishFlavor(Long dishId);


    //根据dishId修改口味信息
    //@AutoFill(OperationType.UPDATE)
    void updateDishFlavor(DishFlavor flavor);
    //根据dishId删除口味数据
    @Delete("delete from dish_flavor where dish_id = #{dishId}")
    void deleteDishFlavor(Long dishId);
}
