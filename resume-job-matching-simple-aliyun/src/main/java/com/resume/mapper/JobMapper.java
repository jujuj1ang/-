package com.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resume.entity.Job;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface JobMapper extends BaseMapper<Job> {
    //配置自动回写主键，无需手动查
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    @Insert("INSERT INTO job(job_name, keywords, education, min_age, max_age, status) " +
            "VALUES(#{jobName}, #{keywords}, #{education}, #{minAge}, #{maxAge}, #{status})")
    int insertJob(Job job);

    //查询所有已发布的岗位
    @Select("SELECT * FROM job WHERE status = 1")
    List<Job> list();

    //根据ID查询岗位
    @Select("SELECT * FROM job WHERE id = #{id}")
    Job getJobById(Long id);

    //删除岗位
    @Delete("delete from job where id = #{id};")
    void delJob(Long id);

    //修改岗位
    @Update("UPDATE job SET " +
            "job_name = #{jobName}, " +
            "keywords = #{keywords}, " +
            "education = #{education}, " +
            "min_age = #{minAge}, " +
            "max_age = #{maxAge}, " +
            "status = #{status} " +
            "WHERE id = #{id}")
    void updateJobById(Job job);
}