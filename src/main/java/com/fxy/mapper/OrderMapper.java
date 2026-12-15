package com.fxy.mapper;

import com.fxy.pojo.Order;
import com.fxy.vo.ItemVO;
import com.fxy.vo.OrderVO;
import com.fxy.vo.ProjectVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    // 新增订单
    int insertOrder(Order order);
    // 查询用户订单
    List<Order> selectByUserId(Long userId);
    // 分页查询

    List<OrderVO> list(OrderVO orderVO);
    Integer count(OrderVO orderVO);

    List<OrderVO> selectOrderWithProjectsByUserId(Long userId);
    List<ProjectVO> selectProjectsByOrderId(Long orderId);
    Integer insertOrderDetail(@Param("orderId") Long orderId,
                              @Param("projectId") Long projectId,
                              @Param("price") Double price);

    int updatePayStatus(@Param("orderNo") String orderNo, @Param("status") String status);

    List<ProjectVO> selectProjectsWithItemsByOrderId(Long orderId);

    int insertCheck(@Param("orderId") Long orderId,
                    @Param("number") String number,
                    @Param("status") Integer status);
    List<ProjectVO> selectItemsWithResumeByOrderId(@Param("orderId") Long orderId);
    //统计成交额的表
    List<Map<String, Object>> sumAmountByMonth();

}

