package com.hongchu.controller.admin;

import com.hongchu.dto.PublisherAddDTO;
import com.hongchu.dto.PublisherQueryDTO;
import com.hongchu.dto.PublisherUpdateDTO;
import com.hongchu.entity.Publisher;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.PublisherService;
import com.hongchu.vo.PublisherDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("AdminPublishController")
@RequestMapping("/admin/publisher")
@Slf4j
@CrossOrigin
public class PublisherController {
    @Autowired private PublisherService publisherService;

    //  出版社新增
    @PostMapping("/add")
    public Result<Object> register(@RequestBody PublisherAddDTO publisherAddDTO){
        log.info("新增请求:{}",publisherAddDTO);
        publisherService.add(publisherAddDTO);
        return Result.success();
    }

    /**
     * 根据ID获取出版社详情
     * @param id 出版社ID
     * @return 出版社详细信息
     */
    @GetMapping("/detail/{id}")
    public Result<PublisherDetailVO> getById(@PathVariable Long id) {
        log.info("根据ID查询出版社请求，ID：{}", id);
        PublisherDetailVO publisher = publisherService.getById(id);
        return Result.success(publisher);
    }

    /**
     * 分页条件查询出版社列表
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result<PageResult<Publisher>> queryPublishers(PublisherQueryDTO queryDTO) {
        log.info("分页查询出版社列表，参数：{}", queryDTO);
        PageResult<Publisher> pageResult = publisherService.queryPublishers(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询所有出版社列表
     * @return 返回成功-所有出版社列表
     */
    @GetMapping("/listAll")
    public Result<PageResult<Publisher>> listAll() {
        log.info("分页查询所有出版社列表");
        PageResult<Publisher> pageResult = publisherService.listAll();
        return Result.success(pageResult);
    }
    /**
     * 更新出版社信息
     * @param updateDTO 更新信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<Object> updatePublisher(@RequestBody PublisherUpdateDTO updateDTO) {
        log.info("更新出版社信息请求：{}", updateDTO);
        publisherService.updatePublisher(updateDTO);
        return Result.success();
    }

    /**
     * 删除出版社
     * @param pubId 出版社id
     * @return 返回成功success
     */
    @DeleteMapping("/delete")
    public Result<Object> deleteById(Long pubId){
        log.info("删除出版社：{}", pubId);
        publisherService.deleteByID(pubId);
        return Result.success();
    }

    /**
     * 统计出版社数量
     * @return 返回成功success
     */
    @GetMapping("/total")
    public Result<Object> total(){
        log.info("统计出版社数量...");
        return Result.success(publisherService.total());
    }
}
