package com.example.controller;

import com.example.common.Result;
import com.example.entity.Services;
import com.example.service.ServicesService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端操作接口
 **/
@RestController
@RequestMapping("/services")
public class ServicesController {

    @Resource
    private ServicesService servicesService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Services services) {
        servicesService.add(services);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        servicesService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Services services) {
        servicesService.updateById(services);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Services services = servicesService.selectById(id);
        return Result.success(services);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Services services) {
        List<Services> list = servicesService.selectAll(services);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Services services,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Services> page = servicesService.selectPage(services, pageNum, pageSize);
        return Result.success(page);
    }

}