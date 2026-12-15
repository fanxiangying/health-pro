package com.fxy.mapper;

import com.fxy.vo.DoctorVO;
import com.fxy.vo.ItemVO;
import com.fxy.vo.OrderVO;
import com.fxy.vo.ProjectVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DoctorCheckMapper {

    // 订单 + 用户基本信息（通过导检单号 / phone / idcard 三选一）
    OrderVO selectOrderBaseByCondition(@Param("number") String number,
                                       @Param("phone") String phone,
                                       @Param("idcard") String idcard);
    // 订单下某科室的项目 + 项目包含的所有细项
    List<ProjectVO> selectDeptProjectsWithItems(@Param("orderId") Long orderId,
                                                @Param("deptId") Integer deptId);
    // 给 resultMap 的 collection 用：按项目ID查询该项目包含的所有细项
    List<ItemVO> selectItemsByProjectId(@Param("projectId") Long projectId);

    int insertItemResume(DoctorVO doctorVO);
}
