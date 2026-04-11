package com.example.shortLink.service.impl;

import cn.hutool.http.useragent.UserAgent;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.shortLink.entity.ShortUrl;
import com.example.shortLink.entity.ShortUrlVisit;
import com.example.shortLink.mapper.ShortUrlMapper;
import com.example.shortLink.service.ShortUrlService;
import com.example.shortLink.util.Base62Util;
import com.example.shortLink.util.RedisKeys;
import com.example.shortLink.util.SnowFlakeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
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


    @Override
    public String createShortUrl(String longUrl, String channel) {
        // 生成雪花ID
        long id = snowFlakeUtil.nextId();
        // 转62进制
        String shortCode = Base62Util.encode(id);

        String key = RedisKeys.REDIS_PREFIX + shortCode;

        // 入库
        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setShortCode(shortCode);
        shortUrl.setLongUrl(longUrl);
        shortUrl.setChannel(channel);
        shortUrlMapper.insert(shortUrl);

        // 存入Redis
        shortUrlToRedis(key, shortUrl);

        return shortCode;
    }

    @Override
    public ShortUrl getLongUrl(String shortCode) {
        String key = RedisKeys.REDIS_PREFIX + shortCode;

        // 1. 命中缓存 (Hash 操作)
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        if (!entries.isEmpty()) {
            ShortUrl shortUrl = new ShortUrl();
            shortUrl.setLongUrl((String) entries.get("longUrl"));
            shortUrl.setChannel((String) entries.get("channel"));
            return shortUrl;
        }

        // 2. 查数据库
        ShortUrl dbUrl = shortUrlMapper.selectOne(
                new LambdaQueryWrapper<ShortUrl>()
                        .eq(ShortUrl::getShortCode, shortCode)
        );
        if (dbUrl == null) return null;

        // 3. 回写 Redis (Hash 结构)
        shortUrlToRedis(key,dbUrl);

        return dbUrl;
    }

    private void shortUrlToRedis(String key, ShortUrl shortUrl) {
        Map<String, String> map = new HashMap<>();
        map.put("longUrl", shortUrl.getLongUrl());
        map.put("channel", shortUrl.getChannel());

        redisTemplate.opsForHash().putAll(key, map);
        redisTemplate.expire(key, 7, TimeUnit.DAYS);
    }
}