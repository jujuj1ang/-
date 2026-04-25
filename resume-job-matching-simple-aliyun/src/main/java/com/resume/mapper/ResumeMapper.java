package com.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resume.entity.Resume;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {
    @Insert("INSERT INTO resume(file_name,file_path,content,name,phone,age,education,skills,job_intention,upload_time) " +
            "VALUES(#{fileName},#{filePath},#{content},#{name},#{phone},#{age},#{education},#{skills},#{jobIntention},#{uploadTime})")
    int insert(Resume resume);

    @Select("SELECT * FROM resume WHERE id = #{id}")
    Resume getResumeById(Long id);

    @Delete("delete from resume where id=#{id};")
    void delResume(Long id);

    @Update("UPDATE resume SET " +
            "file_name = #{fileName}, " +
            "file_path = #{filePath}, " +
            "content = #{content}, " +
            "name = #{name}, " +
            "phone = #{phone}, " +
            "age = #{age}, " +
            "education = #{education}, " +
            "skills = #{skills}, " +
            "job_intention = #{jobIntention}, " +
            "upload_time = #{uploadTime} " +
            "WHERE id = #{id}")
    void updateResume(Resume resume);

    @Select("select * from resume;")
    List<Resume> getAllResumes();
}