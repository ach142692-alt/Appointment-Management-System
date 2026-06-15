package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Categoryser;
import com.example.exception.CustomException;
import com.example.mapper.CategoryserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务处理
 **/
@Service
public class CategoryserService {

    @Resource
    private CategoryserMapper categoryserMapper;

    /**
     * 新增
     */
    public void add(Categoryser categoryser) {
        categoryserMapper.insert(categoryser);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        categoryserMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Categoryser categoryser) {
        categoryserMapper.updateById(categoryser);
    }

    /**
     * 根据ID查询
     */
    public Categoryser selectById(Integer id) {
        return categoryserMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Categoryser> selectAll(Categoryser categoryser) {
        return categoryserMapper.selectAll(categoryser);
    }

    /**
     * 分页查询
     */
    public PageInfo<Categoryser> selectPage(Categoryser categoryser, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Categoryser> list = categoryserMapper.selectAll(categoryser);
        return PageInfo.of(list);
    }

}