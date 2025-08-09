package com.hongchu.service;

import com.hongchu.dto.*;
import com.hongchu.entity.Publisher;
import com.hongchu.result.PageResult;
import com.hongchu.vo.PublisherDetailVO;
import com.hongchu.vo.PublisherListVO;

public interface PublisherService {

    /**
     * 新加出版社
     * @param publisherAddDTO
     */
    void add(PublisherAddDTO publisherAddDTO);

    /**
     * 根据id查询出版社
     * @param id
     * @return
     */
    PublisherDetailVO getById(Long id);

    /**
     * 出版社分页条件查询
     * @param queryDTO
     * @return
     */
    PageResult<Publisher> queryPublishers(PublisherQueryDTO queryDTO);

    /**
     * 出版社信息更新
     * @param updateDTO
     */
    void updatePublisher(PublisherUpdateDTO updateDTO);

    /**
     * 删除出版社
     * @param pubId 出版社id
     */
    void deleteByID(Long pubId);

    /**
     * 查询所有出版社列表
     * @return
     */
    PageResult<Publisher> listAll();

    /**
     * 统计出版社数量
     */
    int total();
}
