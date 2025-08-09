package com.hongchu.mapper;

import com.hongchu.dto.InboundQueryDTO;
import com.hongchu.result.ChartResult;
import com.hongchu.vo.InboundVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;


@Mapper
public interface InboundMapper {
//    @Select("select * from edu_books.inbound")
    List<InboundVO> selectInboundByCondition(InboundQueryDTO queryDTO);

    List<ChartResult<Void>> countInBound();


}