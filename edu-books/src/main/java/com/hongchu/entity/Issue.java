package com.hongchu.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Issue {
    //  表字段
    private Long id;            //  id
    private Long bookId;       //  教材id，外键关联book表
    private Integer issueQuantity; //  领用数量(出库数量)
    private LocalDateTime issueDate;     //  领用日期
    private Long receiverId;   //  领用人id
    private String purpose;        //  领用用途

    //  表外字段
    private String bookName;        //  书本名称
    private String receiverName;    //  领取人姓名
}
