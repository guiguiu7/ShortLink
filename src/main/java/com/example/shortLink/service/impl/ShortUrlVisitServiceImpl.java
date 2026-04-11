package com.example.shortLink.service.impl;

import cn.hutool.http.useragent.UserAgentInfo;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.shortLink.DTO.VisitMetadata;
import com.example.shortLink.entity.ShortUrl;
import com.example.shortLink.entity.ShortUrlVisit;
import com.example.shortLink.mapper.ShortUrlMapper;
import com.example.shortLink.mapper.ShortUrlVisitMapper;
import com.example.shortLink.service.ShortUrlVisitService;
import com.example.shortLink.util.IpUtil;
import com.example.shortLink.util.RedisKeys;
import eu.bitwalker.useragentutils.UserAgent;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cglib.core.Local;
import org.springframework.data.redis.connection.RedisStreamCommands;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author Gwynliu7
 * @date 2026/4/9&12:25
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ShortUrlVisitServiceImpl implements ShortUrlVisitService {

    private final StringRedisTemplate redisTemplate;
    private final ShortUrlVisitMapper shortUrlVisitMapper;
    private final ShortUrlMapper shortUrlMapper;

    @Async
    public void recordVisit(String shortCode, VisitMetadata metadata) {
        try {
            // 原子增加 PV（Hash 结构，field 自增）
            redisTemplate.opsForHash().increment(RedisKeys.PV_HASH, shortCode, 1);

            // UV 统计：使用 HyperLogLog
            String ip = metadata.getIp();
            String ua = metadata.getUserAgent();
            String channel = metadata.getChannel();
            String userFingerprint = RedisKeys.buildUserFingerprint(ip, ua, LocalDate.now());
            String uvKey = RedisKeys.UV_HLL_PREFIX + shortCode;
            redisTemplate.opsForHyperLogLog().add(uvKey, userFingerprint);

            // 写入异步刷库队列
            ShortUrlVisit visitLog = buildVisitLog(shortCode, ip, ua, channel);
            String json = JSONUtil.toJsonStr(visitLog);
            // 写入 Stream，使用 * 让 Redis 自动生成消息 ID
             RedisStreamCommands.XAddOptions options = RedisStreamCommands.XAddOptions.maxlen(RedisKeys.STREAM_MAX_LEN);

            // 构建消息记录
            ObjectRecord<String, String> record = StreamRecords.newRecord()
                    .ofObject(json)
                    .withStreamKey(RedisKeys.STREAM_KEY);

            // 添加消息，并传入 options
            redisTemplate.opsForStream().add(record, options);

        } catch (Exception e) {
            log.error("记录访问日志失败: shortCode={}", shortCode, e);
        }
    }

    private ShortUrlVisit buildVisitLog(String shortCode, String ip, String userAgent, String channel) {
        // 1. 解析 User-Agent
        String browser = "Unknown";
        String os = "Unknown";
        String device = "Unknown";

        if (userAgent != null) {
            UserAgent ua = UserAgent.parseUserAgentString(userAgent);
            browser = (ua.getBrowser() != null) ? ua.getBrowser().getName() : "Unknown";

            if (ua.getOperatingSystem() != null) {
                os = ua.getOperatingSystem().getName();
                device = ua.getOperatingSystem().getDeviceType().getName();
            }
        }

        // 2. 插入访问记录
        String city = IpUtil.getCity(ip);

        ShortUrlVisit visit = new ShortUrlVisit();
        visit.setShortCode(shortCode);
        visit.setCity(city);
        visit.setIp(ip);
        visit.setBrowser(browser);
        visit.setOs(os);
        visit.setDevice(device);
        visit.setChannel(channel);
        visit.setCreateTime(LocalDateTime.now());

        return visit;
    }
}
