package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-14
 */
@Mapper
public interface DishFlavorsMapper {
    /**
     * 插入菜品口味数据
     */
    @Insert("insert into dish_flavor (dish_id, name, value) values (#{dishId}, #{name}, #{value})")
    void insert(DishFlavor dishFlavor);
    @Delete("delete from dish_flavor where dish_id = #{id}")
    void deleteByDishId(Long id);
    @Select("select * from dish_flavor where dish_id = #{id}") // Added value attribute
    List<DishFlavor> getByDishId(Long id);
}
