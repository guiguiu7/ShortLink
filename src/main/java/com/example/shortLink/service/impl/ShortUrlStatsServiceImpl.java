package com.example.shortLink.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.shortLink.entity.ShortUrlDailyStats;
import com.example.shortLink.entity.ShortUrlVisit;
import com.example.shortLink.mapper.ShortUrlDailyStatsMapper;
import com.example.shortLink.mapper.ShortUrlVisitMapper;
import com.example.shortLink.service.ShortUrlStatsService;
import com.example.shortLink.util.RedisKeys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * @author Gwynliu7
 * @date 2026/4/11&21:27
 */
@Service
@RequiredArgsConstructor
public class ShortUrlStatsServiceImpl implements ShortUrlStatsService {
    private final StringRedisTemplate redisTemplate;

    private final ShortUrlDailyStatsMapper statsMapper;

    private final ShortUrlVisitMapper visitMapper;

    /**
     * 实时总 PV（从 Redis Hash 获取）
     */
    public long getRealtimePV(String shortCode) {
        Object val = redisTemplate.opsForHash().get(RedisKeys.PV_HASH, shortCode);
        return val == null ? 0L : Long.parseLong(val.toString());
    }

    /**
     * 实时 UV（HyperLogLog 估算）
     */
    public long getRealtimeUV(String shortCode) {
        String uvKey = RedisKeys.UV_HLL_PREFIX + shortCode;
        return redisTemplate.opsForHyperLogLog().size(uvKey);
    }

    /**
     * 某日历史统计
     */
    public ShortUrlDailyStats getDailyStats(String shortCode, LocalDate date) {
        return statsMapper.selectOne(
                new LambdaQueryWrapper<ShortUrlDailyStats>()
                        .eq(ShortUrlDailyStats::getShortCode, shortCode)
                        .eq(ShortUrlDailyStats::getStatDate, date));
    }

    /**
     * 按渠道分组统计（查询 MySQL）
     */
    public List<Map<String, Object>> getChannelStats(String shortCode, LocalDate start, LocalDate end) {
        // 可用 MyBatis-Plus 自定义 SQL 查询
        return visitMapper.selectMaps(
                new QueryWrapper<ShortUrlVisit>()
                        .select("channel", "count(*) as cnt")
                        .eq("short_code", shortCode)
                        .between("create_time", start.atStartOfDay(), end.plusDays(1).atStartOfDay())
                        .groupBy("channel"));
    }
}
