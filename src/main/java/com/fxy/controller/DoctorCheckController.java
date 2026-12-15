package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.DoctorCheckService;
import com.fxy.vo.DoctorVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/doctor/check")
public class DoctorCheckController {

    @Autowired
    private DoctorCheckService doctorCheckService;
    @GetMapping("/search")
    public ResponseDTO search(@RequestParam Integer deptId,
                              @RequestParam(required = false) String number,
                              @RequestParam(required = false) String phone,
                              @RequestParam(required = false) String idcard) {
        return doctorCheckService.search(deptId, number, phone, idcard);
    }

    @PostMapping("/item/save")
    public ResponseDTO saveItemResult(@RequestBody DoctorVO doctorVO) {
        return doctorCheckService.saveItemResult(doctorVO);
    }
}
