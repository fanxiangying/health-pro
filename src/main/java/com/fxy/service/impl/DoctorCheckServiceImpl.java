package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.DoctorCheckMapper;
import com.fxy.vo.DoctorVO;
import com.fxy.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorCheckServiceImpl implements com.fxy.service.DoctorCheckService {

    @Autowired
    private DoctorCheckMapper doctorCheckMapper;

    @Override
    public ResponseDTO search(Integer deptId, String number, String phone, String idcard) {
        if (deptId == null) {
            return ResponseDTO.error("deptId 不能为空");
        }
        boolean hasNumber = StringUtils.hasText(number);
        boolean hasPhone = StringUtils.hasText(phone);
        boolean hasIdcard = StringUtils.hasText(idcard);
        if (!hasNumber && !hasPhone && !hasIdcard) {
            return ResponseDTO.error("number/phone/idcard 至少传一个");
        }
        // 1) 先定位订单（通过导检单号 or 用户信息）
        OrderVO order = doctorCheckMapper.selectOrderBaseByCondition(number, phone, idcard);
        if (order == null || order.getId() == null) {
            return ResponseDTO.error("未找到导检单/订单信息");
        }
        // 2) 查该订单中，属于该科室的项目，并把项目包含的细项一并查出
        order.setProjects(doctorCheckMapper.selectDeptProjectsWithItems(order.getId(), deptId));
        return ResponseDTO.success(order);
    }

    @Override
    public ResponseDTO saveItemResult(DoctorVO doctorVO) {
        if (doctorVO.getOrderId() == null || doctorVO.getProjectId() == null || doctorVO.getItemId() == null || doctorVO.getAdminId() == null) {
            return ResponseDTO.error("缺少必要参数");
        }
        int count = doctorCheckMapper.insertItemResume(doctorVO);
        return count > 0 ? ResponseDTO.success() : ResponseDTO.error("保存失败");
    }

}
