package com.sky.controller.category;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Employee;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-13
 */
@RestController
@RequestMapping("/admin/category")
@Api(tags = "分类管理")
@Slf4j
public class CategoryController {
    @Autowired
    private CategoryService categoryService;


    /**
     * 删除分类
     */
    @ApiOperation("删除分类")
    @DeleteMapping
    public Result delete(@RequestParam Long id){
        log.info("删除分类：{}",id);
        categoryService.delete(id);
        return Result.success();
    }

    /**
     * 新增分类
     */
    @ApiOperation("新增分类")
    @PostMapping
    public Result save(@RequestBody CategoryDTO categoryDTO){
        log.info("新增分类，分类数据：{}",categoryDTO);
        categoryService.save(categoryDTO);
        return Result.success();
    }

    /**
     * 分类分页查询
     */
    @ApiOperation("分类信息分页查询")
    @GetMapping("/page")
    public Result<PageResult> page(@RequestParam Integer page, 
                                  @RequestParam Integer pageSize,
                                  @RequestParam(required = false) String name,
                                  @RequestParam(required = false) Integer type){
        log.info("分类信息分页查询：page={}, pageSize={}, name={}, type={}", page, pageSize, name, type);
        CategoryPageQueryDTO categoryPageQueryDTO = new CategoryPageQueryDTO();
        categoryPageQueryDTO.setPage(page);
        categoryPageQueryDTO.setPageSize(pageSize);
        categoryPageQueryDTO.setName(name);
        categoryPageQueryDTO.setType(type);
        PageResult pageresult = categoryService.pageQuery(categoryPageQueryDTO);
        return Result.success(pageresult);
    }

    /**
     * 启用禁用分类
     */
    @ApiOperation("启用禁用分类")
    @PostMapping("/status/{status}")
    // @PathVariable注解表示获取路径中的参数
    public Result<String> startOrStop(@PathVariable Integer status, @RequestParam Long id){
        log.info("启用禁用分类:{} {}",status,id);
        categoryService.startOrStop(status,id);
        return Result.success();
    }

    /**
     * 根据id查询分类信息（查询回显）
     */
    @ApiOperation("根据id查询分类信息（查询回显）")
    @GetMapping("/{id}")
    public Result<Category> getById(@PathVariable Long id){
        log.info("根据id查询分类信息：{}",id);
        Category category = categoryService.getById(id);
        return Result.success(category);
    }

    /**
     * 编辑分类信息
     */
    @ApiOperation("编辑分类信息")
    @PutMapping
    public Result update(@RequestBody CategoryDTO categoryDTO){
        log.info("编辑分类信息：{}",categoryDTO);
        categoryService.update(categoryDTO);
        return Result.success();
    }
    
    /**
     * 根据类型查询分类
     */
    @ApiOperation("根据类型查询分类")
    @GetMapping("/list")
    public Result<List<Category>> list(@RequestParam(required = false) Integer type){
        log.info("根据类型查询分类：{}",type);
        List<Category> categories = categoryService.list(type);
        return Result.success(categories);
    }
}
