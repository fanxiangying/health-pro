package com.fxy.vo;

import lombok.Data;

@Data
public class DeptVO {
    private Integer id;
    private String name;
    private Integer currentPage;
    private Integer pageSize;
    private Integer start;
}
