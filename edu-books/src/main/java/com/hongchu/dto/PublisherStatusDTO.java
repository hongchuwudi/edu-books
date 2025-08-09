package com.hongchu.dto;

import lombok.Data;

@Data
public class PublisherStatusDTO {
    private Long pubId;                // 出版社ID
    private Integer status;         // 目标状态(0:禁用，1:启用)
}