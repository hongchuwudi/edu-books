package com.hongchu.controller.admin;

import com.hongchu.dto.BookTypeDTO;
import com.hongchu.entity.Subject;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.BookTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/admin/subject")
@CrossOrigin
public class SubjectController {
    @Autowired
    private BookTypeService bookTypeService;

    @PutMapping
    public Result<Void> updateSub(@RequestBody BookTypeDTO dto) {
        log.info("根据科目id={}修改科目,新名:{}", dto.getId(), dto.getName());
        bookTypeService.updateSub(dto.getId(), dto.getName());
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> deleteSubBySubId(Long id){
        log.info("根据科目id删除年级:{}",id);
        bookTypeService.deleteSubBySubId(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Subject> getSubBySubId(@PathVariable("id") Long subId) {
        log.info("根据科目id查询科目列表:{}",subId);
        return Result.success(bookTypeService.getSubBySubId(subId));
    }

    @PostMapping
    public Result<Void> insertSub(@RequestBody BookTypeDTO name) {
        log.info("新加科目:{}",name.getName());
        bookTypeService.insertSub(name.getName());
        return Result.success();
    }

    @GetMapping("/listAllSub")
    public Result<PageResult<Subject>> listAllSubs() {
        log.info("获取所有科目....");
        PageResult<Subject> pageResult = bookTypeService.getAllSubs();
        return Result.success(pageResult);
    }
}
