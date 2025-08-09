package com.hongchu.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InboundVO {
    private Long id;
    private Integer inQuantity;
    private LocalDateTime inDate;
    private Long bookId;
    private String bookName;
    private String isbn;
    private Long operatorId;
    private String operatorName;
    private Long orderId;
    private String batchNo;
    private Integer qualityCheck;
    private String qualityCheckDesc; // 质检状态描述
    private LocalDateTime createTime;
}