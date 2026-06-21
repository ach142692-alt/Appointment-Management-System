package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 业务处理：服务订单（整合 Redis 分布式锁高并发安全版）
 **/
@Service
public class OrderserService {

    @Resource
    private OrderserMapper orderserMapper;

    @Resource
    private ServicesMapper servicesMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private OrderserDetailMapper orderserDetailMapper;

    @Resource
    private CartMapper cartMapper;

    // 1. 注入 Redis 模板
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 服务下单接口 -> 引入 Redis 用户级分布式锁防止并发流水的余额超扣
     */
    @Transactional
    public void add(Orderser orderser) {
        // 2. 定义锁的 Key（针对当前预约下单的用户加锁，防连击、防并发越权）
        String lockKey = "pet:lock:orderser:" + orderser.getUserId();
        // 10秒后自动过期，防止由于系统异常或宕机导致死锁
        Boolean isLock = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, "processing", 10, TimeUnit.SECONDS);

        // 3. 未抢到锁的并发请求直接拦截拦截
        if (Boolean.FALSE.equals(isLock)) {
            throw new CustomException("您的预约请求正在处理中，请勿重复点击！");
        }

        try {
            // 【核心业务逻辑开始】
            orderser.setStatus("待接单");
            orderser.setTime(DateUtil.now());
            // 随机订单编号
            String orderNo = DateUtil.format(new Date(), "yyyyMMdd") + System.currentTimeMillis() + RandomUtil.randomNumbers(4);
            orderser.setOrderNo(orderNo);
            orderserMapper.insert(orderser);
            Integer orderId = orderser.getId();

            List<Cart> cartList = orderser.getCartList();
            User user = userMapper.selectById(orderser.getUserId());
            BigDecimal totalPrice = BigDecimal.ZERO;

            for (Cart cart : cartList) {
                Integer servicesId = cart.getServicesId();
                Services services = servicesMapper.selectById(servicesId);

                // 服务无需扣库存，只增加销量
                services.setSaleCount(services.getSaleCount() + cart.getNum());
                servicesMapper.updateById(services);

                // 新增【服务订单详情】
                OrderserDetail detail = new OrderserDetail();
                detail.setNum(cart.getNum());
                detail.setServicesId(servicesId);
                detail.setServicesImg(services.getImg());
                detail.setServicesName(services.getName());
                detail.setServicesPrice(services.getPrice());
                detail.setOrderId(orderId);
                orderserDetailMapper.insert(detail);

                // 删除购物车
                if (cart.getId() != null) {
                    cartMapper.deleteById(cart.getId());
                }

                totalPrice = totalPrice.add(services.getPrice().multiply(BigDecimal.valueOf(cart.getNum())));
            }

            // 严格的并发安全：余额判断与实时扣减
            if (user.getAccount().compareTo(totalPrice) < 0) {
                throw new CustomException("对不起，您的账户余额不足，请充值！");
            }
            user.setAccount(user.getAccount().subtract(totalPrice));
            userMapper.updateById(user);

            orderser.setTotal(totalPrice);
            orderserMapper.updateById(orderser);
            // 【核心业务逻辑结束】

        } finally {
            // 4. 无论业务最终成功还是失败抛出异常，必须在 finally 中安全释放分布式锁
            stringRedisTemplate.delete(lockKey);
        }
    }

    /**
     * 删除
     */
    @Transactional
    public void deleteById(Integer id) {
        orderserMapper.deleteById(id);
        orderserDetailMapper.deleteByOrderId(id);
    }

    /**
     * 修改
     */
    @Transactional
    public void updateById(Orderser orderser) {
        if ("已取消".equals(orderser.getStatus())) {
            Integer userId = orderser.getUserId();
            User user = userMapper.selectById(userId);
            user.setAccount(user.getAccount().add(orderser.getTotal()));
            userMapper.updateById(user);
        }
        orderserMapper.updateById(orderser);
    }

    /**
     * 根据ID查询
     */
    public Orderser selectById(Integer id) {
        return orderserMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Orderser> selectAll(Orderser orderser) {
        return orderserMapper.selectAll(orderser);
    }

    /**
     * 分页查询
     */
    public PageInfo<Orderser> selectPage(Orderser orderser, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orderser> list = orderserMapper.selectAll(orderser);
        for (Orderser o : list) {
            OrderserDetail detail = new OrderserDetail();
            detail.setOrderId(o.getId());
            List<OrderserDetail> detailList = orderserDetailMapper.selectAll(detail);
            o.setOrderDetailList(detailList);
        }
        return PageInfo.of(list);
    }
}