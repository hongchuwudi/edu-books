package com.hongchu.controller.admin;

import com.hongchu.dto.UserAddDTO;
import com.hongchu.dto.UserQueryDTO;
import com.hongchu.entity.User;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/user")
@CrossOrigin
public class UserController {
    @Autowired
    private UserService userService;

    //  获取所有用户
    @GetMapping("/getAll")
    public Result<List<User>> getAll(){
        log.info("获取所有用户信息....");
        List<User> list = userService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult<User>> pageQuery(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            UserQueryDTO userQueryDTO) {
        log.info("分页查询用户信息, 参数: {}, {}, {}", page, pageSize, userQueryDTO);
        PageResult<User> pageResult = userService.pageQuery(page, pageSize, userQueryDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        log.info("根据ID查询用户信息, id: {}", id);
        User user = userService.getById(id);
        return Result.success(user);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        log.info("删除用户信息, id: {}", id);
        userService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping
    public Result<String> add(@RequestBody @Validated UserAddDTO userAddDTO) {
        log.info("新增用户, 参数: {}", userAddDTO);
        userService.add(userAddDTO);
        return Result.success("新增用户成功");
    }

    // 更新用户信息
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody User user) {
        log.info("更新用户信息, id: {}, 数据: {}", id, user);
        user.setId(id); // 确保ID一致
        userService.update(user);
        return Result.success("更新成功");
    }
}
