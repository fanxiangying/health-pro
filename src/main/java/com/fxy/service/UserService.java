package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.pojo.User;
import com.fxy.vo.UserVO;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    ResponseDTO userLogin(String account, String pwd);
    ResponseDTO queryAllUser();

    ResponseDTO queryUserByInfo(UserVO userVO);

    ResponseDTO resetPassword(UserVO userVO);

    ResponseDTO updateStatus(Integer id);

    ResponseDTO addUser(User user);

    ResponseDTO deleteUser(Integer id);

    ResponseDTO updateUser(User user);

    ResponseDTO countAge();
}
