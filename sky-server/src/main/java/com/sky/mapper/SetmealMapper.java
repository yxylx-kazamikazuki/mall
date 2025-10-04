package com.sky.mapper;

import com.sky.annontation.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealMapper {

    //根据id查询个数
    //根据categoryId查询套餐数量
    @Select("select count(id) from setmeal where category_id = #{categoryId}")
    Integer selectSetmealByCategoryId(Long categoryId);
    //新增套餐
    @AutoFill(OperationType.INSERT)
    @Insert("insert into setmeal(category_id,name,price,status,description,image) values " +
            "(#{categoryId},#{name},#{price},#{status},#{description},#{image})")
    void addSetmeal(Setmeal setmeal);
    //查询总个数
    @Select("select count(*) from setmeal")
    Integer getCount();
    //分页查询
    List<SetmealVO> pagesetmeal(SetmealPageQueryDTO setmealPageQueryDTO);

    //修改套餐表
    @AutoFill(OperationType.UPDATE)
    void updateSetmeal(Setmeal setmeal);
    //批量删除
    void deleteSetmealByIds(List<Long> ids);

    //根据id查询
    @Select("select category_id,name,price,status,description,image,update_time from setmeal where id = #{id}")
    Setmeal selectSetmealById(Long id);
    //根据name查询id
    @Select("select id from setmeal where name = #{name}")
    Long getIdByName(String name);


    /**
     * 动态条件查询套餐
     * @param setmeal
     * @return
     */
    List<Setmeal> list(Setmeal setmeal);

    /**
     * 根据套餐id查询菜品选项
     * @param setmealId
     * @return
     */
    @Select("select sd.name, sd.copies, d.image, d.description " +
            "from setmeal_dish sd left join dish d on sd.dish_id = d.id " +
            "where sd.setmeal_id = #{setmealId}")
    List<DishItemVO> getDishItemBySetmealId(Long setmealId);
}
