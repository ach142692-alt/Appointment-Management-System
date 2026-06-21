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
 * 业务处理（整合 Redis 分布式锁高并发安全版）
 **/
@Service
public class OrdersService {

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private OrderDetailMapper orderDetailMapper;
    @Resource
    private CartMapper cartMapper;

    // 1. 注入 Redis 模板
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 购物车批量和单个商品 通用的下单接口 -> 引入 Redis 分布式锁防止超卖与余额超扣
     */
    @Transactional
    public void add(Orders orders) {
        // 2. 定义锁的 Key（针对当前下单的用户加锁，防止同一个用户连击或者多设备并发破坏数据一致性）
        String lockKey = "pet:lock:order:" + orders.getUserId();
        // 设置锁的独占标识，15秒后自动过期（防止业务卡死导致死锁）
        Boolean isLock = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, "on_processing", 15, TimeUnit.SECONDS);

        // 3. 没抢到锁，直接拦截，抛出友好提示
        if (Boolean.FALSE.equals(isLock)) {
            throw new CustomException("服务器拥挤，您的下单申请正在处理中，请勿重复提交！");
        }

        try {
            // 【核心业务逻辑开始】
            orders.setStatus("待接单");
            orders.setTime(DateUtil.now());
            // 随机的订单编号
            String orderNo = DateUtil.format(new Date(), "yyyyMMdd") + System.currentTimeMillis() + RandomUtil.randomNumbers(4);
            orders.setOrderNo(orderNo);
            ordersMapper.insert(orders);
            Integer orderId = orders.getId();
            List<Cart> cartList = orders.getCartList();
            User user = userMapper.selectById(orders.getUserId());
            BigDecimal totalPrice = BigDecimal.ZERO;

            for (Cart cart : cartList) {
                Integer goodsId = cart.getGoodsId();
                Goods goods = goodsMapper.selectById(goodsId);

                // 并发安全校验：在锁的保护下，库存校验是绝对准确的
                if (goods.getStore() < cart.getNum()) {
                    throw new CustomException("【" + goods.getName() + "】商品库存不足，下单失败！");
                }

                goods.setStore(goods.getStore() - cart.getNum());  // 扣减库存
                goods.setSaleCount(goods.getSaleCount() + cart.getNum());  // 增加销量
                goodsMapper.updateById(goods);  // 更新商品的库存

                // 新增订单详情
                OrderDetail orderDetail = new OrderDetail();
                orderDetail.setNum(cart.getNum());
                orderDetail.setGoodsId(goodsId);
                orderDetail.setGoodsImg(goods.getImg());
                orderDetail.setGoodsName(goods.getName());
                orderDetail.setGoodsPrice(goods.getPrice());
                orderDetail.setOrderId(orderId);
                orderDetailMapper.insert(orderDetail);

                // 删除下单的商品所对应的购物车记录
                if (cart.getId() != null) {
                    cartMapper.deleteById(cart.getId());
                }

                totalPrice = totalPrice.add(goods.getPrice().multiply(BigDecimal.valueOf(cart.getNum())));
            }

            // 并发安全校验：账户余额校验与实时扣减
            if (user.getAccount().compareTo(totalPrice) < 0) {
                throw new CustomException("对不起，您的账户余额不足，请充值！");
            }

            user.setAccount(user.getAccount().subtract(totalPrice));
            userMapper.updateById(user);  // 更新余额
            orders.setTotal(totalPrice);
            ordersMapper.updateById(orders);  // 更新订单总额
            // 【核心业务逻辑结束】

        } finally {
            // 4. 无论业务成功还是失败，最后必须在 finally 块中释放锁，让后续请求可以进来
            stringRedisTemplate.delete(lockKey);
        }
    }

    /**
     * 删除
     */
    @Transactional
    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
        orderDetailMapper.deleteByOrderId(id);
    }

    /**
     * 修改
     */
    @Transactional
    public void updateById(Orders orders) {
        if ("已取消".equals(orders.getStatus())) {
            Integer userId = orders.getUserId();
            User user = userMapper.selectById(userId);
            user.setAccount(user.getAccount().add(orders.getTotal()));
            userMapper.updateById(user);
            // 商品库存 加回去   商品的销量 减去
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(orders.getId());
            List<OrderDetail> orderDetailList = orderDetailMapper.selectAll(orderDetail);
            for (OrderDetail detail : orderDetailList) {
                Integer goodsId = detail.getGoodsId();
                Goods goods = goodsMapper.selectById(goodsId);
                if (goods != null) {
                    goods.setStore(goods.getStore() + detail.getNum());
                    goods.setSaleCount(goods.getSaleCount() - detail.getNum());
                    goodsMapper.updateById(goods);
                }
            }
        }
        ordersMapper.updateById(orders);
    }

    /**
     * 根据ID查询
     */
    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }

    /**
     * 分页查询
     */
    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orders);
        for (Orders o : list) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(o.getId());
            List<OrderDetail> orderDetailList = orderDetailMapper.selectAll(orderDetail);
            o.setOrderDetailList(orderDetailList);
        }
        return PageInfo.of(list);
    }
}