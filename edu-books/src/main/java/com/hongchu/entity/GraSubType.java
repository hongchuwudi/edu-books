package com.hongchu.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GraSubType {
    private Long graId;          // 年级代码
    private String gradeName;   // 年级名称
    private List<Subject> subs = new ArrayList<>();   //  年级下的科目
}