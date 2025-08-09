package com.hongchu.service.impl;

import com.hongchu.dto.BookTypeDTO;
import com.hongchu.entity.BookType;
import com.hongchu.entity.GraSubType;
import com.hongchu.entity.Grade;
import com.hongchu.entity.Subject;
import com.hongchu.exception.BaseException;
import com.hongchu.mapper.BookTypeMapper;
import com.hongchu.result.PageResult;
import com.hongchu.service.BookTypeService;
import com.hongchu.vo.BookTypeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class BookTypeServiceImpl implements BookTypeService {
    @Autowired
    private BookTypeMapper bookTypeMapper;

    /**
     * 添加分类
     *
     * @param bookTypeDTO
     */
    @Override
    public void addBookType(BookTypeDTO bookTypeDTO) {
        bookTypeMapper.insert(bookTypeDTO);
    }

    /**
     * 根据id删除分类
     *
     * @param id
     */
    @Override
    @Transactional
    public void deleteBookType(Long id) {
        bookTypeMapper.deleteById(id);
    }

    /**
     * 根据id修改教材分类名称
     *
     * @param bookTypeDTO
     */
    @Override
    public void updateBookType(BookTypeDTO bookTypeDTO) {
        bookTypeMapper.updateById(bookTypeDTO);
    }

    /**
     * 根据id查询分类
     *
     * @param id
     * @return
     */
    @Override
    public BookTypeVO getBookTypeById(Long id) {
        return bookTypeMapper.selectById(id);
    }

    //  单独查询所有年级 或者 科目
    @Override
    public PageResult<Grade> getAllGrades() {
        List<Grade> grades = bookTypeMapper.getAllGrades();
        return new PageResult<>(grades.size(),grades);
    }
    @Override
    public PageResult<Subject> getAllSubs() {
        List<Subject> subs = bookTypeMapper.getAllSubs();
        return new PageResult<>(subs.size(),subs);
    }

    //  添加年级 或者 科目
    @Override
    public void insertGra(String name) {
        if(name == null || name.equals(" "))
            throw new BaseException("名称不能为空");
        bookTypeMapper.insertGra(name);
    }
    @Override
    public void insertSub(String name) {
        if(name == null || name.equals(" "))
            throw new BaseException("名称不能为空");
        bookTypeMapper.insertSub(name);
    }

    //  根据年级id删除年级 或者 删除科目
    @Override
    public void deleteGraByGraId(Long id) {
        int count = bookTypeMapper.selectByGraId(id);
        if(count >  0)   throw new BaseException("当前年级下存在教材类型,无法删除");

        bookTypeMapper.deleteGraByGraId(id);
    }
    @Override
    public void deleteSubBySubId(Long id) {
        int count = bookTypeMapper.selectBySubId(id);
        if(count > 0)   throw new BaseException("当前科目下存在教材类型,无法删除");

        bookTypeMapper.deleteSubBySubId(id);
    }

    //  修改年级或者科目
    @Override
    public void updateGra(Long id, String name) {
        if(id == null) throw new BaseException("id不能为空");
        if(name == null) throw new BaseException("名称字段不能为空");
        bookTypeMapper.updateGra(id,name);
    }
    @Override
    public void updateSub(Long id, String name) {
        if(id == null) throw new BaseException("id不能为空");
        if(name == null) throw new BaseException("名称字段不能为空");
        bookTypeMapper.updateSub(id,name);
    }

    //  根据科目id查询年级列表 或者 查询科目列表
    @Override
    public Grade getGraByGraId(Long graId) {
        return bookTypeMapper.getGraByGraId(graId);
    }
    @Override
    public Subject getSubBySubId(Long subId) {
        return bookTypeMapper.getSubBySubId(subId);
    }


    //  查询单个年级信息及其下所有科目
    @Override
    @Transactional
    public GraSubType getBookTypeByGradeId(Long gradeId) {
        GraSubType bookType = GraSubType.builder().graId(gradeId).build();

        //补充科目纾解
        bookType.setSubs(bookTypeMapper.getByGrade(gradeId));

        //  补充年级名称
        Grade grade = bookTypeMapper.getGraByGraId(gradeId);
        bookType.setGradeName(grade.getGraName());

        //  设置GradeName并返回
        return bookType;
    }

    //  查询所有年级及其下的所有科目
    @Override
    public List<GraSubType> getAll() {
        return bookTypeMapper.getAllGrade();
    }
}