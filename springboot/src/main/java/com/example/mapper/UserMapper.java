package com.example.mapper;

import com.example.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserMapper {

    List<User> selectAll(String name);

    User selectByUsername(String username);

    User selectById(@Param("id") Integer id);

    void deleteById(Integer id);

    void insert(User user);

    void updateById(User user);
}