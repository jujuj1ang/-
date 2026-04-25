package com.resume.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.util.Date;

@Data
public class Resume {
    private Long id;
    private String fileName;     // 文件名
    private String filePath;     // 文件路径
    @JsonIgnore//返回 JSON 时会自动忽略该属性
    private String content;      // OCR识别出来的全部文字
    private String name;         // 姓名
    private String phone;        // 电话
    private Integer age;         // 年龄
    private String education;    // 学历
    private String skills;       // 技能（Java、SpringBoot等）
    private String jobIntention; // 求职意向
    private Date uploadTime;     // 上传时间
}