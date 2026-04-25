package com.resume.service;

import com.resume.entity.Resume;
import org.springframework.web.multipart.MultipartFile;

public interface OcrService {
    Resume saveResume(MultipartFile file, String data);
    Object recognizeResume(MultipartFile file);
}
