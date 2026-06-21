package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.example.entity.Goods;
import com.example.mapper.CartMapper;
import com.example.mapper.GoodsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 业务处理（整合 Redis 缓存版）
 **/
@Service
public class GoodsService {

    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private CartMapper cartMapper;

    // 1. 注入 Redis 模板和 JSON 映射工具
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 2. 定义统一的 Redis Key
    private static final String GOODS_CACHE_KEY = "pet:goods:all";

    /**
     * 新增 -> 清除缓存
     */
    public void add(Goods goods) {
        goods.setViews(0);
        goods.setSaleCount(0);
        String now = DateUtil.now();
        goods.setTime(now);
        goodsMapper.insert(goods);

        // 数据变了，清除缓存
        clearGoodsCache();
    }

    /**
     * 删除 -> 清除缓存
     */
    @Transactional
    public void deleteById(Integer id) {
        goodsMapper.deleteById(id);
        cartMapper.deleteByGoodsId(id);

        // 数据变了，清除缓存
        clearGoodsCache();
    }

    /**
     * 修改 -> 清除缓存
     */
    public void updateById(Goods goods) {
        goodsMapper.updateById(goods);
        if ("下架".equals(goods.getStatus())){
            cartMapper.deleteByGoodsId(goods.getId());
        }

        // 数据变了，清除缓存
        clearGoodsCache();
    }

    /**
     * 根据ID查询（这里也可以加个局部缓存，但核心是全量缓存，这里保持原样或走全量皆可）
     */
    public Goods selectById(Integer id) {
        return goodsMapper.selectById(id);
    }

    /**
     * 查询所有 -> 引入 Redis 缓存支撑高性能商城
     */
    public List<Goods> selectAll(Goods goods) {
        // 条件判断：如果用户带了复杂的查询条件（如按分类、名字搜索），直接穿透去查 MySQL
        if (goods != null && (StrUtil.isNotBlank(goods.getName()) || StrUtil.isNotBlank(goods.getStatus()))) {
            return goodsMapper.selectAll(goods);
        }

        try {
            // 1. 从 Redis 尝试获取数据
            String jsonStr = stringRedisTemplate.opsForValue().get(GOODS_CACHE_KEY);
            if (StrUtil.isNotBlank(jsonStr)) {
                // 反序列化回 List 并直接返回
                return objectMapper.readValue(jsonStr, new TypeReference<List<Goods>>() {});
            }

            // 2. 缓存未命中（布式锁/空判断略，做基础即可），去数据库查
            List<Goods> list = goodsMapper.selectAll(goods);
            if (list == null) {
                list = new ArrayList<>();
            }

            // 3. 将结果打包塞进 Redis，设置过期时间为 10 分钟
            String jsonResult = objectMapper.writeValueAsString(list);
            stringRedisTemplate.opsForValue().set(GOODS_CACHE_KEY, jsonResult, 10, TimeUnit.MINUTES);

            return list;
        } catch (Exception e) {
            e.printStackTrace();
            // 如果 Redis 发生网络异常，降级去查数据库，保证系统不崩溃
            return goodsMapper.selectAll(goods);
        }
    }

    /**
     * 分页查询
     */
    public PageInfo<Goods> selectPage(Goods goods, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        // 这里会自动调用带有 Redis 优化的 selectAll 逻辑
        List<Goods> list = this.selectAll(goods);
        return PageInfo.of(list);
    }

    /**
     * 辅助方法：统一清理商品缓存
     */
    private void clearGoodsCache() {
        stringRedisTemplate.delete(GOODS_CACHE_KEY);
    }
}