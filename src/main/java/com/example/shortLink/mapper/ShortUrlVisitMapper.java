package com.example.shortLink.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.shortLink.entity.ShortUrlVisit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

/**
 * @author Gwynliu7
 * @date 2026/4/9&12:24
 */
@Mapper
public interface ShortUrlVisitMapper extends BaseMapper<ShortUrlVisit> {
    // 批量插入
    default void insertBatch(List<ShortUrlVisit> list) {
        if (list == null || list.isEmpty()) return;
        insertOrUpdate(list);
    }

    @Update("INSERT INTO short_url_daily_stats (short_code, stat_date, pv, uv) " +
            "VALUES (#{shortCode}, #{date}, #{pv}, #{uv}) " +
            "ON DUPLICATE KEY UPDATE pv = pv + VALUES(pv), uv = VALUES(uv)")
    void upsert(@Param("shortCode") String shortCode,
                @Param("date") LocalDate date,
                @Param("pv") long pv,
                @Param("uv") long uv);
}


