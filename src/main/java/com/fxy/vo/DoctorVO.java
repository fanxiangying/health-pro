package com.fxy.vo;

import lombok.Data;

@Data
public class DoctorVO {
    /** 订单ID */
    private Long orderId;
    /** 项目ID */
    private Integer projectId;
    /** 医生ID（admin_id，对应 role=2 的 user.id） */
    private Integer adminId;
    /** 当前选择的细项ID（单条录入用） */
    private Integer itemId;
    /** 细项名称（冗余字段，方便展示/回放） */
    private String itemName;
    /** 体检小结内容 */
    private String resume;

}
