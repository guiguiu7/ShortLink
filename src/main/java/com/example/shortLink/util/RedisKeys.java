package com.example.shortLink.util;

import cn.hutool.Hutool;
import cn.hutool.crypto.digest.MD5;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;

/**
 * @author Gwynliu7
 * @date 2026/4/11&20:46
 */
public class RedisKeys {
    public static final String REDIS_PREFIX = "short:";
    // PV 原子计数器（Hash 结构，field = 短链码，value = 累计PV）
    public static final String PV_HASH = "short_url:pv";

    // UV HyperLogLog（每个短链一个 HLL）
    public static final String UV_HLL_PREFIX = "short_url:uv:";

    // 异步刷库队列（STREAM）
    public static final String STREAM_KEY = "short_url:visit_stream";
    public static final Integer STREAM_MAX_LEN = 10000;

    // 构建 UV 去重指纹（IP + UserAgent + 日期）
    public static String buildUserFingerprint(String ip, String userAgent, LocalDate date) {
        String raw = ip + "|" + userAgent + "|" + date.toString();
        return MD5.create().digestHex(raw);
    }
}
