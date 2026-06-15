package com.example.controller;

import com.example.common.Result;
import com.example.entity.Commentser;
import com.example.service.CommentserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端操作接口
 **/
@RestController
@RequestMapping("/commentser")
public class CommentserController {

    @Resource
    private CommentserService commentserService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Commentser commentser) {
        commentserService.add(commentser);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        commentserService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Commentser commentser) {
        commentserService.updateById(commentser);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Commentser commentser = commentserService.selectById(id);
        return Result.success(commentser);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Commentser commentser) {
        List<Commentser> list = commentserService.selectAll(commentser);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Commentser commentser,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Commentser> page = commentserService.selectPage(commentser, pageNum, pageSize);
        return Result.success(page);
    }

}