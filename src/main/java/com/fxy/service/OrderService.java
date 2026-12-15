package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.OrderVO;

import java.util.List;
import java.util.Map;

public interface OrderService {
    ResponseDTO list(OrderVO orderVO);
    ResponseDTO create(OrderVO orderVO);
    ResponseDTO getByUserId(Integer userId);
    void paySuccess(String orderNo);
    ResponseDTO report(Long orderId);
    List<Map<String, Object>> sumAmountByMonth();

}
