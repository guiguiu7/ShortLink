package com.example.shortLink.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.shortLink.entity.ShortUrl;
import com.example.shortLink.entity.ShortUrlVisit;
import com.example.shortLink.mapper.ShortUrlMapper;
import com.example.shortLink.mapper.ShortUrlVisitMapper;
import com.example.shortLink.service.ShortUrlVisitService;
import com.example.shortLink.util.IpUtil;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author Gwynliu7
 * @date 2026/4/9&12:25
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ShortUrlVisitServiceImpl implements ShortUrlVisitService {
    private final ShortUrlVisitMapper shortUrlVisitMapper;
    private final ShortUrlMapper shortUrlMapper;

    @Async
    public void recordVisit(String shortCode, String ip, String userAgent, String channel) {
        try {// 1. 解析 User-Agent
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
            shortUrlVisitMapper.insert(visit);

            // 3. 主表访问次数 +1
            shortUrlMapper.update(null,
                    new LambdaUpdateWrapper<ShortUrl>()
                            .eq(ShortUrl::getShortCode, shortCode)
                            .setSql("visit_count = visit_count + 1"));
        } catch (Exception e) {
            log.error("记录访问日志失败: shortCode={}", shortCode, e);
        }
    }
}
