package com.hongchu.vo;

import org.apache.ibatis.annotations.Mapper;

import lombok.Data;
import java.util.Date;

//    "id": 1, "name":"王浩然", "gender":"男", "deptId":1, "majorId":1, "jobId":null, "typeId":null, "employmentStatus":1, "createTime":"2025-06-27 10:42:55", "updateTime":"2025-06-27 10:42:55", "createUser":1, "updateUser":1


@Data
public class TestVO {
    private Integer id;
    private String name;
    private String gender;
    private Integer deptId;
    private Integer majorId;
    private Integer jobId;
    private Integer typeId;
    private Integer employmentStatus; // 1-就业 0-待业
    private Date createTime;
    private Date updateTime;
    private Integer createUser;
    private Integer updateUser;

    // 全参构造器
    public TestVO(Integer id, String name, String gender, Integer deptId,
                  Integer majorId, Integer jobId, Integer typeId,
                  Integer employmentStatus, Date createTime, Date updateTime,
                  Integer createUser, Integer updateUser) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.deptId = deptId;
        this.majorId = majorId;
        this.jobId = jobId;
        this.typeId = typeId;
        this.employmentStatus = employmentStatus;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.createUser = createUser;
        this.updateUser = updateUser;
    }

    // 简化构造器（根据你注释中的使用方式）
    public TestVO(Integer id, String name) {
        this(id, name, "男", 1, 1, null, null, 1,
                new Date(), new Date(), 1, 1);
    }
}