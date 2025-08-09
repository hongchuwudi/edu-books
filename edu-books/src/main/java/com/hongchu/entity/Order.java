package com.hongchu.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Long id;
    private Integer orderQuantity;
    private Date orderDate;
    private Long bookId;
    private Long orderUserId;
    private Integer orderType;          // 1-教师订购，2-学生订购
    private Integer status;             // 1-已下单,2-已完成,3-已取消

    private String orderPersonName;
    private String bookName;
}