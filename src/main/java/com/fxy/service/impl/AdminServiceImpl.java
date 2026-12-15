package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.AdminMapper;
import com.fxy.pojo.Admin;
import com.fxy.pojo.User;
import com.fxy.service.AdminService;
import com.fxy.util.Md5;
import com.fxy.vo.AdminVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {
    @Autowired
    private AdminMapper adminMapper;
    public ResponseDTO login(String account, String pwd) {
        Admin admin = adminMapper.login(account, pwd);
        if(admin != null) {
            return ResponseDTO.success(admin);
        }
        return ResponseDTO.error("账号或密码错误");
    }

    public ResponseDTO queryAllAdmin(){
        List<Admin> list = adminMapper.queryAllAdmin();
        if(!list.isEmpty()){
            return ResponseDTO.success(list);
        }
        return ResponseDTO.error();
    }

public ResponseDTO queryAdminByInfo(AdminVO adminVO){
    if(adminVO.getCurrentPage()==null) adminVO.setCurrentPage(1);
    if(adminVO.getPageSize()==null) adminVO.setPageSize(10);

    int page = adminVO.getCurrentPage(); // 记录一下原始页码供前端显示
    int start = (adminVO.getCurrentPage()-1) * adminVO.getPageSize();
    adminVO.setCurrentPage(start); // 数据库偏移量

    List<Admin> list = adminMapper.queryAdminByInfo(adminVO);
    int total = adminMapper.count(adminVO); // 调用你 Mapper 里的 count 方法

    Map<String, Object> map = new HashMap<>();
    map.put("list", list);
    map.put("total", total);

    return ResponseDTO.success(map);
}

    @Override
    public ResponseDTO addAdmin(AdminVO adminVO) {
        String pwdMd5= Md5.getString(adminVO.getPwd());
        adminVO.setPwd(pwdMd5);
        Integer res=adminMapper.addAdmin(adminVO);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO updatePwd(AdminVO adminVO) {
        String pwdMd5= Md5.getString(adminVO.getPwd());
        adminVO.setPwd(pwdMd5);
        Integer res=adminMapper.updatePwd(adminVO);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO updateStatus(Integer id){
        Integer res=adminMapper.updateStatus(id);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO deleteAdmin(Integer id){
        Integer res=adminMapper.deleteAdmin(id);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO updateAdmin(Admin admin){
        if(admin.getId() <= 0){
            return ResponseDTO.error("用户ID不能为空");
        }
        if(admin.getPwd() != null && !"".equals(admin.getPwd())){
            admin.setPwd(Md5.getString(admin.getPwd()));
        }else{
            admin.setPwd(null); // 关键
        }
        int rows = adminMapper.updateAdmin(admin);
        if(rows > 0){
            return ResponseDTO.success("修改成功");
        }
        return ResponseDTO.error("修改失败");
    }
}
