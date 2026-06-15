package com.example.mapper;

import com.example.entity.Categoryser;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作categoryser相关数据接口
*/
public interface CategoryserMapper {

    /**
      * 新增
    */
    int insert(Categoryser categoryser);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Categoryser categoryser);

    /**
      * 根据ID查询
    */
    Categoryser selectById(Integer id);

    /**
      * 查询所有
    */
    List<Categoryser> selectAll(Categoryser categoryser);

}