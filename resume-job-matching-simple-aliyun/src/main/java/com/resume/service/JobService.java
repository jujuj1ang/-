package com.resume.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.resume.entity.Job;

import java.util.List;

public interface JobService extends IService<Job> {
    Long insertJob(Job job);

    Long delJob(Long id);

    Job getJobById(Long id);

    Long updateJob(Job job1);

    List<Job> getAllJobs();
}
