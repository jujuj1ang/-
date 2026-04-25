package com.resume.entity;

import lombok.Data;

@Data
public class MatchResult {
    private Long resumeId;       // 简历ID
    private Long jobId;          // 岗位ID
    private String resumeName;   // 求职者姓名
    private String jobName;      // 岗位名称
    private Integer matchScore;  // 匹配度（0-100）
    private String matchReason;  // 匹配原因（如：技能匹配度80%，学历符合）
}