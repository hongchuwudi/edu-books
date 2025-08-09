package com.hongchu.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hongchu.dto.BookDTO;
import com.hongchu.dto.BookQueryDTO;
import com.hongchu.entity.Book;
import com.hongchu.exception.BaseException;
import com.hongchu.mapper.BookMapper;
import com.hongchu.mapper.BookTypeMapper;
import com.hongchu.result.PageResult;
import com.hongchu.service.BookService;
import com.hongchu.utils.SnowflakeIdGeneratorUtil;
import com.hongchu.vo.BookStatisticsVO;
import com.hongchu.vo.BookVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class BookServiceImpl implements BookService {
    @Autowired private BookMapper bookMapper;
    @Autowired private BookTypeMapper bookTypeMapper;
    /**
     * 根据id查询书籍
     * @param id
     * @return
     */
    @Override
    public BookVO getBookById(Long id) {
        return bookMapper.selectById(id);
    }

    /**
     * 新加书籍
     * @param bookDTO
     */
    @Override
    public void addBookType(BookDTO bookDTO) {
        //  将sub和gra结合查询typeId
        Long gra = bookDTO.getGrade();
        Long sub = bookDTO.getSubject();

        //  回显typeId
        if(gra != null && sub != null)
            bookDTO.setTypeId(bookTypeMapper.selectBySubAndGra(gra,sub));
        //  isbn规则校验
        if (!bookDTO.getIsbn().substring(0, 4).equalsIgnoreCase("isbn"))
            throw new BaseException("书籍版号必须以ISBN(不区分大小写)开头");
        if (bookDTO.getIsbn().length() != 14 || !bookDTO.getIsbn().substring(4).matches("\\d{10}"))
            throw new BaseException("ISBN必须是14位长度，且后10位为数字");

        
        if(bookDTO.getTypeId() == null) throw new BaseException("当前分类不存在,清先添加分类");

        bookMapper.insertBookSelective(bookDTO);
    }

    /**
     * 删除教材
     * @param id
     */
    @Override
    public void deleteBook(Long id) {
        bookMapper.deleteById(id);
    }

    /**
     * 更新教材字段
     * @param bookDTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBook(BookDTO bookDTO) {
        //  将sub和gra结合查询typeId
        Long gra = bookDTO.getGrade();
        Long sub = bookDTO.getSubject();

        //  回显typeId
        if(gra != null && sub != null)
            bookDTO.setTypeId(bookTypeMapper.selectBySubAndGra(gra,sub));

        if(bookDTO.getTypeId() == null) throw new BaseException("当前分类不存在,清先添加分类");

        //  更新数据库
        bookMapper.updateBookSelective(bookDTO);
    }

    /**
     * 分页条件查询教材
     * @param bookQueryDTO
     * @return
     */
    @Override
    public PageResult<BookVO> queryBookByPage(BookQueryDTO bookQueryDTO) {
        int pageSize = bookQueryDTO.getIsAll() ? Integer.MAX_VALUE : bookQueryDTO.getPageSize();
        int pageNum = bookQueryDTO.getIsAll() ? 1 : bookQueryDTO.getPageNum();

        //  pageHelper
        PageHelper.startPage(pageNum,pageSize);
        List<BookVO> list = bookMapper.selectByCondition(bookQueryDTO);

        //  pageInfo信息
        PageInfo<BookVO> pageInfo = new PageInfo<>(list);
        long total = pageInfo.getTotal();

        //  封装数据返回
        return new PageResult<>(total,list);
    }

    /**
     * 存储过程统计订购入库领取
     * @param startDate 开始日期(可为null)
     * @param endDate   结束日期(可为null)
     * @param bookId    课本id(可为null)
     * @return 统计结果
     */
    @Override
    public List<BookStatisticsVO> getTextbookStatistics(LocalDate startDate, LocalDate endDate, Long bookId) {
        // 处理日期转换
        LocalDateTime beginDateTime = null;
        LocalDateTime endDateTime = null;

        if (startDate != null) beginDateTime = startDate.atTime(LocalTime.MIN);  // 转换为当天的00:00:00.0000000000
        if (endDate != null) endDateTime = endDate.atTime(LocalTime.MAX);  // 转换为当天的23:59:59.999999999

        log.info("调用存储过程统计，参数: start={}, end={}, bookId={}", beginDateTime, endDateTime, bookId);

        // 调用存储过程
        return bookMapper.oIIStatistics(beginDateTime, endDateTime, bookId);
    }
}