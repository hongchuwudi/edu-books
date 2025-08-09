package com.hongchu.mapper;

import com.hongchu.dto.BookTypeDTO;
import com.hongchu.dto.BookTypeQueryDTO;
import com.hongchu.entity.BookType;
import com.hongchu.entity.GraSubType;
import com.hongchu.entity.Grade;
import com.hongchu.entity.Subject;
import com.hongchu.vo.BookTypeVO;
import org.apache.ibatis.annotations.*;

import java.util.List;


@Mapper
public interface BookTypeMapper {

    //  book_type表
    //  根据id查询教材分类
    @Select("SELECT bt.gra_id grade,bt.sub_id subject, bt.*,g.name graName,s.name subName FROM book_type bt " +
            "join grade g on g.id = bt.gra_id " +
            "join subject s on s.id = bt.sub_id  " +
            "WHERE bt.id = #{id}")
    BookTypeVO selectById(Long id);

    @Select("select count(*) from edu_books.book_type where gra_id = #{id}")
    int selectByGraId(Long id);

    @Select("select count(*) from edu_books.book_type where sub_id = #{id}")
    int selectBySubId(Long id);

    //  添加教材分类
    @Insert("insert into book_type(id,gra_id,sub_id) values (#{id},#{grade},#{subject})")
    void insert(BookTypeDTO bookTypeDTO);

//    //  分页条件查询教材分类
//    List<BookTypeVO> selectPageByCondition(BookTypeQueryDTO bookTypeQueryDTO);

    //  删除教材分类
    @Delete("delete from book_type WHERE id = #{id}")
    void deleteById(Long id);

    //  根据id字段更新分类
    int updateById(BookTypeDTO bookTypeDTO);

    //  根据gra_id和sub_id查询分类
    @Select("select id from book_type where gra_id = #{gra} and sub_id = #{sub}")
    Long selectBySubAndGra(Long gra,Long sub);



    //  grade 和 subject 表
    //  添加年级
    @Insert("insert into grade(name,create_time,update_time) value (#{name},NOW(),NOW())")
    void insertGra(String name);

    //  添加科目
    @Insert("insert into subject(name,create_time,update_time) value (#{name},NOW(),NOW())")
    void insertSub(String name);

    //  删除年级
    @Delete("delete from grade where id = #{id}")
    void deleteGraByGraId(Long id);
    //  删除科目
    @Delete("delete from subject where id = #{id}")
    void deleteSubBySubId(Long id);

    //  修改年级
    @Update("update grade set name = #{name} where id = #{id}")
    void updateGra(Long id,String name);

    //  修改科目
    @Update("update subject set name = #{name} where id = #{id}")
    void updateSub(Long id,String name);

    //  根据年级id查年级
    @Select("select id graId,name graName,create_time,update_time from grade where id = #{graId}")
    Grade getGraByGraId(Long graId);

    //  根据科目id查询科目
    @Select("select id subId,name subName,create_time,update_time from subject where id = #{subId}")
    Subject getSubBySubId(Long subId);

    //  单独查询所有的年级列表
    @Select("select *,grade.name graName,id graId from grade")
    List<Grade> getAllGrades();

    //  单独查询所有的科目列表
    @Select("select *,subject.name subName,id subId from subject")
    List<Subject> getAllSubs();



    //  book_type表,grade表 和 subject表 多表联查
    //  查询单个年级下的科目列表
    List<Subject> getByGrade(Long grade);

    //  查询所有的年级及其下的科目
    List<GraSubType> getAllGrade();

}