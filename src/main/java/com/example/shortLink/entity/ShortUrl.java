package com.example.shortLink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Gwynliu7
 * @date 2026/4/8&18:49
 */
@Data
public class ShortUrl {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String shortCode;
    private String longUrl;
    private String channel;
    private LocalDateTime createTime;
    private Integer visitCount;
}
