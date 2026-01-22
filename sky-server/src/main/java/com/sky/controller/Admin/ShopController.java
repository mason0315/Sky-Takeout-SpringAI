package com.sky.controller.Admin;

import com.sky.annotation.AutoFill;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-14
 */
@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Api(tags = "管理端店铺相关接口")
@Slf4j
public class ShopController {
    @Autowired
    private RedisTemplate redisTemplate;
    public static final String shopStatus = "SHOP_STATUS";
    /**
     * 设置营业状态
     */
    @PutMapping("/{status}")
    @ApiOperation(value = "设置营业状态")
    public Result setStatus(@PathVariable Integer status){
        log.info("设置营业状态：{}",status==1?"营业中":"打烊中");
        //将状态值保存到Redis中
        redisTemplate.opsForValue().set(shopStatus,status);
        return Result.success();
    }


    /**
     * 获取营业状态
     */
    @GetMapping("/status")
    @ApiOperation(value = "获取营业状态")
    public Result<Integer> getStatus(){
        Integer status = (Integer) redisTemplate.opsForValue().get(shopStatus);
        log.info("获取营业状态：{}",status==1?"营业中":"打烊中");
        return Result.success(status);
    }

}
