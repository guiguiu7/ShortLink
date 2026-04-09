package com.example.shortLink.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.shortLink.entity.ShortUrl;
import com.example.shortLink.entity.ShortUrlVisit;
import com.example.shortLink.mapper.ShortUrlMapper;
import com.example.shortLink.mapper.ShortUrlVisitMapper;
import com.example.shortLink.service.ShortUrlVisitService;
import com.example.shortLink.util.IpUtil;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author Gwynliu7
 * @date 2026/4/9&12:25
 */
@Service
@RequiredArgsConstructor
public class ShortUrlVisitServiceImpl implements ShortUrlVisitService {
    private final ShortUrlVisitMapper shortUrlVisitMapper;
    private final ShortUrlMapper shortUrlMapper;
    @Async
    public void recordVisit(String shortCode, String ip, String userAgent, String referer) {
        // 1. 解析浏览器、系统、设备
        UserAgent ua = UserAgent.parseUserAgentString(userAgent);
        String browser = ua.getBrowser().getName();
        String os = ua.getOperatingSystem().getName();
        String device = ua.getOperatingSystem().getDeviceType().getName();

        String channel = getChannel(userAgent);

        // 2. 插入访问记录
        String city = IpUtil.getCity(ip);

        ShortUrlVisit visit = new ShortUrlVisit();
        visit.setShortCode(shortCode);
        visit.setCity(city);
        visit.setIp(ip);
        visit.setUserAgent(userAgent);
        visit.setBrowser(browser);
        visit.setOs(os);
        visit.setDevice(device);
        visit.setReferer(referer);
        visit.setChannel(channel);

        shortUrlVisitMapper.insert(visit);

        // 3. 主表访问次数 +1
        ShortUrl link = shortUrlMapper.selectOne(new LambdaQueryWrapper<ShortUrl>().eq(ShortUrl::getShortCode, shortCode));
        if (link != null) {
            link.setVisitCount(link.getVisitCount() + 1);
            shortUrlMapper.updateById(link);
        }
    }

    // 根据 UA 判断访问渠道（微信、QQ、浏览器、抖音等）
    private String getChannel(String userAgent) {
        if (userAgent == null) return "未知";

        String ua = userAgent.toLowerCase();

        if (ua.contains("micromessenger")) {
            return "微信";
        }
        if (ua.contains("qq") || ua.contains("qzone")) {
            return "QQ";
        }
        if (ua.contains("douyin") || ua.contains("bytedance")) {
            return "抖音";
        }
        if (ua.contains("xiaohongshu")) {
            return "小红书";
        }
        if (ua.contains("weibo")) {
            return "微博";
        }
        if (ua.contains("android")) {
            return "安卓浏览器";
        }
        if (ua.contains("iphone") || ua.contains("ios")) {
            return "苹果浏览器";
        }
        return "网页";
    }
}
