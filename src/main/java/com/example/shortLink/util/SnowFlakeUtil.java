package com.example.shortLink.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import org.springframework.stereotype.Component;

/**
 * @author Gwynliu7
 * @date 2026/4/8&18:52
 */
@Component
public class SnowFlakeUtil {
    private final Snowflake snowflake = IdUtil.getSnowflake(1, 1);

    public long nextId() {
        return snowflake.nextId();
    }
}
