package com.resume.service;

import com.resume.entity.MatchResult;

import java.util.List;

public interface MatchService {
    List<MatchResult> matchJobByResumeId(Long resumeId);
}
