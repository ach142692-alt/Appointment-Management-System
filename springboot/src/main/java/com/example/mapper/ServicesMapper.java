package com.example.mapper;

import com.example.entity.Services;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作services相关数据接口
*/
public interface ServicesMapper {

    /**
      * 新增
    */
    int insert(Services services);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Services services);

    /**
      * 根据ID查询
    */
    Services selectById(Integer id);

    /**
      * 查询所有
    */
    List<Services> selectAll(Services services);

}