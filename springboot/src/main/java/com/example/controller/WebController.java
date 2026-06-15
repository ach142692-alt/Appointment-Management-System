package com.example.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.example.common.Result;
import com.example.entity.*;
import com.example.mapper.OrderDetailMapper;
import com.example.mapper.OrderserDetailMapper;
import com.example.service.*;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
public class WebController {

    @Resource
    private AdminService adminService;
    @Resource
    private UserService userService;
    @Resource
    private OrdersService ordersService;
    @Resource
    private OrderserService orderserService;
    @Resource
    private GoodsService goodsService;
    @Resource
    private ServicesService servicesService;
    @Resource
    private CategoryService categoryService;
    @Resource
    private CategoryserService categoryserService;

    //  你真实有的两个 Mapper
    @Resource
    private OrderDetailMapper orderDetailMapper;

    @Resource
    private OrderserDetailMapper orderserDetailMapper;

    @GetMapping("/")
    public Result hello() {
        return Result.success();
    }

    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        Account ac = null;
        if ("管理员".equals(account.getRole())) {
            ac = adminService.login(account);
        }
        if ("普通用户".equals(account.getRole())) {
            ac = userService.login(account);
        }
        if (ac == null) {
            return Result.error("登录失败");
        }
        return Result.success(ac);
    }

    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        if (!user.getPassword().equals(user.getNewPassword())) {
            return Result.error("两次密码不一致");
        }
        userService.add(user);
        return Result.success();
    }

    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account) {
        if ("管理员".equals(account.getRole())) {
            adminService.updatePassword(account);
        }
        if ("普通用户".equals(account.getRole())) {
            userService.updatePassword(account);
        }
        return Result.success();
    }

    // 数据统计

    @GetMapping("/count")
    public Result count() {
        List<Orders> ordersList = ordersService.selectAll(null).stream().filter(o -> !"已取消".equals(o.getStatus())).toList();
        BigDecimal goodsTotal = ordersList.stream().map(Orders::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        String today = DateUtil.today();
        BigDecimal goodsToday = ordersList.stream().filter(o -> o.getTime().contains(today)).map(Orders::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Orderser> orderserList = orderserService.selectAll(null).stream().filter(o -> !"已取消".equals(o.getStatus())).toList();
        BigDecimal serviceTotal = orderserList.stream().map(Orderser::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal serviceToday = orderserList.stream().filter(o -> o.getTime().contains(today)).map(Orderser::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> map = new HashMap<>();
        map.put("total", goodsTotal.add(serviceTotal));
        map.put("todayTotal", goodsToday.add(serviceToday));
        map.put("goodsTotal", goodsTotal);
        map.put("goodsToday", goodsToday);
        map.put("serviceTotal", serviceTotal);
        map.put("serviceToday", serviceToday);
        map.put("goods", goodsService.selectAll(null).size());
        map.put("services", servicesService.selectAll(null).size());
        map.put("user", userService.selectByAll(null).size());
        return Result.success(map);
    }

    @GetMapping("/selectTotalLine")
    public Result selectTotalLine() {
        Date now = new Date();
        List<String> dateList = DateUtil.rangeToList(DateUtil.offsetDay(now, -6), now, DateField.DAY_OF_YEAR).stream().map(d -> DateUtil.format(d, "MM-dd")).toList();
        int year = DateUtil.year(now);

        List<Orders> ordersList = ordersService.selectAll(null).stream().filter(o -> !"已取消".equals(o.getStatus())).toList();
        List<Orderser> orderserList = orderserService.selectAll(null).stream().filter(o -> !"已取消".equals(o.getStatus())).toList();

        List<BigDecimal> countList = new ArrayList<>();
        for (String day : dateList) {
            BigDecimal g = ordersList.stream().filter(o -> o.getTime().contains(year+"") && o.getTime().contains(day)).map(Orders::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal s = orderserList.stream().filter(o -> o.getTime().contains(year+"") && o.getTime().contains(day)).map(Orderser::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            countList.add(g.add(s));
        }

        Map<String, Object> map = new HashMap<>();
        map.put("date", dateList);
        map.put("count", countList);
        return Result.success(map);
    }

    @GetMapping("/selectTotalPie")
    public Result selectTotalPie() {
        List<Map<String, Object>> list = new ArrayList<>();
        BigDecimal goodsTotal = ordersService.selectAll(null).stream().filter(o -> !"已取消".equals(o.getStatus())).map(Orders::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal serviceTotal = orderserService.selectAll(null).stream().filter(o -> !"已取消".equals(o.getStatus())).map(Orderser::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> m1 = new HashMap<>(); m1.put("name", "商品"); m1.put("value", goodsTotal);
        Map<String, Object> m2 = new HashMap<>(); m2.put("name", "服务"); m2.put("value", serviceTotal);
        list.add(m1); list.add(m2);
        return Result.success(list);
    }

    @GetMapping("/selectLine")
    public Result selectLine() {
        Date date = new Date();
        List<String> dateList = DateUtil.rangeToList(DateUtil.offsetDay(date, -6), date, DateField.DAY_OF_YEAR).stream().map(d -> DateUtil.format(d, "MM-dd")).sorted().toList();
        List<Orders> list = ordersService.selectAll(null).stream().filter(o -> !"已取消".equals(o.getStatus())).toList();
        int year = DateUtil.year(date);
        List<BigDecimal> countList = new ArrayList<>();
        for (String day : dateList) {
            BigDecimal total = list.stream().filter(o -> o.getTime().contains(year+"") && o.getTime().contains(day)).map(Orders::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            countList.add(total);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("date", dateList);
        map.put("count", countList);
        return Result.success(map);
    }

    @GetMapping("/selectPie")
    public Result selectPie() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Category category : categoryService.selectAll(null)) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", category.getName());
            BigDecimal total = BigDecimal.ZERO;
            for (OrderDetail detail : orderDetailMapper.selectAll(null)) {
                Orders orders = ordersService.selectById(detail.getOrderId());
                if (!"已取消".equals(orders.getStatus())) {
                    Goods goods = goodsService.selectById(detail.getGoodsId());
                    if (goods.getCategoryId().equals(category.getId())) {
                        total = total.add(orders.getTotal());
                    }
                }
            }
            if (total.compareTo(BigDecimal.ZERO) > 0) {
                map.put("value", total);
                list.add(map);
            }
        }
        return Result.success(list);
    }

    @GetMapping("/selectServiceLine")
    public Result selectServiceLine() {
        Date date = new Date();
        List<String> dateList = DateUtil.rangeToList(DateUtil.offsetDay(date, -6), date, DateField.DAY_OF_YEAR).stream().map(d -> DateUtil.format(d, "MM-dd")).sorted().toList();
        List<Orderser> list = orderserService.selectAll(null).stream().filter(o -> !"已取消".equals(o.getStatus())).toList();
        int year = DateUtil.year(date);
        List<BigDecimal> countList = new ArrayList<>();
        for (String day : dateList) {
            BigDecimal total = list.stream().filter(o -> o.getTime().contains(year+"") && o.getTime().contains(day)).map(Orderser::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            countList.add(total);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("date", dateList);
        map.put("count", countList);
        return Result.success(map);
    }

    @GetMapping("/selectServicePie")
    public Result selectServicePie() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Categoryser category : categoryserService.selectAll(null)) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", category.getName());
            BigDecimal total = BigDecimal.ZERO;


            for (OrderserDetail detail : orderserDetailMapper.selectAll(null)) {
                Orderser orderser = orderserService.selectById(detail.getOrderId());
                if (!"已取消".equals(orderser.getStatus())) {
                    Services services = servicesService.selectById(detail.getServicesId());
                    if (services.getCategoryId().equals(category.getId())) {
                        total = total.add(orderser.getTotal());
                    }
                }
            }

            if (total.compareTo(BigDecimal.ZERO) > 0) {
                map.put("value", total);
                list.add(map);
            }
        }
        return Result.success(list);
    }
}