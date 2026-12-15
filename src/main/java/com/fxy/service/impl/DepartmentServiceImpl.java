package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.DepartmentMapper;
import com.fxy.mapper.ProjectMapper;
import com.fxy.pojo.Department;
import com.fxy.pojo.User;
import com.fxy.service.DepartmentService;
import com.fxy.vo.DeptVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
public class DepartmentServiceImpl implements DepartmentService {
    @Autowired
    private DepartmentMapper departmentMapper;
    @Autowired
    private ProjectMapper projectMapper;
    @Override
    //列表展示http://localhost:8080/department/list?currentPage=1&pageSize=2
    public ResponseDTO list(DeptVO deptVO) {
        if (deptVO == null) {
            deptVO = new DeptVO();
        }
        if (deptVO.getCurrentPage() == null || deptVO.getCurrentPage() <= 0) {
            deptVO.setCurrentPage(1);
        }
        if (deptVO.getPageSize() == null || deptVO.getPageSize() <= 0) {
            deptVO.setPageSize(10);
        }
        int start = (deptVO.getCurrentPage() - 1) * deptVO.getPageSize();
        deptVO.setStart(start);
        List<Department> list = departmentMapper.list(deptVO);
        int total = departmentMapper.count(deptVO);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", total);
        return ResponseDTO.success(map);
    }


    //添加科室
    public ResponseDTO add(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ResponseDTO.error("科室名称不能为空");
        }
        name = name.trim();
        int count = departmentMapper.selectByName(name);
        if (count > 0) {
            return ResponseDTO.error("该科室已存在");
        }
        int rows = departmentMapper.insert(name);
        if (rows > 0) {
            return ResponseDTO.success("添加成功");
        }
        return ResponseDTO.error("添加失败");
    }

    //修改科室
    public ResponseDTO update(int id, String name) {
        if (id <= 0) {
            return ResponseDTO.error("参数错误");
        }
        if (name == null || name.trim().isEmpty()) {
            return ResponseDTO.error("科室名称不能为空");
        }
        name = name.trim();
        Department dept = departmentMapper.selectById(id);
        if (dept == null) {
            return ResponseDTO.error("科室不存在");
        }
        int count = departmentMapper.countByNameExcludeId(name, id);
        if (count > 0) {
            return ResponseDTO.error("该科室名称已存在");
        }
        int rows = departmentMapper.update(id, name);
        if (rows > 0) {
            return ResponseDTO.success("修改成功");
        }
        return ResponseDTO.error("修改失败");
    }

    //删除
    public ResponseDTO deleteDept(Integer id){
        // 1. 检查是否有医生关联
//        int doctorCount = doctorMapper.countByDeptId(id); // 你需要创建对应的 Mapper
//        if (doctorCount > 0) {
//            return ResponseDTO.error("该科室下已有医生，无法删除");
//        }

        // 2. 检查是否有项目关联
        int projectCount = projectMapper.countByDeptId(id); // 你需要创建对应的 Mapper
        if (projectCount > 0) {
            return ResponseDTO.error("该科室下已关联体检项目，无法删除");
        }

        // 3. 执行软删除
        Integer res = departmentMapper.deleteDept(id);
        return res > 0 ? ResponseDTO.success() : ResponseDTO.error();
    }

    public ResponseDTO queryAllDept(){
        List<Department> list = departmentMapper.queryAllDept();
        if(!list.isEmpty()){
            return ResponseDTO.success(list);
        }
        return ResponseDTO.error();
    }
}
