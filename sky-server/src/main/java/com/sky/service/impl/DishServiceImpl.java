package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorsMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-14
 */
@Service
@Slf4j
public class DishServiceImpl implements DishService {
    @Autowired
    DishMapper dishMapper;
    @Autowired
    DishFlavorsMapper dishFlavorsMapper;
    @Autowired
    SetmealDishMapper setmealDishMapper;
    /**
     * 新增菜品
     */
    @Transactional
    @Override
    public void save(DishDTO dishDTO) {
        log.info("新增菜品：{}",dishDTO);
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.insert(dish);
        log.info("新增菜品成功，菜品ID：{}",dish.getId());
        log.info("新增菜品的口味：{}",dishDTO.getFlavors());
       dishDTO.getFlavors().forEach(dishFlavor -> {
           dishFlavor.setDishId(dish.getId());
           dishFlavorsMapper.insert(dishFlavor);
       });
       log.info("新增菜品口味成功");
    }

    /**
     * 菜品分页查询
     */
    @Override
    public PageResult page(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        Page<DishVO> pageInfo = dishMapper.page(dishPageQueryDTO);
        return new PageResult(pageInfo.getTotal(),pageInfo.getResult());
    }

    /**
     * 菜品批量删除
     */
    @Override
    @Transactional
    public void delete(List<Long> ids) {
        //判断菜品能否删除-是否存在起售状态的菜品
        for(Long id : ids){
            Dish dish = dishMapper.getById(id);
            if(dish.getStatus() == StatusConstant.ENABLE){
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        //判断菜品是否有关联套餐
        List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(ids);
        if(setmealIds != null && setmealIds.size() > 0){
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        //删除菜品
        for (Long id : ids){
            dishMapper.delete(id);
            dishFlavorsMapper.deleteByDishId(id);
        }
    }

    /**
     * 查询回显
     * @param id
     */
    @Override
    public DishVO getById(Long id) {
        Dish dish = dishMapper.getById(id);
        List<DishFlavor> dishFlavors = dishFlavorsMapper.getByDishId(id);
        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish,dishVO);
        dishVO.setFlavors(dishFlavors);
        return dishVO;
    }

    @Override
    @Transactional
    public void startOrStop(Long id) {
       Dish dish = dishMapper.getById(id);
      if(dish.getStatus() == StatusConstant.ENABLE){
          dish.setStatus(StatusConstant.DISABLE);
      }else{
          dish.setStatus(StatusConstant.ENABLE);
      }
      dishMapper.update(dish);
    }

    /**
     * 修改菜品
     */
    @Override
    @Transactional
    public void update(DishDTO dishDTO) {
        log.info("修改菜品：{}",dishDTO);
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.update(dish);
        dishFlavorsMapper.deleteByDishId(dish.getId());
        dishDTO.getFlavors().forEach(dishFlavor -> {
            dishFlavor.setDishId(dish.getId());
            dishFlavorsMapper.insert(dishFlavor);
        });
    }


    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            List<DishFlavor> flavors = dishFlavorsMapper.getByDishId(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }
}
