package com.example.shortLink.service;

import com.example.shortLink.entity.ShortUrl;

/**
 * @author Gwynliu7
 * @date 2026/4/8&18:50
 */
public interface ShortUrlService {
    String createShortUrl(String longUrl, String channel);
    ShortUrl getLongUrl(String shortCode);
}
