package com.hongchu.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InboundQueryDTO {
    private String bookName;       // 教材名称(模糊查询)
    private String operatorName;   // 操作人姓名(模糊查询)
    private LocalDateTime startDate;       // 入库开始日期
    private LocalDateTime endDate;         // 入库结束日期
    private Integer qualityCheck; // 质检状态
    private String batchNo;       // 批次号(模糊查询)
    private Long orderId;        // 关联订单ID
    private Integer pageNum = 1;  // 当前页码
    private Integer pageSize = 10; // 每页记录数
}