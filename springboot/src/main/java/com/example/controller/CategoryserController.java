package com.example.controller;

import com.example.common.Result;
import com.example.entity.Categoryser;
import com.example.service.CategoryserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端操作接口
 **/
@RestController
@RequestMapping("/categoryser")
public class CategoryserController {

    @Resource
    private CategoryserService categoryserService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Categoryser categoryser) {
        categoryserService.add(categoryser);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        categoryserService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Categoryser categoryser) {
        categoryserService.updateById(categoryser);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Categoryser categoryser = categoryserService.selectById(id);
        return Result.success(categoryser);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Categoryser categoryser) {
        List<Categoryser> list = categoryserService.selectAll(categoryser);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Categoryser categoryser,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Categoryser> page = categoryserService.selectPage(categoryser, pageNum, pageSize);
        return Result.success(page);
    }

}