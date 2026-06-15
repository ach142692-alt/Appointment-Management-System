package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Cart;
import com.example.entity.Goods;
import com.example.entity.Services;
import com.example.exception.CustomException;
import com.example.mapper.CartMapper;
import com.example.mapper.GoodsMapper;
import com.example.mapper.ServicesMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 业务处理
 **/
@Service
public class CartService {

    @Resource
    private CartMapper cartMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private ServicesMapper servicesMapper;

    /**
     * 新增购物车
     */
    public void add(Cart cart) {
        // 处理商品
        if (cart.getGoodsId() != null) {
            Cart dbCart = cartMapper.selectByGoodsIdAndUserId(cart.getGoodsId(), cart.getUserId());
            if (dbCart != null) {
                dbCart.setNum(dbCart.getNum() + cart.getNum());
                cartMapper.updateById(dbCart);
            } else {
                cartMapper.insert(cart);
            }
            return;
        }

        // 处理服务
        if (cart.getServicesId() != null) {
            Cart dbCart = cartMapper.selectByServicesIdAndUserId(cart.getServicesId(), cart.getUserId());
            if (dbCart != null) {
                //  服务已存在 数量累加
                dbCart.setNum(dbCart.getNum() + cart.getNum());
                cartMapper.updateById(dbCart);
            } else {
                // 不存在  新增
                cartMapper.insert(cart);
            }
        }
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        cartMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Cart cart) {
        cartMapper.updateById(cart);
    }

    /**
     * 根据ID查询
     */
    public Cart selectById(Integer id) {
        return cartMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Cart> selectAll(Cart cart) {
        return cartMapper.selectAll(cart);
    }

    /**
     * 分页查询
     */
    public PageInfo<Cart> selectPage(Cart cart, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Cart> list = cartMapper.selectAll(cart);
        return PageInfo.of(list);
    }

    //
    public Map<String, Object> selectByUser(Integer userId) {
        List<Cart> carts = cartMapper.selectByUserId(userId);

        List<Map<String, Object>> goodsList = new ArrayList<>();
        List<Map<String, Object>> servicesList = new ArrayList<>();

        for (Cart cart : carts) {
            // 商品
            if (cart.getGoodsId() != null) {
                Goods goods = goodsMapper.selectById(cart.getGoodsId());
                if (goods != null) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", cart.getId());
                    map.put("goodsId", goods.getId());
                    map.put("goodsName", goods.getName());
                    map.put("goodsImg", goods.getImg());
                    map.put("goodsPrice", goods.getPrice());
                    map.put("num", cart.getNum());
                    goodsList.add(map);
                }
            }

            // 服务
            if (cart.getServicesId() != null) {
                Services services = servicesMapper.selectById(cart.getServicesId());
                if (services != null) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", cart.getId());
                    map.put("servicesId", services.getId());
                    map.put("servicesName", services.getName());
                    map.put("servicesImg", services.getImg());
                    map.put("servicesPrice", services.getPrice());
                    servicesList.add(map);
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("goodsList", goodsList);
        result.put("servicesList", servicesList);
        return result;
    }
}