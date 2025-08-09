package com.hongchu.service;

import com.hongchu.dto.BookTypeDTO;
import com.hongchu.dto.BookTypeQueryDTO;
import com.hongchu.entity.BookType;
import com.hongchu.entity.GraSubType;
import com.hongchu.entity.Grade;
import com.hongchu.entity.Subject;
import com.hongchu.result.PageResult;
import com.hongchu.vo.BookTypeVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface BookTypeService {
    // book_type相关
    //  添加教材分类
    void addBookType(BookTypeDTO bookTypeDTO);

    //  删除图书分类
    void deleteBookType(Long id);

    //  更新图书分类
    void updateBookType(BookTypeDTO bookTypeDTO);

    //  根据图书id获取图书分类
    BookTypeVO getBookTypeById(Long id);

//    //  分类分页条件查询
//    PageResult<BookTypeVO> queryBookTypeByPage(BookTypeQueryDTO bookTypeQueryDTO);





    //  grade 和 subject 表
    //  添加年级 添加科目
    void insertGra(String name);
    void insertSub(String name);

    //  删除年级 删除科目
    void deleteGraByGraId(Long id);
    void deleteSubBySubId(Long id);

    //  修改年级 修改科目
    void updateGra(Long id,String name);
    void updateSub(Long id,String name);

    //  根据年级id查年级列表 根据科目id查询科目列表
    Grade getGraByGraId(Long graId);
    Subject getSubBySubId(Long subId);

    //  单独查询年级和科目
    public PageResult<Subject> getAllSubs();
    public PageResult<Grade> getAllGrades();

    //  多表联查
    //  查询所有的年级及其下科目
    List<GraSubType> getAll();

    //  查询单个年级信息及其下所有科目
    GraSubType getBookTypeByGradeId(Long grade);
}