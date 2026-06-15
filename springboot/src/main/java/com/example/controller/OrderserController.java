package com.example.controller;

import com.example.common.Result;
import com.example.entity.Orderser;
import com.example.service.OrderserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端操作接口
 **/
@RestController
@RequestMapping("/orderser")
public class OrderserController {

    @Resource
    private OrderserService orderserService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Orderser orderser) {
        orderserService.add(orderser);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        orderserService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Orderser orderser) {
        orderserService.updateById(orderser);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Orderser orderser = orderserService.selectById(id);
        return Result.success(orderser);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Orderser orderser) {
        List<Orderser> list = orderserService.selectAll(orderser);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Orderser orderser,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Orderser> page = orderserService.selectPage(orderser, pageNum, pageSize);
        return Result.success(page);
    }

}