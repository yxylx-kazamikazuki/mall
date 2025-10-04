package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private CategoryMapper categoryMapper;
    //新增菜品
    @Transactional//spring事务
    @Override
    public void addDish(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        /*//设置创建时间，创建人
        dish.setCreateTime(LocalDateTime.now());
        dish.setCreateUser(BaseContext.getCurrentId());
        //设置修改时间，修改人
        dish.setUpdateTime(LocalDateTime.now());
        dish.setUpdateUser(BaseContext.getCurrentId());*/
        //添加菜品
        dishMapper.addDish(dish);
        //添加口味
        List<DishFlavor> list = dishDTO.getFlavors();
        //如果集合不为空，说明有口味
        if(list != null && list.size() > 0){
            //查询刚刚添加的菜品的id
            Long id = dishMapper.selectDishId(dish.getName());
            //遍历集合将菜品id赋值给dishId
            for (int i = 0; i < list.size(); i++) {
                list.get(i).setDishId(id);
                //添加口味
                dishFlavorMapper.addDishFlavor(list.get(i));
            }
        }
    }
    //根据主键id查询菜品
    @Override
    public DishVO selectDish(Long id) {
        //查询菜品
        Dish dish = dishMapper.selectDishById(id);
        //根据dishId,查询该菜品的口味
        List<DishFlavor> list = dishFlavorMapper.getAllDishFlavor(id);
        //根据分类id查询分类名
        String categoryName = categoryMapper.selectCategoryNameById(dish.getCategoryId());
        //将要返回的数据封装进DishAndFlavorResult中
        return new DishVO(dish.getId(),dish.getName(),dish.getCategoryId(),dish.getPrice(),dish.getImage(),dish.getDescription(),dish.getStatus(),dish.getUpdateTime(),categoryName,list);
    }

    //根据分类id查询菜品
    @Override
    public List<Dish> getDishListByCategoryId(Long categoryId) {
        Dish dish = new Dish();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);
        return dishMapper.list(dish);
    }


    @Override
    public PageResult selectDishByPage(DishPageQueryDTO dishPageQueryDTO) {
        //查询到总个数
        long count = dishMapper.selectCount();
        //得到分页查询的起始索引
        Integer start = (dishPageQueryDTO.getPage() - 1) * dishPageQueryDTO.getPageSize();
        //并把起始索引赋值给page
        dishPageQueryDTO.setPage(start);
        //调用方法查询
        List<Dish> list = dishMapper.SelectLimitDish(dishPageQueryDTO);
        //返回(利用PageResult 封装返回值)
        return new PageResult(count,list);
    }
    //修改菜品信息
    @Transactional//spring事务
    @Override
    public void updateDish(DishDTO dishDTO) {
        Dish dish = new Dish();
        //对象属性拷贝
        BeanUtils.copyProperties(dishDTO,dish);
        //修改菜品表
        dishMapper.updateDish(dish);
        //根据dishId，先删除原有的口味数据
        dishFlavorMapper.deleteDishFlavor(dish.getId());
        //再插入新数据
        List<DishFlavor> list = dishDTO.getFlavors();
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setDishId(dish.getId());
            dishFlavorMapper.addDishFlavor(list.get(i));
        }
    }
    //菜品起售，停售
    @Override
    public void updateStatus(Integer status, Long id) {
        Dish dish = Dish.builder()
                        .status(status)
                        .id(id)
                        .build();

        dishMapper.updateDish(dish);
    }
    //根据主键id,批量删除
    @Transactional//添加事务
    @Override
    public void deleteDishByIds(List<Long> ids) {
        dishMapper.deleteDishByIds(ids);
        //根据dishId删除关联的口味表
        for (int i = 0; i < ids.size(); i++) {
            dishFlavorMapper.deleteDishFlavor(ids.get(i));
        }

    }

    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorMapper.getAllDishFlavor(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);

        }

        return dishVOList;
    }
}
