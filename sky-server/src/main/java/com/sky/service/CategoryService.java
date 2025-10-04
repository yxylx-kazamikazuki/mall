package com.sky.service;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;

import java.util.List;

public interface CategoryService {

    //新增分类
    void addCategory(CategoryDTO categoryDTO);
    //根据id删除
    void deleteCategoryById(Long id);
    //分类分页查询
    PageResult selectCategoryLimit(CategoryPageQueryDTO categoryPageQueryDTO);
    //根据id修改状态
    void updateStatus(Integer status,Long id);
    //修改分类
    void updateCategory(CategoryDTO categoryDTO);
    //根据type查询分类
    List<Category> list(Integer type);



}
