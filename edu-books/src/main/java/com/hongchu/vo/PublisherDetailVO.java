package com.hongchu.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PublisherDetailVO {
    private Long id;                // 出版社ID
    private String pubName;         // 出版社名称
    private String contactName;     // 联系人姓名
    private String phone;           // 联系电话
    private String address;         // 地址

    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
}