package com.resume.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.resume.entity.Resume;
import com.resume.mapper.ResumeMapper;
import com.resume.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper,Resume> implements ResumeService {

    @Autowired
    private ResumeMapper resumeMapper;

    public Resume getResumeById(Long id) {
        return resumeMapper.getResumeById(id);
    }

    public Long updateResume(Resume resume) {
        resumeMapper.updateResume(resume);
        return resume.getId();
    }

    public Long delResume(Long id) {
        resumeMapper.delResume(id);
        return id;
    }

    @Override
    public List<Resume> getAllResumes() {
        List<Resume> resumeList = resumeMapper.getAllResumes();
        return resumeList;
    }
}