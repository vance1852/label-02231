package com.student.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.BusinessException;
import com.student.common.PageResult;
import com.student.dto.UserDTO;
import com.student.entity.SysUser;
import com.student.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    public PageResult<SysUser> getPage(int current, int size, String username) {
        Page<SysUser> page = new Page<>(current, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysUser::getUsername, username);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        page = userMapper.selectPage(page, wrapper);
        // 清除密码
        page.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public void create(UserDTO dto) {
        if (existsByUsername(dto.getUsername(), null)) {
            throw new BusinessException("用户名已存在");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6 || dto.getPassword().length() > 20) {
            throw new BusinessException("密码长度需在6-20位之间");
        }
        SysUser user = BeanUtil.copyProperties(dto, SysUser.class);
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setStatus(1);
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        userMapper.insert(user);
        log.info("新增用户: {}", user.getUsername());
    }

    public void update(Long id, UserDTO dto) {
        SysUser existing = userMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        if (existsByUsername(dto.getUsername(), id)) {
            throw new BusinessException("用户名已存在");
        }
        // admin用户不能更改角色
        if ("admin".equals(existing.getUsername()) && dto.getRole() != null && !"ADMIN".equals(dto.getRole())) {
            throw new BusinessException("不能更改管理员账号的角色");
        }
        SysUser user = new SysUser();
        user.setId(id);
        user.setUsername(dto.getUsername());
        user.setNickname(dto.getNickname());
        // admin用户保持ADMIN角色
        if ("admin".equals(existing.getUsername())) {
            user.setRole("ADMIN");
        } else {
            user.setRole(dto.getRole());
        }
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            if (dto.getPassword().length() < 6 || dto.getPassword().length() > 20) {
                throw new BusinessException("密码长度需在6-20位之间");
            }
            user.setPassword(BCrypt.hashpw(dto.getPassword()));
        }
        userMapper.updateById(user);
        log.info("更新用户: {}", user.getUsername());
    }

    public void delete(Long id) {
        SysUser existing = userMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(existing.getUsername())) {
            throw new BusinessException("不能删除管理员账号");
        }
        userMapper.deleteById(id);
        log.info("删除用户: {}", existing.getUsername());
    }

    public void updateStatus(Long id, Integer status) {
        SysUser existing = userMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(existing.getUsername())) {
            throw new BusinessException("不能禁用管理员账号");
        }
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("更新用户状态: {} -> {}", existing.getUsername(), status);
    }

    private boolean existsByUsername(String username, Long excludeId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username);
        if (excludeId != null) {
            wrapper.ne(SysUser::getId, excludeId);
        }
        return userMapper.selectCount(wrapper) > 0;
    }
}
