package com.flightbooking.common.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类
 * 用于密码加密
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
public class MD5Util {

    /**
     * MD5加密
     *
     * @param str 待加密字符串
     * @return 加密后的字符串
     */
    public static String encrypt(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(str.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xFF);
                if (hex.length() == 1) {
                    sb.append("0");
                }
                sb.append(hex);
            }
            return sb.toString().toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * 验证密码
     *
     * @param input    输入的密码
     * @param expected 预期的加密密码
     * @return true-验证通过，false-验证失败
     */
    public static boolean verify(String input, String expected) {
        if (input == null || expected == null) {
            return false;
        }
        return encrypt(input).equalsIgnoreCase(expected);
    }

    /**
     * 生成订单号
     *
     * @return 订单号
     */
    public static String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + (int) (Math.random() * 1000);
    }
}
