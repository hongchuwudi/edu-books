package com.hongchu.controller.admin;


import com.hongchu.dto.BookTypeDTO;
import com.hongchu.dto.BookTypeQueryDTO;
import com.hongchu.entity.BookType;
import com.hongchu.entity.GraSubType;
import com.hongchu.entity.Grade;
import com.hongchu.entity.Subject;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.BookTypeService;
import com.hongchu.vo.BookTypeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/bookType")
@CrossOrigin
public class BookTypeController {

    @Autowired
    private BookTypeService bookTypeService;

    /**
     * 添加分类
     * @param bookTypeDTO
     * @return
     */
    @PostMapping("/add")
    public Result<Object> addBookType(@RequestBody BookTypeDTO bookTypeDTO) {
        log.info("开始添加教材类型:{}",bookTypeDTO);
        bookTypeService.addBookType(bookTypeDTO);
        return Result.success();
    }

    /**
     * 删除教材类型
     * @param id
     * @return
     */
    @DeleteMapping("/delete")
    public Result<Object> deleteBookType(Long id) {
        log.info("开始删除教材类型, ID: {}", id);
        bookTypeService.deleteBookType(id);
        return Result.success();
    }

    /**
     * 更新教材分类
     * @param bookTypeDTO
     * @return
     */
    @PutMapping("/update")
    public Result<Object> updateBookType(BookTypeDTO bookTypeDTO) {
        log.info("开始更新教材类型: {}", bookTypeDTO);
       bookTypeService.updateBookType(bookTypeDTO);
        return Result.success();
    }

    /**
     * 根据id查询教材分类
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public Result<BookTypeVO> getBookTypeById(@PathVariable Long id) {
        log.info("开始查询教材类型详情, ID: {}", id);
        return Result.success(bookTypeService.getBookTypeById(id));
    }

    /**
     * 查询单个年级及其下的所有科目
     * @param grade 年级号
     * @return
     */
    @GetMapping("/listOneGrade/{grade}")
    public Result<GraSubType> getSubByGra(@PathVariable Long grade) {
        log.info("开始查询 {} 年级下的所有科目...", grade);
        return Result.success(bookTypeService.getBookTypeByGradeId(grade));
    }

    /**
     * 查询所有年级及其下所有科目
     * @return
     */
    @GetMapping("/listAll")
    public Result<List<GraSubType>> getGra() {
        log.info("开始查询所有年级下的所有科目...");
        return Result.success(bookTypeService.getAll());
    }
}