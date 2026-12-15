package com.fxy.vo;

import lombok.Data;

@Data
public class AdminVO {
    private String pwd;
    private String account;      // 精准
    private String name;         // 模糊
    private Integer deptId;
    private Integer roleId;
    private String status;
    private Integer id;

    private Integer currentPage;
    private Integer pageSize;
    private String roleName;
}
