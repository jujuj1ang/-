package com.resume.controller;

import com.resume.service.OcrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class OcrController {

    @Autowired
    private OcrService ocrService;

    @PostMapping("/ocr")
    public Object getOcrInfo(@RequestParam("file") MultipartFile file) {
        return ocrService.recognizeResume(file);
    }
}