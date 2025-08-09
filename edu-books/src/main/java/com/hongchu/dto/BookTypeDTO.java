package com.hongchu.dto;

import lombok.Data;
import javax.validation.constraints.Size;

@Data
public class BookTypeDTO {
    private Long id;
    private int subject;        //  科目id
    private int grade;          //  年级id

    private String name;        //  添加年级或者科目时候使用
}