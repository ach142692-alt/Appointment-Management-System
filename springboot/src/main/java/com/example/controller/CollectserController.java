package com.example.controller;

import com.example.common.Result;
import com.example.entity.Collectser;
import com.example.service.CollectserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端操作接口
 **/
@RestController
@RequestMapping("/collectser")
public class CollectserController {

    @Resource
    private CollectserService collectserService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Collectser collectser) {
        collectserService.add(collectser);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        collectserService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Collectser collectser) {
        collectserService.updateById(collectser);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Collectser collectser = collectserService.selectById(id);
        return Result.success(collectser);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Collectser collectser) {
        List<Collectser> list = collectserService.selectAll(collectser);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Collectser collectser,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Collectser> page = collectserService.selectPage(collectser, pageNum, pageSize);
        return Result.success(page);
    }

}