package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.example.entity.Services;
import com.example.mapper.CartMapper;
import com.example.mapper.ServicesMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 业务处理
 **/
@Service
public class ServicesService {

    @Resource
    private ServicesMapper servicesMapper;
    @Resource
    private CartMapper cartMapper;

    // 注入 Redis 工具类
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    // 定义 Redis 的 Key 前缀
    private static final String CACHE_SERVICES_KEY = "pet:services:";

    /**
     * 新增
     */
    public void add(Services services) {
        services.setViews(0);
        services.setSaleCount(0);
        String now = DateUtil.now(); // 获取当前时间
        services.setTime(now);
        servicesMapper.insert(services);

        // 新增商品后，清除“所有商品列表”的缓存，确保前端能刷出新的
        stringRedisTemplate.delete(CACHE_SERVICES_KEY + "all");
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        servicesMapper.deleteById(id);
        // 删除购物车的对应的商品
        cartMapper.deleteByServicesId(id);

        // 【Redis 优化】删除服务时，同步清除 Redis 中的单条缓存和列表缓存
        stringRedisTemplate.delete(CACHE_SERVICES_KEY + id);
        stringRedisTemplate.delete(CACHE_SERVICES_KEY + "all");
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

        // 【Redis 优化】修改服务后，数据变了，必须同步清除 Redis 旧缓存
        stringRedisTemplate.delete(CACHE_SERVICES_KEY + services.getId());
        stringRedisTemplate.delete(CACHE_SERVICES_KEY + "all");
    }

    /**
     * 根据ID查询（单条数据缓存）
     */
    public Services selectById(Integer id) {
        String key = CACHE_SERVICES_KEY + id;
        // 1. 先从 Redis 中获取缓存
        String json = stringRedisTemplate.opsForValue().get(key);

        // 2. 判断缓存是否存在
        if (StrUtil.isNotBlank(json)) {
            // 存在则直接转成对象返回，不查数据库
            return JSONUtil.toBean(json, Services.class);
        }

        // 3. 不存在则查询数据库
        Services services = servicesMapper.selectById(id);

        // 4. 查出来的数据如果不为空，存入 Redis，并设置过期时间为 30 分钟（防止占满内存）
        if (services != null) {
            stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(services), 30, TimeUnit.MINUTES);
        }
        return services;
    }

    /**
     * 查询所有（列表数据缓存）
     */
    public List<Services> selectAll(Services services) {
        // 如果带了查询条件（比如搜名字），直接查数据库，不走简单缓存
        if (services != null && (StrUtil.isNotBlank(services.getName()) || StrUtil.isNotBlank(services.getStatus()))) {
            return servicesMapper.selectAll(services);
        }

        String key = CACHE_SERVICES_KEY + "all";
        // 1. 先从 Redis 拿整个列表
        String json = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(json)) {
            return JSONUtil.toList(json, Services.class);
        }

        // 2. 没拿到则查数据库
        List<List<Services>> res;
        List<Services> list = servicesMapper.selectAll(services);

        // 3. 存入 Redis，设置过期时间为 10 分钟
        if (list != null && !list.isEmpty()) {
            stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(list), 10, TimeUnit.MINUTES);
        }
        return list;
    }

    /**
     * 分页查询
     */
    public PageInfo<Services> selectPage(Services services, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        // 这里会调用上面重写过的 selectAll，自动享受缓存红利（如果不带条件的话）
        List<Services> list = this.selectAll(services);
        return PageInfo.of(list);
    }
}