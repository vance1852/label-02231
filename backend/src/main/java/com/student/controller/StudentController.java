package com.student.controller;

import com.student.annotation.OperationLog;
import com.student.common.PageResult;
import com.student.common.Result;
import com.student.dto.StudentDTO;
import com.student.entity.Student;
import com.student.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public Result<PageResult<Student>> getPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) Long classId) {
        return Result.success(studentService.getPage(current, size, name, studentNo, classId));
    }

    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        return Result.success(studentService.getById(id));
    }

    @PostMapping
    @OperationLog(module = "学生管理", action = "新增学生")
    public Result<Void> create(@Valid @RequestBody StudentDTO dto) {
        studentService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    @OperationLog(module = "学生管理", action = "更新学生")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody StudentDTO dto) {
        studentService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @OperationLog(module = "学生管理", action = "删除学生")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.success();
    }
}
