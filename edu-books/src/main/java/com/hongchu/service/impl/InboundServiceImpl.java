package com.hongchu.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hongchu.dto.InboundQueryDTO;
import com.hongchu.mapper.InboundMapper;
import com.hongchu.result.ChartResult;
import com.hongchu.result.PageResult;
import com.hongchu.service.InboundService;
import com.hongchu.vo.InboundVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class InboundServiceImpl implements InboundService {

    @Autowired
    private InboundMapper inboundMapper;

    @Override
    public PageResult<InboundVO> queryInboundByPage(InboundQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        List<InboundVO> list = inboundMapper.selectInboundByCondition(queryDTO);
        PageInfo<InboundVO> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    /**
     * 统计报表
     * @return
     */
    @Override
    public List<ChartResult<Void>> countInBound() {
        return inboundMapper.countInBound();
    }

}
