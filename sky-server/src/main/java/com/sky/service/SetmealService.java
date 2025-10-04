package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetmealService {
    //新增套餐
    void addsetmeal(SetmealDTO setmealDTO);
    //分页查询
    PageResult pagesetmeal(SetmealPageQueryDTO setmealPageQueryDTO);

    //设置起售，停售
    void updateSetmealStatus(Integer status, Long id);
    //批量删除
    void deleteSetmealByIds(List<Long> ids);

    //根据id查询
    SetmealVO getSetmealById(Long id);

    //修改套餐
    void updateSetmeal(SetmealDTO setmealDTO);

    /**
     * 条件查询
     * @param setmeal
     * @return
     */
    List<Setmeal> list(Setmeal setmeal);

    /**
     * 根据id查询菜品选项
     * @param id
     * @return
     */
    List<DishItemVO> getDishItemById(Long id);
}
