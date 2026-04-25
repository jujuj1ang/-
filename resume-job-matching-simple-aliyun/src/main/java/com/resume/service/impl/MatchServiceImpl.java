package com.resume.service.impl;

import com.resume.entity.Job;
import com.resume.entity.MatchResult;
import com.resume.entity.Resume;
import com.resume.mapper.JobMapper;
import com.resume.mapper.ResumeMapper;
import com.resume.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MatchServiceImpl implements MatchService {

    @Autowired
    private ResumeMapper resumeMapper;

    @Autowired
    private JobMapper jobMapper;

    /**
     * 核心：根据简历ID匹配所有合适的岗位
     *
     * @param resumeId 简历ID
     * @return 匹配结果列表（按匹配度降序）
     */
    public List<MatchResult> matchJobByResumeId(Long resumeId) {
        // 1. 查询简历信息
        Resume resume = resumeMapper.getResumeById(resumeId);
        if (resume == null) {
            throw new RuntimeException("简历ID不存在：" + resumeId);
        }
        // 2. 查询所有已发布的岗位
        List<Job> jobList = jobMapper.list();
        if (jobList.isEmpty()) {
            throw new RuntimeException("暂无已发布的岗位");
        }
        // 3. 逐个岗位匹配
        List<MatchResult> matchResults = new ArrayList<>();
        for (Job job : jobList) {
            MatchResult result = new MatchResult();
            result.setResumeId(resumeId);
            result.setJobId(job.getId());
            result.setResumeName(resume.getName());
            result.setJobName(job.getJobName());

            // 4. 计算匹配度（核心逻辑）
            calculateMatchScore(resume, job, result);

            // 5. 只保留匹配度≥60的结果（可调整阈值）
            if (result.getMatchScore() >= 60) {
                matchResults.add(result);
            }
        }
        // 6. 按匹配度降序排序
        matchResults.sort((a, b) -> b.getMatchScore() - a.getMatchScore());
        return matchResults;
    }

    /**
     * 匹配度计算规则
     * 技能匹配：0-60 分（核心权重）
     * 学历匹配：0-20 分（学历一致得 20 分）
     * 年龄匹配：0-10 分（年龄在区间内得 10 分）
     * 求职意向匹配：0-10 分（重合10分）
     * 总分≥60 分才视为有效匹配（可自行调整阈值）
     */
    private void calculateMatchScore(Resume resume, Job job, MatchResult result) {
        int totalScore = 0;
        StringBuilder reason = new StringBuilder();

        // ========== 1. 技能匹配（权重60分） ==========
        int skillScore = calculateSkillMatchScore(resume.getSkills(), job.getKeywords());
        totalScore += skillScore;
        reason.append("技能匹配度：").append(skillScore).append("分；");

/*      废版，学历超过反而不会得分
        // ========== 2. 学历匹配（权重20分） ==========
        int eduScore = 0;
        if (resume.getEducation() != null && job.getEducation() != null) {
            if (resume.getEducation().equals(job.getEducation())) {
                eduScore = 20;
                reason.append("学历符合要求；");
            } else {
                reason.append("学历不符合（要求：").append(job.getEducation()).append("，实际：").append(resume.getEducation()).append("）；");
            }
        }
        totalScore += eduScore;
*/
        // ========== 2. 学历匹配（权重20分） ==========
        int eduScore = 0;
        if (resume.getEducation() != null && job.getEducation() != null) {
            // 🔥 新增：学历优先级映射（数字越大，学历越高）
            java.util.Map<String, Integer> eduLevelMap = new java.util.HashMap<>();
            eduLevelMap.put("大专", 1);
            eduLevelMap.put("本科", 2);
            eduLevelMap.put("硕士", 3);   // 研究生（硕士）
            eduLevelMap.put("研究生", 3); // 兼容“研究生”写法
            eduLevelMap.put("博士", 4);

            // 获取简历和岗位的学历等级
            Integer resumeEduLevel = eduLevelMap.get(resume.getEducation());
            Integer jobEduLevel = eduLevelMap.get(job.getEducation());

            // 判定规则：简历学历等级 ≥ 岗位要求 → 符合
            if (resumeEduLevel != null && jobEduLevel != null && resumeEduLevel >= jobEduLevel) {
                eduScore = 20;
                reason.append("学历符合要求（").append(resume.getEducation()).append("≥").append(job.getEducation()).append("）；");
            } else {
                reason.append("学历不符合（要求：").append(job.getEducation()).append("，实际：").append(resume.getEducation()).append("）；");
            }
        }
        totalScore += eduScore;

        // ========== 3. 年龄匹配（权重10分） ==========
        int ageScore = 0;
        if (resume.getAge() != null && job.getMinAge() != null && job.getMaxAge() != null) {
            if (resume.getAge() >= job.getMinAge() && resume.getAge() <= job.getMaxAge()) {
                ageScore = 10;
                reason.append("年龄符合要求；");
            } else {
                reason.append("年龄不符合（要求：").append(job.getMinAge()).append("-").append(job.getMaxAge()).append("岁，实际：").append(resume.getAge()).append("岁）；");
            }
        }
        totalScore += ageScore;

        // ========== 4. 求职意向匹配（权重10分） ==========
        int intentionScore = 0;
        if (resume.getJobIntention() != null && job.getJobName() != null) {
            // 拆分关键词（按常见分隔符拆分：逗号、顿号、空格、斜杠）
            String[] intentionKeywords = resume.getJobIntention().split("[,， /]");
            String[] jobNameKeywords = job.getJobName().split("[,， /]");

            // 计算重合关键词数量
            Set<String> intentionSet = new HashSet<>(Arrays.asList(intentionKeywords));
            Set<String> jobNameSet = new HashSet<>(Arrays.asList(jobNameKeywords));
            intentionSet.retainAll(jobNameSet); // 取交集
            int matchCount = intentionSet.size();

            // 计算得分（有重合就拿满分，无重合得0分；也可按比例分，根据需求调整）
            if (matchCount > 0) {
                intentionScore = 10; // 权重10分
                reason.append("求职意向匹配（重合关键词：").append(String.join("、", intentionSet)).append("）；");
            } else {
                reason.append("求职意向不匹配（意向：").append(resume.getJobIntention()).append("，岗位：").append(job.getJobName()).append("）；");
            }
        } else {
            reason.append("求职意向/岗位名称为空，跳过匹配；");
        }
        totalScore += intentionScore;
        // 赋值结果
        result.setMatchScore(totalScore);
        result.setMatchReason(reason.toString());
    }

    /**
     * 核心：计算技能匹配度（0-60分）
     * 逻辑：简历技能 ∩ 岗位关键词的数量 / 岗位关键词总数 * 60
     */
    private int calculateSkillMatchScore(String resumeSkills, String jobKeywords) {
        // 空值处理
        if (resumeSkills == null || resumeSkills.isEmpty() || resumeSkills.equals("无")) {
            return 0;
        }
        if (jobKeywords == null || jobKeywords.isEmpty()) {
            return 60; // 岗位无关键词要求，默认满分
        }

        // 拆分关键词
        List<String> resumeSkillList = Arrays.asList(resumeSkills.split(","));
        List<String> jobKeywordList = Arrays.asList(jobKeywords.split(","));

        // 计算重合数量
        long matchCount = resumeSkillList.stream()
                .filter(jobKeywordList::contains)
                .count();

        // 计算得分（保留整数）
        return (int) (matchCount * 60.0 / jobKeywordList.size());
    }
}