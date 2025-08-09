package com.hongchu.entity;

import lombok.Getter;

@Getter
public enum AllSub {
    // 基础科目
    CHINESE(1, "语文"),
    MATH(2, "数学"),
    ENGLISH(3, "英语"),
    POLITICS(4, "政治"),
    HISTORY(5, "历史"),
    GEOGRAPHY(6, "地理"),
    PHYSICS(7, "物理"),
    CHEMISTRY(8, "化学"),
    BIOLOGY(9, "生物"),

    // 大学科目
    ADVANCED_MATH_I(11, "高等数学(上)"),
    ADVANCED_MATH_II(12, "高等数学(下)"),
    LINEAR_ALGEBRA(13, "线性代数"),
    PROBABILITY(14, "概率论"),

    // 其他常见科目
    PE(21, "体育"),
    MUSIC(22, "音乐"),
    ART(23, "美术"),
    COMPUTER(24, "信息技术"),
    TECHNOLOGY(25, "通用技术"),
    MORAL(26, "道德与法治"),

    // 职业教育科目
    ACCOUNTING(31, "会计基础"),
    BUSINESS(32, "商业管理"),

    // 特殊科目
    RESEARCH(41, "研究性学习"),
    PRACTICE(42, "综合实践");


    private final int code;
    private final String name;

    AllSub(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static String getNameByCode(int code) {
        for (AllSub subject : values()) {
            if (subject.code == code) {
                return subject.name;
            }
        }
        return "未知科目";
    }
}