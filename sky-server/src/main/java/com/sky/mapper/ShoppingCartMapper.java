package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {

    //查询
    List<ShoppingCart> list(ShoppingCart shoppingCart);

    //添加购物车
    @Insert("insert into shopping_cart(name,image,user_id,dish_id,setmeal_id,dish_flavor,number,amount,create_time)" +
            "values (#{name},#{image},#{userId},#{dishId},#{setmealId},#{dishFlavor},#{number},#{amount},#{createTime})")
    void add(ShoppingCart shoppingCart);

    @Update("update shopping_cart set  number = #{number} where id = #{id} ;")
    //修改数量
    void updateNumber(ShoppingCart shoppingCart);

    //通过userId查询购物车
    @Select("select name,image,amount,number,dish_flavor from shopping_cart where user_id = #{userId}")
    List<ShoppingCart> selectByUserId(Long userId);

    //查询数量
    Integer getCount(ShoppingCart shoppingCart);

    //删除整条数据
    void deleteByUserId(ShoppingCart shoppingCart);

}
