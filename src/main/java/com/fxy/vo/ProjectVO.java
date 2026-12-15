package com.fxy.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProjectVO {
    //获取自增的id
    private Integer projectId;
    //项目名称
    private String name;
    //所属科室
    private Integer deptId;
    //项目价格
    private Integer price;
    //状态
    private String status;
    private Integer[] changeItem;
    //当前页
    private Integer currentPage;
    //每页大小
    private Integer pageSize;
    private Integer start;

    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    private List<Long> selectedItemIds;
    private List<ItemVO> selectedItems;
    private List<ItemVO> items;
    private String projectName;
    private List<String> itemNames;
    private String deptName;
    private Integer[] addItemIds;     // 本次新增的细项id
    private Integer[] removeItemIds;  // 本次移除的细项id

}
