package com.fxy.pojo;

import lombok.Data;

@Data
public class Item {

  private Integer id;
  private String name;
  private long status;
  private String maxVal;
  private String minVal;
  private String unit;
  private String deptName;
  private Integer deptId;
}
