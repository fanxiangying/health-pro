package com.fxy.pojo;

import lombok.Data;

@Data
public class Admin {

  private long id;
  private String account;
  private String pwd;
  private long roleId;
  private String name;
  private long deptId;
  private java.sql.Timestamp addTime;
  private java.sql.Timestamp updateTime;
  private String status;
  private String roleName;
  private String deptName;
}
