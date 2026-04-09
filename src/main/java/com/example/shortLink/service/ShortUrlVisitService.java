package com.example.shortLink.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.shortLink.entity.ShortUrlVisit;
import com.example.shortLink.mapper.ShortUrlVisitMapper;

/**
 * @author Gwynliu7
 * @date 2026/4/9&12:24
 */
public interface ShortUrlVisitService {

    void recordVisit(String shortCode, String ip, String ua, String referer);
}
