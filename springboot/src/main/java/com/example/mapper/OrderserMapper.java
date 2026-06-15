package com.example.mapper;

import com.example.entity.Orderser;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作orderser相关数据接口
*/
public interface OrderserMapper {

    /**
      * 新增
    */
    int insert(Orderser orderser);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Orderser orderser);

    /**
      * 根据ID查询
    */
    Orderser selectById(Integer id);

    /**
      * 查询所有
    */
    List<Orderser> selectAll(Orderser orderser);

}