package com.hongchu.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hongchu.entity.Grade;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BookTypeVO {
    private Long id;
    private Long subject;        //  科目
    private Long grade;          //  年级
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    //  表外字段
    private String graName;
    private String SubName;
}