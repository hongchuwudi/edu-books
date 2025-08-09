package com.hongchu.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 单机版雪花算法ID生成器
 * 适用于单机环境
 */
@Component
@AllArgsConstructor
@NoArgsConstructor
public class SnowflakeIdGeneratorUtil {
    // 起始的时间戳（可自定义，这里使用2020-01-01）
    private final static long START_TIMESTAMP = 1577808000000L;
    // 每一部分占用的位数
    private final static long SEQUENCE_BIT = 12;   // 序列号占用的位数
    private final static long MACHINE_BIT = 0;     // 机器标识占用的位数（单机固定为0）
    // 每一部分的最大值
    private final static long MAX_SEQUENCE = ~(-1L << SEQUENCE_BIT);
    // 每一部分向左的位移
    private final static long MACHINE_LEFT = SEQUENCE_BIT;
    private final static long TIMESTAMP_LEFT = MACHINE_LEFT + MACHINE_BIT;
    private long sequence = 0L;       // 序列号
    private long lastTimestamp = -1L; // 上一次时间戳

    /**
     * 生成下一个ID
     * @return 唯一ID
     */
    public synchronized long nextId() {
        long currTimestamp = getNewTimestamp();

        // 如果当前时间小于上一次ID生成的时间戳，说明系统时钟回退过，此时应当抛出异常
        if (currTimestamp < lastTimestamp)
            throw new RuntimeException("Clock moved backwards. Refusing to generate id");

        // 如果是同一时间生成的，则进行序列号自增
        if (currTimestamp == lastTimestamp) {
            sequence = (sequence + 1) & MAX_SEQUENCE;
            // 序列号已经达到最大值，需要等待下一毫秒
            if (sequence == 0L) currTimestamp = getNextMill();
        } else  sequence = 0L;  // 时间戳改变，序列号重置

        // 上次生成ID的时间戳
        lastTimestamp = currTimestamp;

        // 移位并通过或运算拼到一起组成64位的ID
        // 单机环境下，机器ID固定为0，不需要数据中心ID
        return ((currTimestamp - START_TIMESTAMP) << TIMESTAMP_LEFT)    // 时间戳部分
                | (0L << MACHINE_LEFT)                                  // 机器标识部分（固定为0）
                | sequence;                                             // 序列号部分
    }

    /**
     * 获取下一毫秒
     * @return 下一毫秒时间戳
     */
    private long getNextMill() {
        long mill = getNewTimestamp();
        while (mill <= lastTimestamp)
            mill = getNewTimestamp();
        return mill;
    }

    /**
     * 获取当前时间戳
     * @return 当前时间(毫秒)
     */
    private long getNewTimestamp() {
        return System.currentTimeMillis();
    }
}