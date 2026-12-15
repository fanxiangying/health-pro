package com.fxy.vo;

import lombok.Data;

@Data
public class ItemVO {
    private Integer id;
    //细项名称
    private String name;
    //状态
    private String status;
    //最大值
    private String maxVal;
    private String minVal;
    //单位
    private String unit;
    //当前页
    private Integer currentPage;
    //每页大小
    private Integer pageSize;
    private Integer start;

    private Integer deptId;
    private String deptName;

    private Long itemId;
    private String resume;
}
