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
public class IssueVO {
    private Long id;
    private Long bookId;
    private String bookName;
    private String isbn;
    private Integer issueQuantity;
    private LocalDateTime issueDate;
    private Long receiverId;
    private String receiverName;
    private Integer status; //  领取状态
    private String purpose;
    private String role;
    private String receiverSchool; // 领取人学校
    private LocalDateTime createTime;
}