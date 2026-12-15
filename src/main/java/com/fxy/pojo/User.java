package com.fxy.pojo;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class User {

  private Long id;
  private String account;
  private String pwd;
  private String name;
  private String phone;
  private String idcard;
  private String sex;
  private String birthday;
  private String status;
  private java.sql.Timestamp addTime;
  private Timestamp updateTime;




}
