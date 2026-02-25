package com.student.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.BusinessException;
import com.student.common.PageResult;
import com.student.dto.StudentDTO;
import com.student.entity.Student;
import com.student.mapper.ClassMapper;
import com.student.mapper.StudentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentMapper studentMapper;
    private final ClassMapper classMapper;

    public PageResult<Student> getPage(int current, int size, String name, String studentNo, Long classId) {
        Page<Student> page = new Page<>(current, size);
        IPage<Student> result = studentMapper.selectPageWithClass(page, name, studentNo, classId);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public Student getById(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        return student;
    }

    @Transactional
    public void create(StudentDTO dto) {
        if (existsByStudentNo(dto.getStudentNo(), null)) {
            throw new BusinessException("学号已存在");
        }
        Student student = BeanUtil.copyProperties(dto, Student.class);
        if (student.getStatus() == null) {
            student.setStatus(1);
        }
        studentMapper.insert(student);
        
        if (student.getClassId() != null) {
            classMapper.updateStudentCount(student.getClassId());
        }
        log.info("新增学生: {}", student.getName());
    }

    @Transactional
    public void update(Long id, StudentDTO dto) {
        Student existing = getById(id);
        if (existsByStudentNo(dto.getStudentNo(), id)) {
            throw new BusinessException("学号已存在");
        }
        
        Long oldClassId = existing.getClassId();
        Student student = BeanUtil.copyProperties(dto, Student.class);
        student.setId(id);
        studentMapper.updateById(student);
        
        // 更新班级学生人数
        if (oldClassId != null) {
            classMapper.updateStudentCount(oldClassId);
        }
        if (dto.getClassId() != null && !dto.getClassId().equals(oldClassId)) {
            classMapper.updateStudentCount(dto.getClassId());
        }
        log.info("更新学生: {}", student.getName());
    }

    @Transactional
    public void delete(Long id) {
        Student student = getById(id);
        studentMapper.deleteById(id);
        
        if (student.getClassId() != null) {
            classMapper.updateStudentCount(student.getClassId());
        }
        log.info("删除学生: {}", student.getName());
    }

    private boolean existsByStudentNo(String studentNo, Long excludeId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, studentNo);
        if (excludeId != null) {
            wrapper.ne(Student::getId, excludeId);
        }
        return studentMapper.selectCount(wrapper) > 0;
    }
}
