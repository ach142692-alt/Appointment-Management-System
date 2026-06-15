package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Commentser;
import com.example.exception.CustomException;
import com.example.mapper.CommentserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务处理
 **/
@Service
public class CommentserService {

    @Resource
    private CommentserMapper commentserMapper;

    /**
     * 新增
     */
    public void add(Commentser commentser) {
        commentser.setTime(DateUtil.now());
        commentserMapper.insert(commentser);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        commentserMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Commentser commentser) {
        commentserMapper.updateById(commentser);
    }

    /**
     * 根据ID查询
     */
    public Commentser selectById(Integer id) {
        return commentserMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Commentser> selectAll(Commentser commentser) {
        return commentserMapper.selectAll(commentser);
    }

    /**
     * 分页查询
     */
    public PageInfo<Commentser> selectPage(Commentser commentser, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Commentser> list = commentserMapper.selectAll(commentser);
        return PageInfo.of(list);
    }

}