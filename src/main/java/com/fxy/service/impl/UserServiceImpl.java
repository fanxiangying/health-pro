package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.UserMapper;
import com.fxy.pojo.User;
import com.fxy.service.UserService;
import com.fxy.util.Md5;
import com.fxy.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

//用户的业务层
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Override
    public ResponseDTO userLogin(String account, String pwd) {
        String encryptedPwd = Md5.getString(pwd);
        System.out.println(">>> 加密后的密码: " + encryptedPwd);
        User user = userMapper.login(account, encryptedPwd);
        System.out.println(">>> 数据库查询结果: " + (user == null ? "未找到用户" : "找到用户: " + user.getName()));

        if (user != null) {
            if ("0".equals(user.getStatus())) {
                return ResponseDTO.error("该账号已被禁用，请联系管理员");
            }
            // 登录成功，建议将敏感信息（如密码）设为 null 后返回
            user.setPwd(null);
            return ResponseDTO.success(user);
        }

        return ResponseDTO.error("账号或密码错误");
    }

    public ResponseDTO queryAllUser(){
        List<User> list = userMapper.queryAllUser();
        if(!list.isEmpty()){
            return ResponseDTO.success(list);
        }
        return ResponseDTO.error();
    }

    public ResponseDTO queryUserByInfo(UserVO userVO){
        //判断当前页为空，设置默认为第一页
        if(userVO.getCurrentPage()==null){
            userVO.setCurrentPage(1);
        }
        //判断每页大小为空，设置默认每页十条数据
        if(userVO.getPageSize()==null){
            userVO.setPageSize(10);
        }
        //计算起始位置
        int startPage = (userVO.getCurrentPage()-1)*userVO.getPageSize();
        userVO.setCurrentPage(startPage);
        //int start = (userVO.getCurrentPage() - 1) * userVO.getPageSize();

        List<User> list = userMapper.queryUserByInfo(userVO);
        Integer total=userMapper.queryUserCount(userVO);
        //通过hashmap组装数据
        HashMap<String,Object> hashMap=new HashMap<String,Object>();
        hashMap.put("list",list);
        hashMap.put("total",total);
        if(!list.isEmpty()){
            return ResponseDTO.success(hashMap);
        }
        return ResponseDTO.error();
    }

    public ResponseDTO resetPassword(UserVO userVO){
        if(userVO.getId()==null){
            return ResponseDTO.error();
        }
        String defaultPwd="123456";
        String md5Pwd= Md5.getString(defaultPwd);
        userVO.setPassword(md5Pwd);
        int rows=userMapper.resetPassword(userVO);
        if(rows>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO updateStatus(Integer id){
        Integer res=userMapper.updateStatus(id);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO addUser(User user){
        if (user == null) {
            return ResponseDTO.error("用户信息不能为空");
        }
        if (user.getAccount() == null || user.getAccount().trim().isEmpty()) {
            return ResponseDTO.error("账号不能为空");
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            return ResponseDTO.error("姓名不能为空");
        }
        if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            return ResponseDTO.error("手机号不能为空");
        }
        if (user.getIdcard() == null || user.getIdcard().trim().isEmpty()) {
            return ResponseDTO.error("身份证不能为空");
        }
        if (user.getSex() == null) {
            return ResponseDTO.error("性别不能为空");
        }
        if (user.getBirthday() == null) {
            return ResponseDTO.error("出生日期不能为空");
        }
        //查重
        Integer count = userMapper.queryUserByAccount(user.getAccount());
        if(count > 0){
            return ResponseDTO.error("账号已存在，添加失败");
        }
        // 默认密码
        user.setPwd(Md5.getString("123456"));
        Integer res=userMapper.addUser(user);
        if(res>0){
            return ResponseDTO.success("添加成功");
        }
        return ResponseDTO.error("添加失败");
    }

    public ResponseDTO deleteUser(Integer id){
        Integer res=userMapper.deleteUser(id);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO updateUser(User user){
        if(user.getId() == null){
            return ResponseDTO.error("用户ID不能为空");
        }
        if(user.getPwd() != null && !"".equals(user.getPwd())){
            user.setPwd(Md5.getString(user.getPwd()));
        }else{
            user.setPwd(null); // 关键
        }
        int rows = userMapper.updateUser(user);
        if(rows > 0){
            return ResponseDTO.success("修改成功");
        }
        return ResponseDTO.error("修改失败");
    }

    public ResponseDTO countAge() {
        List<UserVO> list = userMapper.countAge();
        return ResponseDTO.success(list);
    }

}
