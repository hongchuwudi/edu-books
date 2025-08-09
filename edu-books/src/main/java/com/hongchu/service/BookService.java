package com.hongchu.service;

import com.hongchu.dto.BookDTO;
import com.hongchu.dto.BookQueryDTO;
import com.hongchu.dto.BookTypeDTO;
import com.hongchu.dto.BookTypeQueryDTO;
import com.hongchu.entity.Book;
import com.hongchu.result.PageResult;
import com.hongchu.vo.BookStatisticsVO;
import com.hongchu.vo.BookTypeVO;
import com.hongchu.vo.BookVO;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface BookService {

    BookVO getBookById(Long id);

    void addBookType(BookDTO bookDTO);

    void deleteBook(Long id);

    void updateBook(BookDTO bookDTO);

    PageResult<BookVO> queryBookByPage(BookQueryDTO bookQueryDTO);

    List<BookStatisticsVO> getTextbookStatistics(LocalDate startDate, LocalDate endDate, Long bookId);
}