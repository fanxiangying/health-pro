package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.DepartmentService;
import com.fxy.vo.DeptVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/department")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;

    //科室列表展示
    @RequestMapping("/list")
    public ResponseDTO list(DeptVO deptVO) {
        return departmentService.list(deptVO);
    }

    @RequestMapping("/queryAllDept")
    public ResponseDTO queryAllDept() {
        return departmentService.queryAllDept();
    }

    //添加科室
    @RequestMapping("/add")
    public ResponseDTO add(@RequestParam String name) {
        return departmentService.add(name);
    }

    //修改科室
    @RequestMapping("/update")
    public ResponseDTO update(@RequestParam int id,@RequestParam String name) {
        return departmentService.update(id,name);
    }

    //删除科室
    @RequestMapping("/deleteDept")
    public ResponseDTO deleteDept(Integer id){
        System.out.println("id="+id);
        return departmentService.deleteDept(id);
    }
}
