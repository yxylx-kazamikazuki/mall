package com.sky.controller.admin;

import com.sky.dto.DishDTO;

import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/admin/dish")
public class DishController {
    @Autowired
    private DishService dishService;

    //新增菜品
    @PostMapping
    public Result<String> addDish(@RequestBody DishDTO dishDTO){

        dishService.addDish(dishDTO);

        return Result.success();
    }
    //根据主键id查询菜品
    @GetMapping("/{id}")
    public Result<DishVO> getDishById(@PathVariable Long id){
        return Result.success(dishService.selectDish(id));

    }

    //根据分类id查询菜品
    @GetMapping("/list")
    public Result<List<Dish>> getDishListByCategoryId(Long categoryId){
        return Result.success(dishService.getDishListByCategoryId(categoryId));

    }
    //菜品分页查询
    @GetMapping("/page")
    public Result<PageResult> getDishListByPage(DishPageQueryDTO dishPageQueryDTO){
        return Result.success(dishService.selectDishByPage(dishPageQueryDTO));
    }

    //修改菜品
    @PutMapping
    public Result<String> updateDish(@RequestBody DishDTO dishDTO){
        dishService.updateDish(dishDTO);
        return Result.success();
    }
    //菜品起售，停售
    @PostMapping("/status/{status}")
    public Result<String> updateStatus(@PathVariable Integer status ,Long id){
        dishService.updateStatus(status,id);
        return Result.success();
    }
    //根据主键id,批量删除
    @DeleteMapping
    public Result<String> deleteDishByIds(@RequestParam List<Long> ids){
        dishService.deleteDishByIds(ids);
        return Result.success();
    }


}
