package com.resume.service.impl;

import com.aliyun.ocr_api20210707.Client;
import com.aliyun.ocr_api20210707.models.RecognizeAdvancedRequest;
import com.aliyun.ocr_api20210707.models.RecognizeAdvancedResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.resume.entity.Resume;
import com.resume.mapper.ResumeMapper;
import com.resume.service.OcrService;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OcrServiceImpl implements OcrService {

    @Value("${aliyun.ocr.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.ocr.access-key-secret}")
    private String accessKeySecret;

    @Autowired
    private ResumeMapper resumeMapper;

    @Value("${custom.upload.path:D:/AA/upload/}")
    private String uploadPath;

    @SneakyThrows
    public Object recognizeResume(MultipartFile file) {
        Client client = createClient();
        RecognizeAdvancedRequest request = new RecognizeAdvancedRequest();
        RuntimeOptions runtime = new RuntimeOptions();
        try {
            request.setBody(file.getInputStream());
            RecognizeAdvancedResponse resp = client.recognizeAdvancedWithOptions(request, runtime);
            String data = resp.getBody().getData();
            Resume resume = saveResume(file, data);
            return resume;
//            return result + "\n\n识别内容：\n" + data;
        } catch (TeaException error) {
            throw new RuntimeException("OCR失败：" + error.getMessage());
//            return "OCR失败：" + error.getMessage();
        } catch (Exception e) {
            throw new RuntimeException("异常：" + e.getMessage());
//            return "异常：" + e.getMessage();
        }
    }

    private Client createClient() throws Exception {
        Config config = new Config().setAccessKeyId(accessKeyId).setAccessKeySecret(accessKeySecret);
        config.endpoint = "ocr-api.cn-hangzhou.aliyuncs.com";
        return new Client(config);
    }

    // 从OCR纯文本 → 提取字段 → 存库（修复超长问题）
    public Resume saveResume(MultipartFile file, String ocrText) {
        try {
            // 1. 保存文件
            String fileName = file.getOriginalFilename();
            File dir = new File(uploadPath);
            if (!dir.exists()) dir.mkdirs();
            File dest = new File(uploadPath, fileName);
            file.transferTo(dest);

            // 2. 构建简历对象
            Resume resume = new Resume();
            resume.setFileName(fileName);
            resume.setFilePath(dest.getAbsolutePath());
            resume.setContent(ocrText);
            resume.setUploadTime(new Date());

            // 3. 自动提取信息
            resume.setName(extractName(ocrText));
            resume.setPhone(extractPhone(ocrText));
            resume.setAge(extractAge(ocrText));
            resume.setEducation(extractEducation(ocrText));
            resume.setSkills(extractSkills(ocrText));
            resume.setJobIntention(extractJob(ocrText));

            // 4. 字段长度限制（核心：防止数据库超长）
            resume.setName(limitLength(resume.getName(), 255));
            resume.setPhone(limitLength(resume.getPhone(), 50));
            resume.setEducation(limitLength(resume.getEducation(), 50));
            resume.setSkills(limitLength(resume.getSkills(), 1000));
            resume.setJobIntention(limitLength(resume.getJobIntention(), 500));
            resume.setFilePath(limitLength(resume.getFilePath(), 1000));

            // 5. 存数据库
            resumeMapper.insert(resume);
            return resume;
//            return "上传并识别成功：姓名：" + resume.getName() + "    | 电话：" + resume.getPhone() + "    | 学历：" + resume.getEducation() + "    | 技能：" + resume.getSkills() + "    | 求职意向：" + resume.getJobIntention();

        } catch (IOException e) {
            throw new RuntimeException("文件保存失败：" + e.getMessage());
//            return "文件保存失败：" + e.getMessage();
        } catch (Exception e) {
            throw new RuntimeException("入库失败：" + e.getMessage());
//            return "入库失败：" + e.getMessage();
        }
    }

    // 提取姓名
    private String extractName(String text) {
        // 正则含义：
        // \\s* → 任意空格
        // 姓名[:：]? → 姓名：/姓名: /姓名
        // ([\\u4e00-\\u9fa5]{2,4}) → 2-4个中文字符（姓名常规长度）
        Pattern p = Pattern.compile("姓名[:：]?\\s*([\\u4e00-\\u9fa5]{2,4})");
        Matcher m = p.matcher(text);
        if (m.find()) {
            return m.group(1).trim();
        }
        return "未知";
    }

    // 提取手机号
    private String extractPhone(String text) {
        // 只匹配11位手机号，且前后非数字（避免138123456789被截成13812345678）
        Pattern p = Pattern.compile("(?<!\\d)1[3-9]\\d{9}(?!\\d)");
        Matcher m = p.matcher(text);
        return m.find() ? m.group(0) : "未知";
    }

    // 提取年龄
    private Integer extractAge(String text) {
        Pattern p = Pattern.compile("年龄[:：]?\\s*(\\d{1,2})");
        Matcher m = p.matcher(text);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }

        // 从出生日期计算
        Pattern birthP = Pattern.compile("(19\\d{2}|20\\d{2})[-/.]");
        Matcher birthM = birthP.matcher(text);
        if (birthM.find()) {
            int year = Integer.parseInt(birthM.group(1));
            return 2026 - year;
        }
        return null;
    }

    // 提取学历
    private String extractEducation(String text) {
        String[] edus = {"本科", "专科", "硕士", "博士", "高中", "中专", "大专"};
        for (String edu : edus) {
            // 学历：本科 格式
            if (text.contains("学历：" + edu)) {
                return edu;
            }
        }
        return "未知";
    }

    // 提取技能
    private String extractSkills(String text) {
        StringBuilder sb = new StringBuilder();
        String[] skills = {"Java", "SpringBoot", "Spring", "MyBatis", "MySql", "Redis", "Vue", "Linux", "Git", "Maven", "Docker", "Python"};
        for (String s : skills) {
            if (text.contains(s)) sb.append(s).append(",");
        }
        return sb.length() > 0 ? sb.deleteCharAt(sb.length() - 1).toString() : "无";
    }

    // 提取求职意向（过滤JSON冗余）
    private String extractJob(String text) {
        // (求职意向|应聘职位|意向岗位)[:：]? → 关键词
        // \\s* → 任意空格
        // ([\\u4e00-\\u9fa5a-zA-Z0-9\\-\\s]{2,50}) → 只匹配中文/字母/数字/横线/空格（2-50字符）
        Pattern p = Pattern.compile("(求职意向|应聘职位|意向岗位)[:：]?\\s*([\\u4e00-\\u9fa5a-zA-Z0-9\\-\\s]{2,50})");
        Matcher m = p.matcher(text);
        if (m.find()) {
            String job = m.group(2).trim();
            // 最终过滤：只保留中文/字母/数字/横线/空格
            job = job.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9\\-\\s]", "");
            return job;
        }
        return "未知";
    }

    //字段长度限制工具
    private String limitLength(String str, int maxLen) {
        if (str == null) return null;
        return str.length() > maxLen ? str.substring(0, maxLen) : str;
    }
}