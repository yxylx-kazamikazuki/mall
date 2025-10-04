package com.sky.service.impl;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SetmealServiceImpl implements SetmealService {
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    CategoryMapper categoryMapper;

    //新增套餐
    @Transactional//添加事务
    @Override
    public void addsetmeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        setmealMapper.addSetmeal(setmeal);
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes == null) {
            return;
        }
        for (SetmealDish setmealDish : setmealDishes) {
            Long setmealId = setmealMapper.getIdByName(setmeal.getName());
            setmealDish.setSetmealId(setmealId);
            setmealDishMapper.insertSetmealDish(setmealDish);
        }
    }
    //分页查询
    @Override
    public PageResult pagesetmeal(SetmealPageQueryDTO setmealPageQueryDTO) {
        //查询得到总个数
        Integer count = setmealMapper.getCount();
        //得到分页查询的起始索引
        Integer start = (setmealPageQueryDTO.getPage() - 1) * setmealPageQueryDTO.getPageSize();
        //并把起始索引赋值给page
        setmealPageQueryDTO.setPage(start);
        //查询得到集合
        List<SetmealVO> list = setmealMapper.pagesetmeal(setmealPageQueryDTO);
        //遍历集合设置分类名
        if(list != null) {
            for (int i = 0; i < list.size(); i++) {
                Long categoryId = list.get(i).getCategoryId();
                String categoryName = categoryMapper.selectCategoryNameById(categoryId);
                //设置分类名
                list.get(i).setCategoryName(categoryName);
            }
        }
        //将集合和个数封装为pageResult返回
        return new PageResult(count, list);
    }
    //设置起售，停售
    @Override
    public void updateSetmealStatus(Integer status, Long id) {
        Setmeal setmeal = Setmeal.builder().status(status).id(id).build();
        setmealMapper.updateSetmeal(setmeal);
    }
    //批量删除
    @Transactional//添加事务
    @Override
    public void deleteSetmealByIds(List<Long> ids) {
        setmealMapper.deleteSetmealByIds(ids);
        //还要删除setmealId关联的setmeal_dish表
        setmealDishMapper.deleteSetmealDishBySetmealIds(ids);
    }

    //根据id查询
    @Override
    public SetmealVO getSetmealById(Long id) {
        //根据主键id查询到套餐基本表
        Setmeal setmeal = setmealMapper.selectSetmealById(id);

        SetmealVO setmealVO = new SetmealVO();

        BeanUtils.copyProperties(setmeal, setmealVO);
        //得到分类id
        Long categoryId = setmealVO.getCategoryId();
        //根据分类id查询到分类名，再将分类名赋值给setmealVO对象
        setmealVO.setCategoryName(categoryMapper.selectCategoryNameById(categoryId));
        //根据seamealId查询到setmeal_dish集合
        List<SetmealDish> list = setmealDishMapper.selectSetmealDishBySetmealId(id);
        //将集合赋值给setmealVO对象
        setmealVO.setSetmealDishes(list);
        return setmealVO;
    }
    //修改套餐
    @Transactional//添加事务
    @Override
    public void updateSetmeal(SetmealDTO setmealDTO) {
        //修改套餐表
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        setmealMapper.updateSetmeal(setmeal);


        //修改套餐菜品表
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes == null) {
            return;
        }
        //先根据setmealId删除套餐菜品表
        Long setmealId = setmeal.getId();
        setmealDishMapper.deleteSetmealDishById(setmealId);
        //再添加套餐菜品表
        //遍历集合添加
        for (SetmealDish setmealDish : setmealDishes) {
            setmealDishMapper.insertSetmealDish(setmealDish);
        }
    }

    /**
     * 条件查询
     * @param setmeal
     * @return
     */
    public List<Setmeal> list(Setmeal setmeal) {
        List<Setmeal> list = setmealMapper.list(setmeal);
        return list;
    }

    /**
     * 根据id查询菜品选项
     * @param id
     * @return
     */
    public List<DishItemVO> getDishItemById(Long id) {
        return setmealMapper.getDishItemBySetmealId(id);
    }
}
