package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealDishMapper {


    //新增
    @Insert("insert into setmeal_dish(setmeal_id,dish_id,name,price,copies) " +
            "values (#{setmealId},#{dishId},#{name},#{price},#{copies})")
    void insertSetmealDish(SetmealDish setmealDish);
    //根据setmealId查询
    @Select("select id,setmeal_id,dish_id,name,price,copies from setmeal_dish")
    List<SetmealDish> selectSetmealDishBySetmealId(Long setmealId);

    //根据setmealId删除
    @Delete("delete from setmeal_dish where setmeal_id = #{setmealId}")
    void deleteSetmealDishById(Long setmealId);

    //根据setmealId集合删除
    void deleteSetmealDishBySetmealIds(List<Long> setmealIds);


}
