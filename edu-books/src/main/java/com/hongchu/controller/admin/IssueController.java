package com.hongchu.controller.admin;

import com.hongchu.dto.IssueAddDTO;
import com.hongchu.dto.IssueQueryDTO;
import com.hongchu.dto.IssueStatusDTO;
import com.hongchu.entity.Issue;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.IssueService;
import com.hongchu.vo.IssueVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Insert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("AdminIssueController")
@RequestMapping("/admin/issue")
@Slf4j
@CrossOrigin
public class IssueController {

    @Autowired
    private IssueService issueService;

    @PostMapping("/add")
    public Result<Void> insertOne(@RequestBody IssueAddDTO IssueAddDTO){
        log.info("添加新领取记录:{}", IssueAddDTO);
        issueService.insert(IssueAddDTO);
        return Result.success();
    }

    /**
     * 分页查询领取
     *
     * @param queryDTO
     * @return
     */
    @PostMapping("/page")
    public Result<PageResult<IssueVO>> queryIssueByPage(@RequestBody IssueQueryDTO queryDTO) {
        log.info("领取记录分页查询: {}", queryDTO);
        PageResult<IssueVO> pageResult = issueService.queryIssueByPage(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 改变领取状态
     *
     * @param issueStatusDTO
     * @return
     */
    @PutMapping("/changeStatus")
    public Result<Void> changeStatusByUserId(@RequestBody IssueStatusDTO issueStatusDTO) {
        log.info("改变领取状态: Id = {},status = {}", issueStatusDTO.getId(), issueStatusDTO.getStatus());
        issueService.changeStatusByUserId(issueStatusDTO.getId(), issueStatusDTO.getStatus());
        return Result.success();
    }

}

