package com.example.shortLink.controller;

import com.example.shortLink.DTO.VisitMetadata;
import com.example.shortLink.entity.ShortUrl;
import com.example.shortLink.service.ShortUrlService;
import com.example.shortLink.service.ShortUrlStatsService;
import com.example.shortLink.service.ShortUrlVisitService;
import com.example.shortLink.util.IpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author Gwynliu7
 * @date 2026/4/8&18:55
 */
@RestController
@RequiredArgsConstructor
public class ShortUrlController {

    private final ShortUrlService shortUrlService;
    private final ShortUrlVisitService shortUrlVisitService;
    private final ShortUrlStatsService shortUrlStatsService;

    // 创建短链接
    @PostMapping("/short/create")
    public String create(@RequestParam String longUrl, @RequestParam String channel) {
        String code = shortUrlService.createShortUrl(longUrl, channel);
        return "http://localhost:8080/" + code;
    }

    // 跳转
    @GetMapping("/{shortCode}")
    public void redirect(@PathVariable String shortCode, HttpServletRequest request,
                         HttpServletResponse response) throws Exception {
        ShortUrl shortUrl = shortUrlService.getLongUrl(shortCode);
        if (shortUrl == null) {
            response.sendError(404);
            return;
        }

        // 主线程中提取元数据
        VisitMetadata metadata = VisitMetadata.builder()
                .ip(IpUtil.getClientIp(request))
                .userAgent(request.getHeader("User-Agent"))
                .channel(shortUrl.getChannel())
                .build();

        // 异步记录访问（不影响跳转）
        shortUrlVisitService.recordVisit(shortCode, metadata);

        response.sendRedirect(shortUrl.getLongUrl());
    }


    @GetMapping("/{shortCode}/getUV")
    public Long getUV(@PathVariable String shortCode) {
        return shortUrlStatsService.getRealtimeUV(shortCode);
    }
}