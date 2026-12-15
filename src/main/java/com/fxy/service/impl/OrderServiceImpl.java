package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.OrderMapper;
import com.fxy.pojo.Order;
import com.fxy.service.OrderService;
import com.fxy.vo.OrderVO;
import com.fxy.vo.ProjectVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public ResponseDTO list(OrderVO orderVO) {
        if (orderVO.getCurrentPage() == null) orderVO.setCurrentPage(1);
        if (orderVO.getPageSize() == null) orderVO.setPageSize(10);
        orderVO.setStart((orderVO.getCurrentPage() - 1) * orderVO.getPageSize());

        List<OrderVO> list = orderMapper.list(orderVO);
        Integer total = orderMapper.count(orderVO);

        HashMap<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", total);

        return ResponseDTO.success(map);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO create(OrderVO orderVO) {
        if (orderVO == null) {
            return ResponseDTO.error("请求参数不能为空");
        }
        if (orderVO.getUserId() == null) {
            return ResponseDTO.error("缺少用户信息");
        }
        if (orderVO.getProjects() == null || orderVO.getProjects().isEmpty()) {
            return ResponseDTO.error("订单项目不能为空");
        }
        // 1) 写主表 h_order
        Order order = new Order();
        order.setOrderNo(System.currentTimeMillis());
        order.setUserId(orderVO.getUserId());
        order.setTotalPrice(orderVO.getTotalPrice() != null ? orderVO.getTotalPrice() : 0.0);
        order.setPayStatus(orderVO.getPayStatus() != null ? orderVO.getPayStatus() : "0");
        order.setPayMethod(orderVO.getPayMethod() != null ? orderVO.getPayMethod() : "1");
        int insertResult = orderMapper.insertOrder(order);
        if (insertResult <= 0 || order.getId() == null) {
            return ResponseDTO.error("订单创建失败，请检查数据库配置");
        }

        Long orderId = order.getId();
        // 生成导检单号（示例：DJ202601140001）你可以按自己的规则生成
        String checkNumber = "DJ" + new java.text.SimpleDateFormat("yyyyMMdd").format(new java.util.Date())
                + String.format("%04d", (int)(Math.random() * 10000));

        orderMapper.insertCheck(orderId, checkNumber, 0);

        System.out.println("[create] 订单主表插入成功 orderId=" + orderId);
        for (ProjectVO p : orderVO.getProjects()) {

            if (p == null || p.getProjectId() == null) {
                return ResponseDTO.error("projectId 不能为空");
            }

            Double price = p.getPrice() != null ? p.getPrice() : 0.0;

            System.out.println("[create] 准备插入明细: orderId=" + orderId
                    + ", projectId=" + p.getProjectId()
                    + ", price=" + price);

            int detailResult = orderMapper.insertOrderDetail(orderId, p.getProjectId().longValue(), price);

            System.out.println("[create] 明细插入结果 detailResult=" + detailResult);

            if (detailResult <= 0) {
                throw new RuntimeException("订单明细插入失败: projectId=" + p.getProjectId());
            }
        }
        return ResponseDTO.success("开单成功");
    }

    @Override
    public ResponseDTO getByUserId(Integer userId) {
        List<OrderVO> orders = orderMapper.selectOrderWithProjectsByUserId(userId.longValue());
        for (OrderVO order : orders) {
            List<ProjectVO> projects = orderMapper.selectProjectsByOrderId(order.getId());
            order.setProjects(projects != null ? projects : new ArrayList<>());
        }
        return ResponseDTO.success(orders);
    }

    @Override
    public ResponseDTO report(Long orderId) {
        if (orderId == null) {
            return ResponseDTO.error("orderId 不能为空");
        }
        List<ProjectVO> report = orderMapper.selectItemsWithResumeByOrderId(orderId);
        return ResponseDTO.success(report);
    }

    @Override
    public List<Map<String, Object>> sumAmountByMonth() {
        return orderMapper.sumAmountByMonth();
    }


    public void paySuccess(String orderNo) {
        // 1. 更新支付状态为已付款
        orderMapper.updatePayStatus(orderNo, "1");
        // 2. (可选) 如果有其他逻辑，比如减少库存、发送通知，也写在这里
        System.out.println("订单 " + orderNo + " 支付成功，状态已更新。");
    }
}
