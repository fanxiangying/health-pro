package com.fxy.pojo;

import lombok.Data;
import java.util.Date;

@Data
public class Order {

    private Long id;

    private long orderNo;

    private Long userId;

    private Double totalPrice;

    private String payStatus;

    private String payMethod;

    private Date addTime;

    private Date updateTime;
}
