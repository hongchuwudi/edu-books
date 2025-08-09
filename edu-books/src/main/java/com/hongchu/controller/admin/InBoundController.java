package com.hongchu.controller.admin;

import com.hongchu.dto.InboundQueryDTO;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.InboundService;
import com.hongchu.vo.InboundVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

//  入库表
@RestController
@RequestMapping("/admin/inbound")
@Slf4j
@CrossOrigin
public class InBoundController {
    @Autowired
    private InboundService inboundService;

    /**
     * 范围条件查询入库信息
     * @param queryDTO
     * @return
     */
    @PostMapping("/page")
    public Result<PageResult<InboundVO>> queryInboundByPage(@RequestBody InboundQueryDTO queryDTO) {
        log.info("入库记录分页查询: {}", queryDTO);
        PageResult<InboundVO> pageResult = inboundService.queryInboundByPage(queryDTO);
        return Result.success(pageResult);
    }


}


