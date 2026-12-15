package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.DeptVO;
import org.springframework.web.bind.annotation.RequestParam;

public interface DepartmentService {
    ResponseDTO queryAllDept();
    ResponseDTO list(DeptVO deptVO);
    //添加
    ResponseDTO add(String name);
    //修改
    ResponseDTO update(int id,String name);

    ResponseDTO deleteDept(Integer id);
}
