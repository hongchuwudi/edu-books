package com.hongchu.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

// 下单DTO
@Data
public class OrderPlaceDTO {
    @NotNull(message = "订购数量不能为空")
    @Min(value = 1, message = "订购数量必须大于0")
    private Integer orderQuantity;
    
    @NotNull(message = "教材ID不能为空")
    private Long bookId;
    
    @NotNull(message = "订购人ID不能为空")
    private Long orderUserId;
    
    @NotNull(message = "订购类型不能为空")
    private Integer orderType; // 1-教师订购，2-学生订购
}