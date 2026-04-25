package com.resume.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resume.entity.Job;
import com.resume.entity.Resume;
import com.resume.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    // 删除简历接口
    @DeleteMapping("/delete")
    public String delResume(Long id) {
        try {
            if (resumeService.getResumeById(id)!=null){
                Long resumeId = resumeService.delResume(id);
                return "简历删除成功，ID：" + resumeId;
            }
            return "查询不到简历信息";
        } catch (Exception e) {
            return "简历删除失败：" + e.getMessage();
        }
    }

    @PutMapping("/update")
    public String updateJob(@RequestBody Resume resume) {
        try {
            Resume resume1 = resumeService.getResumeById(resume.getId());
            if (resume1 == null) {
                return "更新失败：岗位ID不存在！";
            }
            // 修改传入的非空字段，未修改的保留数据库原有值
            if (resume.getName() != null && !resume.getName().isEmpty()) {
                resume1.setName(resume.getName()); // 改姓名
            }if (resume.getPhone() != null && !resume.getPhone().isEmpty()) {
                resume1.setPhone(resume.getPhone()); // 改电话
            }if (resume.getAge() != null) {
                resume1.setAge(resume.getAge()); // 改年龄
            }if (resume.getEducation() != null && !resume.getEducation().isEmpty()) {
                resume1.setEducation(resume.getEducation()); // 改学历
            }if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
                resume1.setSkills(resume.getSkills()); // 改技能
            }if (resume.getJobIntention() != null && !resume.getJobIntention().isEmpty()) {
                resume1.setJobIntention(resume.getJobIntention()); // 改求职意向
            }
            Long resumeId = resumeService.updateResume(resume1);
            return "岗位修改成功，ID：" + resumeId;
        } catch (Exception e) {
            return "修改失败：" + e.getMessage();
        }
    }
    // 查询简历接口
    @GetMapping("/{id}")
    public Resume getResume(@PathVariable Long id) {
        Resume resume = resumeService.getResumeById(id);
//        resume.setContent(null);
        return resume;
    }

    // 查询所有简历
    @GetMapping("/list")
    public IPage<Resume> listResumes(@RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "5") Integer pageSize) {
        // 1. 用前端传的pageNum、pageSize创建分页对象
        Page<Resume> page = new Page<>(pageNum, pageSize);
        // 2. 空条件查询所有，分页
        return resumeService.page(page, new QueryWrapper<>());
    }
/*    @GetMapping("/list")
    public Object listJobs() {
        try {
            List<Resume> resumeList = resumeService.getAllResumes();
            if (resumeList.isEmpty()) {
                return "暂无已有的简历";
            }
            return resumeList;
        } catch (Exception e) {
            return "查询失败：" + e.getMessage();
        }
    }*/
}