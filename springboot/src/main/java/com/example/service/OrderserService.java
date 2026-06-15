package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 业务处理：服务订单
 **/
@Service
public class OrderserService {

    @Resource
    private OrderserMapper orderserMapper;

    @Resource
    ServicesMapper servicesMapper;  // 改为服务Mapper

    @Resource
    UserMapper userMapper;

    @Resource
    OrderserDetailMapper orderserDetailMapper;  // 改为服务订单详情Mapper

    @Resource
    CartMapper cartMapper;

    /**
     * 服务下单接口
     */
    @Transactional
    public void add(Orderser orderser) {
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

        // 余额判断
        if (user.getAccount().compareTo(totalPrice) < 0) {
            throw new CustomException("账户余额不足，请充值！");
        }
        user.setAccount(user.getAccount().subtract(totalPrice));
        userMapper.updateById(user);

        orderser.setTotal(totalPrice);
        orderserMapper.updateById(orderser);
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