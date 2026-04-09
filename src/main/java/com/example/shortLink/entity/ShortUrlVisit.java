package com.example.shortLink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Gwynliu7
 * @date 2026/4/9&12:23
 */
@Data
public class ShortUrlVisit {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String shortCode;
    private String ip;
    private String city;
    private String userAgent;
    private String browser;
    private String os;
    private String device;
    private String referer;
    private String channel;
    private LocalDateTime createTime;
}
