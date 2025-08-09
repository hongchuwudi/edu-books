package com.hongchu.dto;

import lombok.Data;

@Data
public class IssueAddDTO {
    //  表字段
    private Long bookId;       //  教材id，外键关联book表
    private int issueQuantity; //  领用数量(出库数量)
    private Long receiverId;   //  领用人id
    private String purpose;        //  领用用途
}
