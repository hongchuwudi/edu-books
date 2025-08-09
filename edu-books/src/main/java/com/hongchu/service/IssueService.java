package com.hongchu.service;

import com.hongchu.dto.IssueAddDTO;
import com.hongchu.dto.IssueQueryDTO;
import com.hongchu.dto.OrderPlaceDTO;
import com.hongchu.dto.OrderQueryDTO;
import com.hongchu.entity.Issue;
import com.hongchu.entity.Order;
import com.hongchu.result.PageResult;
import com.hongchu.vo.IssueVO;

import java.util.List;

public interface IssueService {

    PageResult<IssueVO> queryIssueByPage(IssueQueryDTO queryDTO);

    /**
     * 领取状态改变
     * @param userId
     * @param status
     */
    void changeStatusByUserId(Long userId, Integer status);

    /**
     * 新增领取记录
     * @param issue
     */
    void insert(IssueAddDTO issue);
}
