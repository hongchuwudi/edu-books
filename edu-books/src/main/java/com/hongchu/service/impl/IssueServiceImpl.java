package com.hongchu.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hongchu.dto.IssueAddDTO;
import com.hongchu.dto.IssueQueryDTO;
import com.hongchu.dto.OrderPlaceDTO;
import com.hongchu.dto.OrderQueryDTO;
import com.hongchu.entity.Book;
import com.hongchu.entity.Issue;
import com.hongchu.entity.Order;
import com.hongchu.exception.BaseException;
import com.hongchu.mapper.BookMapper;
import com.hongchu.mapper.IssueMapper;
import com.hongchu.mapper.OrderMapper;
import com.hongchu.result.PageResult;
import com.hongchu.service.BookService;
import com.hongchu.service.IssueService;
import com.hongchu.service.OrderService;
import com.hongchu.vo.BookVO;
import com.hongchu.vo.IssueVO;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class IssueServiceImpl implements IssueService {

    @Autowired
    private IssueMapper issueMapper;
    @Autowired
    private BookService bookService;

    @Override
    public PageResult<IssueVO> queryIssueByPage(IssueQueryDTO queryDTO) {
        //  1.分页插件pagehelper
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        List<IssueVO> list = issueMapper.selectIssueByCondition(queryDTO);

        //  2.封装返回
        PageInfo<IssueVO> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    /**
     * 领取状态改变
     * @param id
     * @param status
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatusByUserId(Long id, Integer status) {
        //  非空校验
        if(id == null || status == null)   throw new BaseException("id和状态不能为空");

        //  检查库存数量是否满足
        Issue issue = issueMapper.getById(id);
        BookVO book = bookService.getBookById(issue.getBookId());
        if(issue.getIssueQuantity() > book.getStock())
            throw new BaseException("库存不足");

        //  改变状态
        issueMapper.changeStatus(id,status);
    }

    /**
     * 新加一条领取记录
     * @param issue
     */
    @Override
    public void insert(IssueAddDTO issue) {
        //  非空校验
        if(issue.getBookId() == null)   throw new BaseException("bookId不能为空");

        //  检查库存数量是否满足
        BookVO book = bookService.getBookById(issue.getBookId());
        if(issue.getIssueQuantity() > book.getStock())
            throw new BaseException("库存不足");

        //  添加到数据库
        issueMapper.insert(issue);
    }
}