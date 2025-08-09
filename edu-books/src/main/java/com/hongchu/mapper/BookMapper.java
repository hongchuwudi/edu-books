package com.hongchu.mapper;

import com.hongchu.dto.BookDTO;
import com.hongchu.dto.BookQueryDTO;
import com.hongchu.entity.Book;
import com.hongchu.vo.BookStatisticsVO;
import com.hongchu.vo.BookVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.StatementType;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;


@Mapper
public interface BookMapper {

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    @Select("SELECT " +
            "        b.id AS id," +
            "        b.isbn," +
            "        b.book_name as bookName," +
            "        b.price," +
            "        b.stock," +
            "        b.picture," +
            "        b.little_comment," +
            "        p.pub_name AS publisherName," +
            "        p.contact_name AS publisherContact," +
            "        p.phone AS publisherPhone," +
            "        p.id AS pubId," +
            "        bt.sub_id AS subject," +
            "        g.name gradeName," +
            "        s.name subjectName," +
            "        bt.gra_id AS grade," +
            "        b.create_time," +
            "        b.update_time" +
            "    FROM " +
            "        book b" +
            "    INNER JOIN " +
            "        publisher p ON b.pub_id = p.id" +
            "    INNER JOIN " +
            "        book_type bt ON b.type_id = bt.id" +
            "    INNER JOIN " +
            "         grade g ON bt.gra_id = g.id" +
            "    INNER JOIN " +
            "        subject s ON bt.sub_id = s.id" +
            "    WHERE " +
            "        b.id = #{id}")
    BookVO selectById(Long id);

    /**
     * 新加教材
     *
     * @param bookDTO
     */
    void insertBookSelective(BookDTO bookDTO);

    /**
     * 删除教材
     *
     * @param id
     */
    @Delete("delete from book where id = #{id}")
    void deleteById(Long id);

    /**
     * 更新教材内容
     *
     * @param bookDTO
     */
    void updateBookSelective(BookDTO bookDTO);

    /**
     * 条件分页查询
     *
     * @param bookQueryDTO
     * @return
     */
    List<BookVO> selectByCondition(BookQueryDTO bookQueryDTO);

    /**
     * 根据id查询
     *
     * @param bookId 书id
     * @return
     */
    @Select("select * from book where id = #{bookId};")
    Book getById(Long bookId);

    /**
     * 调用存储过程统计教材信息
     *
     * @param startDateTime 开始时间
     * @param endDateTime   结束时间
     * @param bookId        教材ID
     * @return 统计结果列表
     */
    @Options(statementType = StatementType.CALLABLE)
    List<BookStatisticsVO> oIIStatistics(
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            @Param("bookId") Long bookId);

}