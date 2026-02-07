package com.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ClassMapper extends BaseMapper<ClassInfo> {
    
    @Update("UPDATE class_info SET student_count = (SELECT COUNT(*) FROM student WHERE class_id = #{classId}) WHERE id = #{classId}")
    void updateStudentCount(Long classId);
}
