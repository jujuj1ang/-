package com.resume.entity;

import lombok.Data;

@Data
public class Job {
    private Long id;             // 岗位ID
    private String jobName;      // 岗位名称（如：Java开发工程师）
    private String keywords;     // 岗位要求关键词（逗号分隔，如：Java,SpringBoot,MySQL）
    private String education;    // 学历要求（如：本科）
    private Integer minAge;      // 最小年龄要求
    private Integer maxAge;      // 最大年龄要求
    private String status;       // 岗位状态（0：未发布 1：已发布）
}