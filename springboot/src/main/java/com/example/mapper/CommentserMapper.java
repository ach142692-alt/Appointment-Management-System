package com.example.mapper;

import com.example.entity.Commentser;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作commentser相关数据接口
*/
public interface CommentserMapper {

    /**
      * 新增
    */
    int insert(Commentser commentser);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Commentser commentser);

    /**
      * 根据ID查询
    */
    Commentser selectById(Integer id);

    /**
      * 查询所有
    */
    List<Commentser> selectAll(Commentser commentser);

}