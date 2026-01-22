package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.entity.User;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-18
 */
@Mapper
public interface UserMapper {

    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);


    @Insert("insert into user (openid, create_time) values (#{openid}, #{createTime})")
    void insert(User user);


    @Select("select count(id) from user where create_time< #{beginTime}")
    Integer countTotal(Map map);
    @Select("select count(id) from user where create_time >= #{beginTime} and create_time <= #{endTime}")
    Integer countNewUser(Map map);
}
