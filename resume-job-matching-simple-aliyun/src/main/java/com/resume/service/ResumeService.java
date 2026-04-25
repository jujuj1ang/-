package com.resume.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.resume.entity.Resume;

import java.util.List;

public interface ResumeService extends IService<Resume> {
    Resume getResumeById(Long id);
    Long updateResume(Resume resume);
    Long delResume(Long id);
    List<Resume> getAllResumes();
}
