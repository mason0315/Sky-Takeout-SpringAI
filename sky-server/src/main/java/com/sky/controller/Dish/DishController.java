package com.sky.controller.Dish;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-14
 */
@RestController
@RequestMapping("/admin/dish")
@Api(tags = "菜品管理")
@Slf4j
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 新增菜品
     *
     * @param dishDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增菜品")
    public Result Save(@RequestBody DishDTO dishDTO) {
        String key = "dish_" + dishDTO.getCategoryId();
        redisTemplate.delete(key);
        log.info("删除缓存：{}", key);
        log.info("新增菜品：{}", dishDTO);
        dishService.save(dishDTO);
        return Result.success();
    }

    /**
     * 菜品分页查询
     */
    @GetMapping("/page")
    @ApiOperation("菜品分页查询")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO) {
        log.info("菜品分页查询：{}", dishPageQueryDTO);
        PageResult pageResult = dishService.page(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 批量删除
     */
    @DeleteMapping
    @ApiOperation("批量删除")
    public Result delete(@RequestParam List<Long> ids) {
        extracted();
        log.info("批量删除：{}", ids);
        dishService.delete(ids);
        return Result.success();
    }

    /**
     * 查询回显
     */
    @GetMapping("/{id}")
    @ApiOperation("查询回显")
    public Result<DishVO> get(@PathVariable Long id) {
        log.info("查询回显：{}", id);
        DishVO dishVO = dishService.getById(id);
        return Result.success(dishVO);
    }


    /**
     * 起售停售
     */
    @PostMapping("/status/{status}")
    @ApiOperation("起售停售")
    public Result startOrStop(Long id) {
        // 删除所有菜品缓存，包括分类缓存
        extracted();
        log.info("起售停售：{}", id);
        dishService.startOrStop(id);
        return Result.success();
    }

    /**
     * 修改菜品
     */
    @PutMapping
    @ApiOperation("修改菜品")
    public Result update(@RequestBody DishDTO dishDTO) {
        // 删除所有菜品缓存，包括分类缓存
        extracted();
        log.info("修改菜品：{}", dishDTO);
        dishService.update(dishDTO);
        return Result.success();
    }

    private void extracted() {
        // 删除所有菜品缓存，包括分类缓存
        Set keys = redisTemplate.keys("dish_*");
        redisTemplate.delete(keys);
    }
}
