package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.AdminMapper;
import com.fxy.pojo.Admin;
import com.fxy.service.AdminService;
import com.fxy.util.Md5;
import com.fxy.vo.AdminVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    private AdminService adminService;

    @RequestMapping("/login")
    public ResponseDTO login(String account, String pwd){
        //将pwd进行md5加密完再传递给service去查询
        String password= Md5.getString(pwd);
        return adminService.login(account,password);
    }

    @RequestMapping("/queryAllAdmin")
    public ResponseDTO queryAllAdmin(){
        System.out.println("running........");
        return adminService.queryAllAdmin();
    }

    @RequestMapping("/queryAdminByInfo")
    //http://localhost:8080/admin/queryAdminByInfo?account=admin&name=赵&deptId=1&roleId=3&status=1&currentPage=1&pageSize=5
    public ResponseDTO queryAdminByInfo(AdminVO adminVO){
        System.out.println("adminVO="+adminVO);
        return adminService.queryAdminByInfo(adminVO);
    }

    @RequestMapping("/addAdmin")
    //http://localhost:8080/admin/addAdmin?account=fxy&pwd=123456&role_id=3&name=范翔莺&dept_id=1
    public ResponseDTO addAdmin(AdminVO adminVO) {
        return adminService.addAdmin(adminVO);
    }

    @RequestMapping("/updatePwd")
    //http://localhost:8080/admin/updatePwd?id=2&pwd=123456
    public ResponseDTO updatePwd(AdminVO adminVO) {
        return adminService.updatePwd(adminVO);
    }

    @RequestMapping("/updateStatus")
    //http://localhost:8080/admin/updateStatus?id=1
    public ResponseDTO updateStatus(Integer id){
        return adminService.updateStatus(id);
    }

    @RequestMapping("/deleteAdmin")
    //http://localhost:8080/admin/deleteAdmin?id=2
    public ResponseDTO deleteAdmin(Integer id){
        System.out.println("id="+id);
        return adminService.deleteAdmin(id);
    }

    @RequestMapping("/updateAdmin")
    public ResponseDTO updateAdmin(@RequestBody Admin admin){
        return adminService.updateAdmin(admin);
    }

}