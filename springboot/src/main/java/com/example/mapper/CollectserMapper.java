package com.example.mapper;

import com.example.entity.Collectser;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作collectser相关数据接口
*/
public interface CollectserMapper {

    /**
      * 新增
    */
    int insert(Collectser collectser);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Collectser collectser);

    /**
      * 根据ID查询
    */
    Collectser selectById(Integer id);

    /**
      * 查询所有
    */
    List<Collectser> selectAll(Collectser collectser);

}