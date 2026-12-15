package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.DoctorVO;

public interface DoctorCheckService {
    ResponseDTO search(Integer deptId, String number, String phone, String idcard);
    ResponseDTO saveItemResult(DoctorVO doctorVO);

}
