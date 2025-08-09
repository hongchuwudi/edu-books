package com.hongchu.mapper;

import com.hongchu.dto.BookTypeDTO;
import com.hongchu.dto.BookTypeQueryDTO;
import com.hongchu.dto.IssueAddDTO;
import com.hongchu.dto.IssueQueryDTO;
import com.hongchu.entity.BookType;
import com.hongchu.entity.GraSubType;
import com.hongchu.entity.Issue;
import com.hongchu.vo.BookTypeVO;
import com.hongchu.vo.IssueVO;
import com.hongchu.vo.IssueVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;


@Mapper
public interface IssueMapper {

    List<IssueVO> selectIssueByCondition(IssueQueryDTO queryDTO);

    @Update("update edu_books.issue set status = #{status} where id = #{id}")
    void changeStatus(Long id, Integer status);

    void insert(IssueAddDTO issue);

    @Select("select * from edu_books.issue where id = #{Id}")
    Issue getById(Long Id);
}