package com.hongchu.mapper;

import com.hongchu.dto.PublisherQueryDTO;
import com.hongchu.entity.Publisher;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Mapper
public interface PublisherMapper {

    /**
     * 根据id来查找出版社
     * @param id
     * @return
     */
    @Select("select * from publisher where id = #{id}")
    public Publisher getByID(Long id);

    /**
     * 新加出版社
     * @param publisher
     */
    void add(Publisher publisher);

    /**
     * 更新出版社相关字段信息
     * @param publisherResult
     */
    void update(Publisher publisherResult);

    /**
     * 条件分页查询
     * @param queryDTO
     * @return
     */
    List<Publisher> listPublishers(PublisherQueryDTO queryDTO);

    /**
     * 根据ID删除出版社
     * @param pubId 出版社ID
     * @return 影响的行数
     */
    @Delete("DELETE FROM publisher WHERE id = #{pubId}")
    void deleteById(@Param("pubId") Long pubId);

    /**
     * 查询所有的出版社
     * @return
     */
    @Select("select * from publisher;")
    List<Publisher> listAllPublishers();

    @Select("select count(*) from edu_books.publisher")
    int total();
}
