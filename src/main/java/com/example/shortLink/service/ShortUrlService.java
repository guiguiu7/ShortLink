package com.example.shortLink.service;

/**
 * @author Gwynliu7
 * @date 2026/4/8&18:50
 */
public interface ShortUrlService {
    String createShortUrl(String longUrl);
    String getLongUrl(String shortCode);
}
