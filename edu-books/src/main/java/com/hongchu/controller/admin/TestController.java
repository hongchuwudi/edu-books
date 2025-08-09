package com.hongchu.controller.admin;

import com.hongchu.dto.IssueQueryDTO;
import com.hongchu.entity.User;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.vo.TestVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Slf4j
@RestController
@RequestMapping
@CrossOrigin
public class TestController {

    @DeleteMapping("/api/student/list")
    public Result<PageResult<TestVO>> getAll(IssueQueryDTO dto) {
        log.info("获取学生列表...,{}",dto);

        // 模拟3条学生数据
        List<TestVO> students = Arrays.asList(
                new TestVO(1, "王浩然", "男", 1, 1, 101, 1, 1,
                        new Date(), new Date(), 1, 1),
                new TestVO(2, "李思思", "女", 1, 2, null, null, 0,
                        new Date(), new Date(), 1, 1),
                new TestVO(3, "张伟", "男", 2, 3, 102, 2, 1,
                        new Date(), new Date(), 1, 1)
        );

        return Result.success(new PageResult<>(3,students));
    }


    @DeleteMapping("/{id}")
    public Result<Void> deleteStudent(@PathVariable Integer id) {
        log.info("删除学生，ID: {}", id);
        // 模拟删除操作
        return Result.success(null);
    }
}
