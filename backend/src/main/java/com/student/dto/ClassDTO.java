package com.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClassDTO {
    private Long id;
    
    @NotBlank(message = "班级名称不能为空")
    @Size(max = 50, message = "班级名称长度不能超过50")
    private String className;
    
    @Size(max = 20, message = "年级长度不能超过20")
    private String grade;
    
    @Size(max = 50, message = "班主任姓名长度不能超过50")
    private String teacher;
}
