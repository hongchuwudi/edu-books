package com.hongchu.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class IssueQueryDTO {
    private String bookName;      // 教材名称(模糊查询)
    private String receiverName;  // 领取人姓名(模糊查询)
    private LocalDateTime startDate;    // 领取开始日期
    private LocalDateTime endDate;      // 领取结束日期
    private String purpose;      // 领取用途(模糊查询)
    private Integer status;       //    查看领取状态
    private Integer pageNum = 1;  // 当前页码
    private Integer pageSize = 10; // 每页记录数
}