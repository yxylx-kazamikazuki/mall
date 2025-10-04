package com.sky.mapper;



import com.sky.annontation.AutoFill;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {
    //新增分类
    @AutoFill(value = OperationType.INSERT)
    void addCategory(Category category);
    //根据id删除
    @Delete("delete from category where id = #{id}")
    void deleteCategoryById(Long id);
    //查询个数
    long getCategoryCount();
    long getCountByType(Integer type);

    //分类分页查询
    List<Category> selectLimit(String name,Integer type,Integer start,Integer pageSize);

    //根据主键id修改数据
    @AutoFill(value = OperationType.UPDATE)
    void update(Category category);

    //根据type查询
    List<Category> selectByType(Integer type);

    //根据id查询分类名
    @Select("select name from category where id = #{id}")
    String selectCategoryNameById(Long id);


}
