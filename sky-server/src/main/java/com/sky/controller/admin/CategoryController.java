package com.sky.controller.admin;


import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/category")
@Slf4j
public class CategoryController {
    @Autowired
    private CategoryService categoryService;

    //新增分类
    @PostMapping
    public Result<String> addCategory(@RequestBody CategoryDTO categoryDTO) {
        log.info("新增分类为:{}", categoryDTO);
        categoryService.addCategory(categoryDTO);
        //修改完清理缓存
        return Result.success();
    }
    //根据id删除
    @DeleteMapping
    public Result<String> deleteCategoryById(Long id) {
        log.info("删除员工id为：{}",id);
        categoryService.deleteCategoryById(id);
        return Result.success();
    }
    //分类分页查询
    @GetMapping("/page")
    public Result<PageResult> selectCategoryLimit(CategoryPageQueryDTO categoryPageQueryDTO) {
        return Result.success(categoryService.selectCategoryLimit(categoryPageQueryDTO));
    }

    //根据主键id修改状态
    @PostMapping("/status/{status}")
    public Result<String> updateStatus(@PathVariable Integer status,Long id){

        categoryService.updateStatus(status,id);

        return Result.success();
    }
    //修改分类
    @PutMapping
    public Result<String> updateCategory(@RequestBody CategoryDTO categoryDTO){
        categoryService.updateCategory(categoryDTO);
        return Result.success();
    }
    //根据tpye类型查询分类
    @GetMapping("/list")
    public Result<List<Category>> selectByType(Integer type){
        log.info("要查询的分类类型为:{}",type);
        return Result.success(categoryService.list(type));
    }

}
