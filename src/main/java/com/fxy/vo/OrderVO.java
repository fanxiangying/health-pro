package com.fxy.vo;

import com.fxy.pojo.User;
import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

@Data
public class OrderVO {
    private Long id;
    private Long orderNo;
    private Long userId;
    private Double totalPrice;
    private String payStatus;
    private String payMethod;
    private Timestamp addTime;
    // ====== 业务字段（不入库） ======
    private Boolean canViewReport;
    // 分页
    private Integer currentPage;
    private Integer pageSize;
    private Integer start;
    private User user;
    private List<ProjectVO> projects;
}
