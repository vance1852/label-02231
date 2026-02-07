package com.student.controller;

import com.student.common.PageResult;
import com.student.common.Result;
import com.student.entity.SysOperationLog;
import com.student.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @GetMapping
    public Result<PageResult<SysOperationLog>> getPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String module) {
        return Result.success(logService.getPage(current, size, username, module));
    }

    @GetMapping("/today-count")
    public Result<Long> getTodayCount() {
        return Result.success(logService.getTodayCount());
    }
}
