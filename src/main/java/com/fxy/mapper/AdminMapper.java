package com.fxy.mapper;

import com.fxy.pojo.Admin;
import com.fxy.pojo.User;
import com.fxy.vo.AdminVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminMapper {
    Admin login(@Param("account") String account,@Param("pwd") String pwd);

    List<Admin> queryAllAdmin();
    List<Admin> queryAdminByInfo(@Param("adminVO") AdminVO adminVO);

    int count(AdminVO adminVO);

    int addAdmin(AdminVO adminVO);

    int updatePwd(AdminVO adminVO);

    int updateStatus(Integer id);

    int deleteAdmin(Integer id);

    Integer updateAdmin(@Param("admin") Admin admin);
}
