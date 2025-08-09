package com.hongchu.dto;

import lombok.Data;
import javax.validation.constraints.*;

/**
 * 出版社信息更新DTO
 */
@Data
public class PublisherUpdateDTO {
    private Long id;

    @Size(min = 2, max = 50, message = "出版社名称长度应在2-50字符之间")
    private String pubName;         // 出版社名称

    @Size(min = 2, max = 50, message = "联系人姓名长度应在2-50字符之间")
    private String contactName;     // 联系人姓名

    @Pattern(regexp = "^[0-9]+$", message = "电话号码必须为纯数字")
    @Size(min = 6, max = 20, message = "电话号码长度应在6-20位之间")
    private String phone;           // 联系电话

    @Size(max = 150, message = "地址长度不能超过150字符")
    private String address;         // 地址

}