package com.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageResult;
import com.student.entity.SysOperationLog;
import com.student.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogService {

    private final OperationLogMapper operationLogMapper;

    public PageResult<SysOperationLog> getPage(int current, int size, String username, String module) {
        Page<SysOperationLog> page = new Page<>(current, size);
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysOperationLog::getUsername, username);
        }
        if (module != null && !module.isEmpty()) {
            wrapper.eq(SysOperationLog::getModule, module);
        }
        wrapper.orderByDesc(SysOperationLog::getCreateTime);
        page = operationLogMapper.selectPage(page, wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public long getTodayCount() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(SysOperationLog::getCreateTime, startOfDay);
        return operationLogMapper.selectCount(wrapper);
    }
}
