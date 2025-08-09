package com.hongchu.controller.admin;

import com.hongchu.dto.BookDTO;
import com.hongchu.dto.BookQueryDTO;
import com.hongchu.dto.BookTypeDTO;
import com.hongchu.dto.BookTypeQueryDTO;
import com.hongchu.entity.Book;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.BookService;
import com.hongchu.vo.BookTypeVO;
import com.hongchu.vo.BookVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController("AdminBookController")
@RequestMapping("/admin/book")
@CrossOrigin
public class BookController {
    @Autowired
    private BookService bookService;

    /**
     * 根据id查询教材分类
     * @param id id
     * @return Result成功
     */
    @GetMapping("/{id}")
    public Result<BookVO> getBookTypeById(@PathVariable Long id) {
        log.info("开始查询教材详情, ID: {}", id);
        return Result.success(bookService.getBookById(id));
    }

    /**
     * 添加教材
     * @param bookDTO book传输对象
     * @return Result成功
     */
    @PostMapping("/add")
    public Result<Object> addBookType(@RequestBody BookDTO bookDTO) {
        log.info("开始添加教材:{}",bookDTO);
        bookService.addBookType(bookDTO);
        return Result.success();
    }

    /**
     * 删除教材类型
     * @param id
     * @return
     */
    @DeleteMapping("/delete")
    public Result<Object> deleteBookType(Long id) {
        log.info("开始删除教材, ID: {}", id);
        bookService.deleteBook(id);
        return Result.success();
    }

    /**
     * 更新教材分类
     * @param bookDTO
     * @return
     */
    @PutMapping("/update")
    public Result<Object> updateBookType(@RequestBody BookDTO bookDTO) {
        log.info("开始更新教材: {}", bookDTO);
        bookService.updateBook(bookDTO);
        return Result.success();
    }

    /**
     * 条件分页查询
     * @param bookQueryDTO
     * @return
     */
    @PostMapping("/page")
    public Result<PageResult<BookVO>> queryBookByPage(@RequestBody BookQueryDTO bookQueryDTO) {
        log.info("开始条件分页查询教材:{}",bookQueryDTO);
        PageResult<BookVO> pageResult = bookService.queryBookByPage(bookQueryDTO);
        return Result.success(pageResult);
    }
}
