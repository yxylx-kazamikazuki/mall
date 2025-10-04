package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;
    //新增分类
    @Override
    public void addCategory(CategoryDTO categoryDTO) {
        //创建Category对象
        Category category = new Category();
        //对象属性拷贝
        BeanUtils.copyProperties(categoryDTO, category);
        //设置属性(1:启用，0:禁用)
        category.setStatus(StatusConstant.ENABLE);
        /*//记录创建时间，创建人，修改时间修改人
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setCreateUser(BaseContext.getCurrentId());
        category.setUpdateUser(BaseContext.getCurrentId());*/

        categoryMapper.addCategory(category);
    }
    //根据主键id删除
    @Override
    public void deleteCategoryById(Long id) {
        //查询到该id下是否关联了菜品,关联了就抛出业务异常
        Integer count = dishMapper.selectDishByCategoryId(id);
        if(count > 0){
            //说明关联了菜品
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }
        //查询到该id下是否关联了套餐,关联了就抛出业务异常
        count = setmealMapper.selectSetmealByCategoryId(id);
        if(count > 0){
            //说明关联了套餐
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        categoryMapper.deleteCategoryById(id);
    }
    //分类分页查询
    @Override
    public PageResult selectCategoryLimit(CategoryPageQueryDTO categoryPageQueryDTO) {
        long count = 0;
        //判断传过来的是否包含分类
        //包含分类就得到该分类的个数
        //不包含则得到总个数
        if(categoryPageQueryDTO.getType() != null){
            count = categoryMapper.getCountByType(categoryPageQueryDTO.getType());
        }else {
            count = categoryMapper.getCategoryCount();
        }
        Integer page = categoryPageQueryDTO.getPage();
        Integer pageSize = categoryPageQueryDTO.getPageSize();
        Integer start = (page - 1) * pageSize;
        List<Category> list = categoryMapper.selectLimit(categoryPageQueryDTO.getName(),categoryPageQueryDTO.getType(),start,pageSize);
        return new PageResult(count,list);
    }
    //根据主键id修改状态
    @Override
    public void updateStatus(Integer status, Long id) {
        Category category = Category.builder()
                .status(status)
                .id(id)
                /*.updateTime(LocalDateTime.now())
                .updateUser(BaseContext.getCurrentId())*/
                .build();

        categoryMapper.update(category);
    }
    //修改分类
    @Override
    public void updateCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO,category);
        //修改时间和记录人
        /*category.setUpdateTime(LocalDateTime.now());
        category.setUpdateUser(BaseContext.getCurrentId());*/
        categoryMapper.update(category);
    }
    //根据type查询
    @Override
    public List<Category> list(Integer type) {
        return categoryMapper.selectByType(type);
    }
}
