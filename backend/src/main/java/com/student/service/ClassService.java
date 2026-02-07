package com.student.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.BusinessException;
import com.student.common.PageResult;
import com.student.dto.ClassDTO;
import com.student.entity.ClassInfo;
import com.student.entity.Student;
import com.student.mapper.ClassMapper;
import com.student.mapper.StudentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClassService {

    private final ClassMapper classMapper;
    private final StudentMapper studentMapper;

    public PageResult<ClassInfo> getPage(int current, int size, String className) {
        Page<ClassInfo> page = new Page<>(current, size);
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<>();
        if (className != null && !className.isEmpty()) {
            wrapper.like(ClassInfo::getClassName, className);
        }
        wrapper.orderByDesc(ClassInfo::getCreateTime);
        page = classMapper.selectPage(page, wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public List<ClassInfo> getAll() {
        return classMapper.selectList(new LambdaQueryWrapper<ClassInfo>().orderByAsc(ClassInfo::getClassName));
    }

    public void create(ClassDTO dto) {
        if (existsByName(dto.getClassName(), null)) {
            throw new BusinessException("班级名称已存在");
        }
        ClassInfo classInfo = BeanUtil.copyProperties(dto, ClassInfo.class);
        classInfo.setStudentCount(0);
        classMapper.insert(classInfo);
        log.info("新增班级: {}", classInfo.getClassName());
    }

    public void update(Long id, ClassDTO dto) {
        ClassInfo existing = classMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("班级不存在");
        }
        if (existsByName(dto.getClassName(), id)) {
            throw new BusinessException("班级名称已存在");
        }
        ClassInfo classInfo = BeanUtil.copyProperties(dto, ClassInfo.class);
        classInfo.setId(id);
        classMapper.updateById(classInfo);
        log.info("更新班级: {}", classInfo.getClassName());
    }

    public void delete(Long id) {
        ClassInfo existing = classMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("班级不存在");
        }
        // 检查是否有学生
        long count = studentMapper.selectCount(new LambdaQueryWrapper<Student>().eq(Student::getClassId, id));
        if (count > 0) {
            throw new BusinessException("该班级下还有学生，无法删除");
        }
        classMapper.deleteById(id);
        log.info("删除班级: {}", existing.getClassName());
    }

    private boolean existsByName(String className, Long excludeId) {
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<ClassInfo>()
                .eq(ClassInfo::getClassName, className);
        if (excludeId != null) {
            wrapper.ne(ClassInfo::getId, excludeId);
        }
        return classMapper.selectCount(wrapper) > 0;
    }
}
