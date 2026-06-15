package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Collectser;
import com.example.exception.CustomException;
import com.example.mapper.CollectserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务处理
 **/
@Service
public class CollectserService {

    @Resource
    private CollectserMapper collectserMapper;

    /**
     * 新增
     */
    public void add(Collectser collectser) {
        collectser.setTime(DateUtil.now());
        collectserMapper.insert(collectser);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        collectserMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Collectser collectser) {
        collectserMapper.updateById(collectser);
    }

    /**
     * 根据ID查询
     */
    public Collectser selectById(Integer id) {
        return collectserMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Collectser> selectAll(Collectser collectser) {
        return collectserMapper.selectAll(collectser);
    }

    /**
     * 分页查询
     */
    public PageInfo<Collectser> selectPage(Collectser collectser, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Collectser> list = collectserMapper.selectAll(collectser);
        return PageInfo.of(list);
    }

}