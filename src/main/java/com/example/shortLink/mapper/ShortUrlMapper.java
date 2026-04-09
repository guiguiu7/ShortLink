package com.example.shortLink.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.shortLink.entity.ShortUrl;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Gwynliu7
 * @date 2026/4/8&18:50
 */
@Mapper
public interface ShortUrlMapper extends BaseMapper<ShortUrl> {
}
