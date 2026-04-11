package com.example.shortLink.util;

import jakarta.servlet.http.HttpServletRequest;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;

/**
 * @author Gwynliu7
 * @date 2026/4/9&12:54
 */
public class IpUtil {
    private static Searcher searcher;

    static {
        try {
            ClassPathResource resource = new ClassPathResource("ip2region.xdb");
            InputStream inputStream = resource.getInputStream();
            byte[] buff = inputStream.readAllBytes();
            searcher = Searcher.newWithBuffer(buff);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 使用：IpUtil.getCity("111.1.1.1")
    public static String getCity(String ip) {
        try {
            if (ip.equals("127.0.0.1") || ip.startsWith("192.168") || ip.startsWith("0:")) {
                return "局域网";
            }
            String region = searcher.search(ip);
            String[] split = region.split("\\|");
            String country = split[0];
            String province = split[2];
            String city = split[3];
            if ("0".equals(city)) city = province;
            return country + " " + city;
        } catch (Exception e) {
            return "未知";
        }
    }

    // 获取真实IP
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) ip = request.getRemoteAddr();
        return ip;
    }
}
