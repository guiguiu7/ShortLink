package com.example.shortLink.service;

import com.example.shortLink.DTO.VisitMetadata;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Gwynliu7
 * @date 2026/4/9&12:24
 */
public interface ShortUrlVisitService {

    void recordVisit(String shortCode, VisitMetadata metadata);
}
