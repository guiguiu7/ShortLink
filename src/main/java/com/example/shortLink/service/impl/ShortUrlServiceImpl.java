package com.example.shortLink.service.impl;

import cn.hutool.http.useragent.UserAgent;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.shortLink.entity.ShortUrl;
import com.example.shortLink.entity.ShortUrlVisit;
import com.example.shortLink.mapper.ShortUrlMapper;
import com.example.shortLink.service.ShortUrlService;
import com.example.shortLink.util.Base62Util;
import com.example.shortLink.util.SnowFlakeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @author Gwynliu7
 * @date 2026/4/8&18:51
 */
@Service
@RequiredArgsConstructor
public class ShortUrlServiceImpl implements ShortUrlService {
    private final ShortUrlMapper shortUrlMapper;
    private final StringRedisTemplate redisTemplate;
    private final SnowFlakeUtil snowFlakeUtil;

    private static final String REDIS_PREFIX = "short:";

    @Override
    public String createShortUrl(String longUrl) {
        // 生成雪花ID
        long id = snowFlakeUtil.nextId();
        // 转62进制
        String shortCode = Base62Util.encode(id);

        // 入库
        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setShortCode(shortCode);
        shortUrl.setLongUrl(longUrl);
        shortUrlMapper.insert(shortUrl);

        // 存入Redis
        redisTemplate.opsForValue().set(REDIS_PREFIX + shortCode, longUrl, 7, TimeUnit.DAYS);

        return shortCode;
    }

    @Override
    public String getLongUrl(String shortCode) {
        // 先查Redis
        String key = REDIS_PREFIX + shortCode;
        String longUrl = redisTemplate.opsForValue().get(key);
        if (longUrl != null) {
            return longUrl;
        }

        // 查数据库
        ShortUrl shortUrl = shortUrlMapper.selectOne(
                new LambdaQueryWrapper<ShortUrl>()
                        .eq(ShortUrl::getShortCode, shortCode)
        );
        if (shortUrl == null) {
            return null;
        }

        // 回写Redis
        redisTemplate.opsForValue().set(key, shortUrl.getLongUrl(), 7, TimeUnit.DAYS);
        return shortUrl.getLongUrl();
    }
}