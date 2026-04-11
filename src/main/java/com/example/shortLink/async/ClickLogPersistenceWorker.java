package com.example.shortLink.async;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.example.shortLink.entity.ShortUrlVisit;
import com.example.shortLink.mapper.ShortUrlDailyStatsMapper;
import com.example.shortLink.mapper.ShortUrlVisitMapper;
import com.example.shortLink.util.RedisKeys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Gwynliu7
 * @date 2026/4/11&20:51
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ClickLogPersistenceWorker {
    private final StringRedisTemplate redisTemplate;

    private final ShortUrlVisitMapper visitMapper;
    private final ShortUrlDailyStatsMapper statsMapper;

    private static final int BATCH_SIZE = 200;          // 每批处理条数
    private static final long IDLE_SLEEP_MS = 500;      // 队列空闲时等待时间

    private static final String GROUP_NAME = "persistence-group";
    private static final String CONSUMER_NAME = "worker-" + UUID.randomUUID();

    @PostConstruct
    public void init() {
        // 1. 尝试创建消费者组（如果不存在则创建，从最早的消息开始消费）
        try {
            redisTemplate.opsForStream().createGroup(RedisKeys.STREAM_KEY, ReadOffset.from("0"), GROUP_NAME);
        } catch (Exception e) {
            // 消费者组已存在，忽略
        }
        startWorker();
    }
    private void startWorker() {
        Thread worker = new Thread(this::consumeLoop, "visit-stream-worker");
        worker.setDaemon(true);
        worker.start();
    }


    private void consumeLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // 读取消息（每次最多 200 条，阻塞 2 秒）
                List<MapRecord<String, Object, Object>> records =
                        redisTemplate.opsForStream().read(
                                Consumer.from(GROUP_NAME, CONSUMER_NAME),
                                StreamReadOptions.empty().count(200).block(Duration.ofSeconds(2)),
                                StreamOffset.create(RedisKeys.STREAM_KEY, ReadOffset.lastConsumed())
                        );

                if (records == null || records.isEmpty()) {
                    continue;
                }

                // 解析并批量处理
                List<ShortUrlVisit> visits = new ArrayList<>();
                for (MapRecord<String, Object, Object> record : records) {
                    String json = (String) record.getValue().get("payload");
                    visits.add(JSON.parseObject(json, ShortUrlVisit.class));
                }
                // 批量插入日志表
                visitMapper.insertBatch(visits);

                // 汇总更新日统计表
                updateDailyStats(visits);

                // 核心：全部成功后才确认（ACK）
                for (MapRecord<String, Object, Object> record : records) {
                    redisTemplate.opsForStream().acknowledge(RedisKeys.STREAM_KEY, GROUP_NAME, record.getId());
                }

                log.debug("持久化 {} 条访问日志", visits.size());

            } catch (Exception e) {
                log.error("消费 Stream 异常，消息将保留在 Stream 中待重试", e);
                // 异常时不 ACK，消息不会丢失，下次循环会重新消费（需要处理幂等性）
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
            }
        }
    }

    private void updateDailyStats(List<ShortUrlVisit> visits) {
        // 按 shortCode 和日期分组统计 PV
        Map<String, Map<LocalDate, Long>> pvMap = visits.stream()
                .collect(Collectors.groupingBy(
                        ShortUrlVisit::getShortCode,
                        Collectors.groupingBy(
                                v -> v.getCreateTime().toLocalDate(),
                                Collectors.counting()
                        )
                ));

        // 对每组进行数据库 upsert
        for (Map.Entry<String, Map<LocalDate, Long>> codeEntry : pvMap.entrySet()) {
            String shortCode = codeEntry.getKey();
            for (Map.Entry<LocalDate, Long> dateEntry : codeEntry.getValue().entrySet()) {
                LocalDate date = dateEntry.getKey();
                long pv = dateEntry.getValue();

                // 实时 UV 从 Redis 读取
                String uvKey = RedisKeys.UV_HLL_PREFIX + shortCode;
                Long uv = redisTemplate.opsForHyperLogLog().size(uvKey);

                statsMapper.upsert(shortCode, date, pv, uv);
            }
        }
    }
}
