package com.student.controller;

import com.student.annotation.OperationLog;
import com.student.common.PageResult;
import com.student.common.Result;
import com.student.dto.ClassDTO;
import com.student.entity.ClassInfo;
import com.student.service.ClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassService classService;

    @GetMapping
    public Result<PageResult<ClassInfo>> getPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String className) {
        return Result.success(classService.getPage(current, size, className));
    }

    @GetMapping("/all")
    public Result<List<ClassInfo>> getAll() {
        return Result.success(classService.getAll());
    }

    @PostMapping
    @OperationLog(module = "班级管理", action = "新增班级")
    public Result<Void> create(@Valid @RequestBody ClassDTO dto) {
        classService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    @OperationLog(module = "班级管理", action = "更新班级")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ClassDTO dto) {
        classService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @OperationLog(module = "班级管理", action = "删除班级")
    public Result<Void> delete(@PathVariable Long id) {
        classService.delete(id);
        return Result.success();
    }
}
