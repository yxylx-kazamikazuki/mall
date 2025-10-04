package com.sky.mapper;

import com.sky.annontation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper {

    //根据categoryId查询菜品数量
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer selectDishByCategoryId(Long categoryId);

    //新增菜品
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into dish(name,category_id,price,image,description,status,create_time,update_time,create_user,update_user)" +
            " values (#{name},#{categoryId},#{price},#{image},#{description},#{status},#{createTime},#{updateTime},#{createUser},#{updateUser}) ")
    void addDish(Dish dish);


    //根据分类id查询菜品
    @Select("select id,name,category_id,price,image,description,status,create_time,update_time,create_user,update_user " +
            "from dish where category_id = #{categoryId} and status = #{status}")
    List<Dish> list(Dish dish);

    //查询总个数
    @Select("select count(*) from dish")
    long selectCount();

    //分页查询
    List<Dish> SelectLimitDish(DishPageQueryDTO dishPageQueryDTO);


    //根据name查询id
    @Select("select id from dish where name = #{name}")
    Long selectDishId(String name);

    //根据id查询菜品
    @Select("select id,name,category_id,price,image,description,status,create_time,update_time,create_user,update_user from dish where id = #{id}")
    Dish selectDishById(Long id);

    @AutoFill(OperationType.UPDATE)
    //根据主键id，修改菜品信息
    void updateDish(Dish dish);

    //根据主键id,批量删除
    void deleteDishByIds(List<Long> ids);




}
