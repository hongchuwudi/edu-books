package com.hongchu.controller.admin;

import com.hongchu.dto.IssueStatusDTO;
import com.hongchu.result.ChartResult;
import com.hongchu.result.Result;
import com.hongchu.service.BookService;
import com.hongchu.service.InboundService;
import com.hongchu.vo.BookStatisticsVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/admin/chart")
@Slf4j
@CrossOrigin
public class ChartController {
    @Autowired
    private InboundService inboundService;
    @Autowired
    private BookService bookService;
    @GetMapping("/inbound")
    public Result<List<ChartResult<Void>>> countInBound() {
        log.info("获取库存统计....");
        List<ChartResult<Void>> listCount= inboundService.countInBound();
        return Result.success(listCount);
    }

    @GetMapping("/statistics")
    public Result<List<BookStatisticsVO>> getTextbookStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) Long bookId) {

        log.info("获取教材统计, 参数: startDate={}, endDate={}, bookId={}", startDate, endDate, bookId);
        List<BookStatisticsVO> statistics = bookService.getTextbookStatistics(startDate, endDate, bookId);
        return Result.success(statistics);
    }
}
