package com.example.mapper;

import com.example.entity.OrderserDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作orderserDetail相关数据接口
*/
public interface OrderserDetailMapper {

    /**
      * 新增
    */
    int insert(OrderserDetail orderserDetail);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(OrderserDetail orderserDetail);

    /**
      * 根据ID查询
    */
    OrderserDetail selectById(Integer id);

    /**
      * 查询所有
    */
    List<OrderserDetail> selectAll(OrderserDetail orderserDetail);


    int deleteByOrderId(@Param("orderId") Integer orderId);

}