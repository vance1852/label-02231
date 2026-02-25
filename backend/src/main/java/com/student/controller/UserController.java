package com.student.controller;

import com.student.annotation.OperationLog;
import com.student.common.BusinessException;
import com.student.common.PageResult;
import com.student.common.Result;
import com.student.dto.UserDTO;
import com.student.entity.SysUser;
import com.student.service.UserService;
import com.student.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private void checkAdmin() {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(403, "无权限操作，仅管理员可访问");
        }
    }

    @GetMapping
    public Result<PageResult<SysUser>> getPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username) {
        checkAdmin();
        return Result.success(userService.getPage(current, size, username));
    }

    @PostMapping
    @OperationLog(module = "用户管理", action = "新增用户")
    public Result<Void> create(@Valid @RequestBody UserDTO dto) {
        checkAdmin();
        userService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    @OperationLog(module = "用户管理", action = "更新用户")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserDTO dto) {
        checkAdmin();
        userService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @OperationLog(module = "用户管理", action = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        checkAdmin();
        userService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @OperationLog(module = "用户管理", action = "修改用户状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        checkAdmin();
        userService.updateStatus(id, status);
        return Result.success();
    }
}
