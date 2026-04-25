package com.resume.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resume.entity.Job;
import com.resume.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/job")
public class JobController {

    @Autowired
    private JobService jobService;

    // 新增岗位接口
    @PostMapping("/add")
    public String addJob(@RequestBody Job job) {
        try {
            Long jobId = jobService.insertJob(job);
            return "岗位新增成功，ID：" + jobId;
        } catch (Exception e) {
            return "新增失败：" + e.getMessage();
        }
    }

    // 删除岗位
    @DeleteMapping("/delete")
    public String delJob(Long id) {
        try {
            if (jobService.getJobById(id) != null) {
                Long jobId = jobService.delJob(id);
                return "岗位删除成功，ID：" + jobId;
            }
            return "没有这个岗位";
        } catch (Exception e) {
            return "岗位删除失败：" + e.getMessage();
        }
    }

    //修改岗位
    @PutMapping("/update")
    public String updateJob(@RequestBody Job job) {
        try {
            Job job1 = jobService.getJobById(job.getId());
            if (job1 == null) {
                return "更新失败：岗位不存在！";
            }
            // 修改传入的非空字段，未修改的保留数据库原有值
            if (job.getJobName() != null && !job.getJobName().isEmpty()) {
                job1.setJobName(job.getJobName()); // 改岗位名称
            }
            if (job.getKeywords() != null && !job.getKeywords().isEmpty()) {
                job1.setKeywords(job.getKeywords()); // 改关键词
            }
            if (job.getEducation() != null && !job.getEducation().isEmpty()) {
                job1.setEducation(job.getEducation()); // 改学历
            }
            if (job.getMinAge() != null) {
                job1.setMinAge(job.getMinAge()); // 改最小年龄
            }
            if (job.getMaxAge() != null) {
                job1.setMaxAge(job.getMaxAge()); // 改最大年龄
            }
            if (job.getStatus() != null && !job.getStatus().isEmpty()) {
                job1.setStatus(job.getStatus()); // 改状态
            }
            Long jobId = jobService.updateJob(job1);
            return "岗位修改成功，ID：" + jobId;
        } catch (Exception e) {
            return "修改失败：" + e.getMessage();
        }
    }

    // 查询所有岗位
    @GetMapping("/list")
    public IPage<Job> listJobs(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "5") Integer pageSize) {
        // 1. 用前端传的pageNum、pageSize创建分页对象
        Page<Job> page = new Page<>(pageNum, pageSize);
        // 2. 空条件查询所有，分页
        return jobService.page(page, new QueryWrapper<>());
    }
/*    @GetMapping("/list")
    public Object listJobs(@RequestParam(value = "id", required = false) Long id) {
        try {
            // 判断是否传了ID
            if (id != null) {
                // 传ID：查询单个岗位
                Job job = jobService.getJobById(id);
                if (job == null) {
                    return "查询失败：岗位不存在！";
                }
                return job; // 返回单个岗位详情
            } else {
                // 不传ID：查询所有已发布的岗位
                List<Job> jobList = jobService.getAllJobs();
                if (jobList.isEmpty()) {
                    return "暂无已发布的岗位";
                }
                return jobList; // 返回岗位列表
            }
        } catch (Exception e) {
            return "查询失败：" + e.getMessage();
        }
    }*/
}