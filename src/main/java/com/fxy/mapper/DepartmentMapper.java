package com.fxy.mapper;

import com.fxy.pojo.Department;
import com.fxy.vo.DeptVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
public interface DepartmentMapper {
    //分页展示
    List<Department> list(DeptVO deptVO);
    int count(DeptVO deptVO);

    List<Department> queryAllDept();

    //按名字搜索
    int selectCount(@Param("name") String name);

    //查重
    int selectByName(@Param("name") String name);
    //插入
    int insert(@Param("name") String name);

    //修改
    Department selectById(@Param("id") int id);
    int countByNameExcludeId(@Param("name") String name,
                             @Param("id") int id);
    int update(@Param("id") int id,
               @Param("name") String name);

    //删除
    Integer deleteDept(@Param("id") Integer id);
}
