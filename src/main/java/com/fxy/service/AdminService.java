package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.pojo.Admin;
import com.fxy.vo.AdminVO;
import org.apache.ibatis.annotations.Param;

public interface AdminService {
    ResponseDTO login(String account, String pwd);

    ResponseDTO queryAllAdmin();
    ResponseDTO queryAdminByInfo(AdminVO adminVO);

    ResponseDTO addAdmin(AdminVO adminVO);

    ResponseDTO updatePwd(AdminVO adminVO);

    ResponseDTO updateStatus(Integer id);

    ResponseDTO deleteAdmin(Integer id);

    ResponseDTO updateAdmin(Admin admin);
}
