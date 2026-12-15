package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.OrderService;
import com.fxy.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;
    /**
     * 我的体检
     * http://localhost:8080/order/list?userId=1&currentPage=1&pageSize=10
     */
    @RequestMapping("/list")
    public ResponseDTO list(OrderVO orderVO) {
        return orderService.list(orderVO);
    }

    @RequestMapping("/create")
    public ResponseDTO create(@RequestBody OrderVO orderVO) {
        return orderService.create(orderVO);
    }
    @RequestMapping("/getByUserId")
    public ResponseDTO getByUserId(Integer userId) {
        return orderService.getByUserId(userId);
    }

    @GetMapping("/report")
    public ResponseDTO report(@RequestParam Long orderId) {
        return orderService.report(orderId);
    }

    @GetMapping("/amount/statistics")
    public ResponseDTO sumAmountByMonth() {
        List<Map<String, Object>> data = orderService.sumAmountByMonth();
        return ResponseDTO.success(data);
    }

}

