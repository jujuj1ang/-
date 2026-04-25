package com.resume.controller;

import com.resume.entity.MatchResult;
import com.resume.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MatchController {

    @Autowired
    private MatchService matchService;

    /**
     * 简历匹配岗位接口
     * @param resumeId 简历ID（从数据库resume表查id）
     */
    @GetMapping("/resume/matchJob")
    public Object matchJob(@RequestParam("id") Long resumeId) {
        try {
            List<MatchResult> matchResults = matchService.matchJobByResumeId(resumeId);
            if (matchResults.isEmpty()) {
                return "暂无匹配度≥60的岗位";
            }
            return matchResults;
        } catch (RuntimeException e) {
            return "匹配失败：" + e.getMessage();
        }
    }
}