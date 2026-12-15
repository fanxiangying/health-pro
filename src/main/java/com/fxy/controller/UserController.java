package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.pojo.User;
import com.fxy.service.UserService;
import com.fxy.util.ImageCodeUtils;
import com.fxy.util.Md5;
import com.fxy.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @RequestMapping("/getCode")
    public void getCode(HttpServletResponse response, HttpSession session){
        // 1. 创建工具类实例
        ImageCodeUtils imageCodeUtils = new ImageCodeUtils(120,40);
        // 2. 获取生成的验证码字符串并存入 Session
        String code = imageCodeUtils.getCode();
        session.setAttribute("checkCode", code);
        System.out.println("生成验证码为: " + code); // 调试用
        try{
            imageCodeUtils.write(response.getOutputStream());
        }catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    @RequestMapping("/login")
    public ResponseDTO login(String account, String pwd, String code, HttpSession session) {
        System.out.println(">>> 收到登录请求: account=" + account + ", pwd=" + pwd + ", code=" + code);
        System.out.println(">>> 当前 SessionID: " + session.getId());
        // 1. 验证码校验
        String checkCode = (String) session.getAttribute("checkCode");
        System.out.println(">>> Session中的验证码: " + checkCode);

        if (code == null || !code.equalsIgnoreCase(checkCode)) {
            return ResponseDTO.error("验证码有误，请重新输入");
        }
        // 2. 调用 Service 进行多字段登录校验
        return userService.userLogin(account, pwd);
    }

    @RequestMapping("/queryAllUser")
    public ResponseDTO queryAllUser(){
        System.out.println("running........");
        return userService.queryAllUser();
    }

    @RequestMapping("/queryUserByInfo")
    public ResponseDTO queryUserByInfo(UserVO userVO){
        System.out.println("userVO="+userVO);
        return userService.queryUserByInfo(userVO);
    }

    @RequestMapping("/resetPassword")
    public ResponseDTO resetPassword(UserVO userVO){
        return userService.resetPassword(userVO);
    }

    @RequestMapping("/updateStatus")
    public ResponseDTO updateStatus(Integer id){
        return userService.updateStatus(id);
    }

    @RequestMapping("/addUser")
    public ResponseDTO addUser(User user){
        System.out.println("收到注册请求: " + user);
        if (user.getPhone() == null || user.getIdcard() == null) {
            return ResponseDTO.error("手机号和身份证号不能为空");
        }
        if (user.getPwd() != null) {
            user.setPwd(Md5.getString(user.getPwd()));
        }
        // 4. 设置默认状态 (1-正常)
        user.setStatus("1");
        return userService.addUser(user);
//        System.out.println("user="+user);
//        return userService.addUser(user);
    }

    @RequestMapping("/deleteUser")
    public ResponseDTO deleteUser(Integer id){
        System.out.println("id="+id);
        return userService.deleteUser(id);
    }
    @RequestMapping("/updateUser")
    public ResponseDTO updateUser(User user){
        return userService.updateUser(user);
    }

    @RequestMapping("/countAge")
    public ResponseDTO countAge(){
        return userService.countAge();
    }

}