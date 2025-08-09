package com.hongchu.service;

import com.hongchu.dto.InboundQueryDTO;
import com.hongchu.result.ChartResult;
import com.hongchu.result.PageResult;
import com.hongchu.vo.InboundVO;

import java.util.List;

public interface InboundService {
    PageResult<InboundVO> queryInboundByPage(InboundQueryDTO queryDTO);

    List<ChartResult<Void>> countInBound();
}
