package com.example.shortLink.util;


/**
 * @author Gwynliu7
 * @date 2026/4/8&18:56
 */
public class Base62Util {
    private static final String CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int SCALE = 62;

    public static String encode(long num) {
        StringBuilder sb = new StringBuilder();
        // ① 取余：num % 62 → 得到 0~61 之间的一个数
        // ② 用这个数字当下标，去CHARS里找对应字符
        // ③ 把字符拼进去
        while (num > 0) {
            sb.append(CHARS.charAt((int) (num % SCALE)));
            num /= SCALE;
        }
        return sb.reverse().toString();
    }
}