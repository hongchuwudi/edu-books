package com.hongchu.service.impl;

import com.github.pagehelper.PageHelper;
import com.hongchu.constant.MessageConstant;
import com.hongchu.dto.*;
import com.hongchu.entity.Publisher;
import com.hongchu.exception.BaseException;
import com.hongchu.exception.PublisherException;
import com.hongchu.mapper.PublisherMapper;
import com.hongchu.result.PageResult;
import com.hongchu.service.PublisherService;
import com.hongchu.vo.PublisherDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Slf4j
public class PublisherServiceImpl implements PublisherService {
    @Autowired private PublisherMapper publisherMapper;

    /**
     * 新增出版社
     * @param publisherAddDTO
     */
    @Override
    public void add(PublisherAddDTO publisherAddDTO) {
//        //  用户密码SHA256加密
//        publisherAddDTO.setPassword(PasswordUtil.encrypt(publisherAddDTO.getPassword()));

        //  创建出版社实体类
        Publisher publisher = Publisher.builder().build();
        BeanUtils.copyProperties(publisherAddDTO,publisher);

        //  存到数据库中
        publisherMapper.add(publisher);
    }

    /**
     * 根据id查询出版社
     * @param id
     * @return
     */
    @Override
    public PublisherDetailVO getById(Long id) {
        //  1.查询publisherDetailVO
        PublisherDetailVO publisherDetailVO = PublisherDetailVO.builder().build();
        Publisher publisher = publisherMapper.getByID(id);

        log.info("id查询结果: {}",publisher);

        //  2.转化为VO并返回
        BeanUtils.copyProperties(publisher,publisherDetailVO);
        return publisherDetailVO;
    }

    /**
     * 分页条件查询
     * @param queryDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageResult<Publisher> queryPublishers(PublisherQueryDTO queryDTO) {
        // 1. 设置分页参数（必须紧邻查询语句之前）
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2. 执行查询（此时SQL已被拦截并自动追加LIMIT）
        List<Publisher> publishers = publisherMapper.listPublishers(queryDTO);

        // 3. 转换VO并返回
        return new PageResult<>(
                publishers.size(),
                publishers
        );
    }

    /**
     * 查询所有出版社列表
     * @return
     */
    @Override
    public PageResult<Publisher> listAll() {
        // 1. 执行查询(加入空的dto,不使用pageHelper就可以查所有了)
        PublisherQueryDTO pubDTO = new PublisherQueryDTO();
        List<Publisher> publishers = publisherMapper.listAllPublishers();

        // 2. 转换VO并返回
        return new PageResult<>(
                publishers.size(),
                publishers
        );
    }

    /**
     * 统计出版社数量
     */
    @Override
    public int total() {
        return publisherMapper.total();
    }

    /**
     * 更新出版社信息
     * @param updateDTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePublisher(PublisherUpdateDTO updateDTO) {
        // 1. 参数基础校验
        if (updateDTO == null) throw new IllegalArgumentException("更新参数不能为null");
        if (updateDTO.getId() == null) throw new IllegalArgumentException("出版社ID不能为null");
        if(updateDTO.getPhone().length() > 15) throw  new BaseException("手机号不正确");
        // 2. 查询现有出版社信息
        Publisher existingPublisher = publisherMapper.getByID(updateDTO.getId());
        if (existingPublisher == null) throw new PublisherException(MessageConstant.PUB_UN_KNOW);

        // 3. 构建更新对象 (使用BeanUtils避免手动set每个字段)
        Publisher updatePublisher = new Publisher();
        BeanUtils.copyProperties(updateDTO, updatePublisher); // 覆盖更新字段

        // 4. 执行更新
        publisherMapper.update(updatePublisher);
    }

    /**
     * 删除出版社
     * @param pubId 出版社id
     */
    @Override
    public void deleteByID(Long pubId) {
        // 1. 参数基础校验
        if (pubId == null) throw new IllegalArgumentException("出版社ID不能为null");

        // 2. 存在性校验
        if (publisherMapper.getByID(pubId) == null) throw new BaseException("出版社不存在或已被删除");

        // 3.删除出版社
        publisherMapper.deleteById(pubId);
    }
}
