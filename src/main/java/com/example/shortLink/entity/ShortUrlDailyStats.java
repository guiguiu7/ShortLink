package com.example.shortLink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

/**
 * @author Gwynliu7
 * @date 2026/4/11&21:24
 */
@Data
public class ShortUrlDailyStats {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String shortCode;
    private Date statDate;
    private Long pv;
    private Long uv;
}
