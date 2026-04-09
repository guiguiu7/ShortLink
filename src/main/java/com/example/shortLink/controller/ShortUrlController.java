package com.example.shortLink.controller;

import com.example.shortLink.entity.ShortUrl;
import com.example.shortLink.service.ShortUrlService;
import com.example.shortLink.service.ShortUrlVisitService;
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

        // ========== 统计核心 ==========
        String ip = getClientIp(request);
        String ua = request.getHeader("User-Agent");

        // 异步记录访问（不影响跳转）
        shortUrlVisitService.recordVisit(shortCode, ip, ua, shortUrl.getChannel());

        response.sendRedirect(shortUrl.getLongUrl());
    }

    // 获取真实IP
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) ip = request.getRemoteAddr();
        return ip;
    }
}