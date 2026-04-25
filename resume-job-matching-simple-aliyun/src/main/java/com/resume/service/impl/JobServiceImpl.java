package com.resume.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.resume.entity.Job;
import com.resume.mapper.JobMapper;
import com.resume.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobServiceImpl extends ServiceImpl<JobMapper, Job> implements JobService {

    @Autowired
    private JobMapper jobMapper;

    public Long insertJob(Job job) {
        jobMapper.insertJob(job);
        return job.getId();
    }

    public Long delJob(Long id) {
        jobMapper.delJob(id);
        return id;
    }

    public Job getJobById(Long id) {
        return jobMapper.getJobById(id);
    }

    public List<Job> getAllJobs() {
        List<Job> jobs = jobMapper.list();
        return jobs;
    }

    public Long updateJob(Job job) {
        jobMapper.updateJobById(job);
        return job.getId();
    }

}