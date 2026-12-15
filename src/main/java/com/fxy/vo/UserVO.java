package com.fxy.vo;


import lombok.Data;

//接收前端发送的数据(User相关)
@Data
public class UserVO {
    private String account;
    private String name;
    private String status;

    //当前页
    private Integer currentPage;
    //每页大小
    private Integer pageSize;

    private Integer id;
    private String password;

    private String ageRange;
    private Integer count;
}
