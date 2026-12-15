package com.fxy.mapper;

import com.fxy.pojo.User;
import com.fxy.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    User login(@Param("account")String account, @Param("pwd")String pwd);

    List<User> queryAllUser();

    List<User> queryUserByInfo(@Param("userVO") UserVO userVO);
    Integer queryUserCount(@Param("userVO") UserVO userVO);

    Integer resetPassword(@Param("userVO") UserVO userVO);

    Integer updateStatus(Integer id);

    Integer addUser(@Param("user") User user);
    //账号查重
    Integer queryUserByAccount(String account);

    Integer deleteUser(@Param("id") Integer id);

    Integer updateUser(@Param("user") User user);

    List<UserVO> countAge();

}
