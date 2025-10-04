package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper {
    //根据openid查询
    @Select("select * from user where openid = #{openid}")
    User getUserByOpenId(String openid);
    //插入数据
    void insertUser(User user);

    Integer getUserCount(Map map);
}

