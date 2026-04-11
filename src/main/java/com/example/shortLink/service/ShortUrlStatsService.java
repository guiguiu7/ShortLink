package com.example.shortLink.service;

import com.example.shortLink.entity.ShortUrlDailyStats;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * @author Gwynliu7
 * @date 2026/4/11&21:27
 */
public interface ShortUrlStatsService {
    public long getRealtimePV(String shortCode);
    public long getRealtimeUV(String shortCode);
    public ShortUrlDailyStats getDailyStats(String shortCode, LocalDate date);
    public List<Map<String, Object>> getChannelStats(String shortCode, LocalDate start, LocalDate end);
}
