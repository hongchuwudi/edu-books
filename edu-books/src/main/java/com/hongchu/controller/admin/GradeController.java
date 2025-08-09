package com.hongchu.controller.admin;

import com.hongchu.dto.BookTypeDTO;
import com.hongchu.entity.BookType;
import com.hongchu.entity.Grade;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.BookTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/admin/grade")
@CrossOrigin
public class GradeController {
    @Autowired
    private BookTypeService bookTypeService;

    @PutMapping
    public Result<Void> updateGra(@RequestBody BookTypeDTO dto) {
        log.info("根据年级id={}修改年级,新名:{}", dto.getId(), dto.getName());
        bookTypeService.updateGra(dto.getId(), dto.getName());
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> deleteGraByGraId(Long id) {
        log.info("根据年级id删除年级:{}", id);
        bookTypeService.deleteGraByGraId(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Grade> getGraByGraId(@PathVariable("id") Long graId) {
        log.info("根据年级id查询年级列表:{}", graId);
        return Result.success(bookTypeService.getGraByGraId(graId));
    }

    @PostMapping
    public Result<Void> insertGra(@RequestBody BookTypeDTO name) {
        log.info("新加年级:{}", name.getName());
        bookTypeService.insertGra(name.getName());
        return Result.success();
    }

    @GetMapping("/listAllGra")
    public Result<PageResult<Grade>> listAllGras() {
        log.info("获取所有年级....");
        PageResult<Grade> pageResult = bookTypeService.getAllGrades();
        return Result.success(pageResult);
    }
}