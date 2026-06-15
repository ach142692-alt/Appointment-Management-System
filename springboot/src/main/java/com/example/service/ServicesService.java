package com.example.service;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Services;
import com.example.exception.CustomException;
import com.example.mapper.CartMapper;
import com.example.mapper.ServicesMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 业务处理
 **/
@Service
public class ServicesService {

    @Resource
    private ServicesMapper servicesMapper;
    @Resource
    CartMapper cartMapper;

    /**
     * 新增
     */
    public void add(Services services) {
        services.setViews(0);
        services.setSaleCount(0);
        String now = DateUtil.now(); // 获取当前时间
        services.setTime(now);
        servicesMapper.insert(services);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        servicesMapper.deleteById(id);
        // 删除购物车的对应的商品
        cartMapper.deleteByServicesId(id);
    }

    /**
     * 修改
     */
    public void updateById(Services services) {
        servicesMapper.updateById(services);
        if ("下架".equals(services.getStatus())){
            // 删除购物车的对应的商品
            cartMapper.deleteByServicesId(services.getId());
        }
    }

    /**
     * 根据ID查询
     */
    public Services selectById(Integer id) {
        return servicesMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Services> selectAll(Services services) {
        return servicesMapper.selectAll(services);
    }

    /**
     * 分页查询
     */
    public PageInfo<Services> selectPage(Services services, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Services> list = servicesMapper.selectAll(services);
        return PageInfo.of(list);
    }

}