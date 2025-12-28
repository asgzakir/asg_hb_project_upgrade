package com.asg.hb.common.util;

import java.time.ZoneId;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuditUtils {

    private static final ZoneId LOCAL_ZONE = ZoneId.of("Asia/Dhaka");

    public static String formatSecondsToHMS(Long seconds) {
        if (seconds == null) return null;
        long s = seconds;
        long hh = s / 3600;
        long mm = (s % 3600) / 60;
        long ss = s % 60;
        return String.format("%02d:%02d:%02d", hh, mm, ss);
    }

    public static LocalDateTime nowLocal() {
        return LocalDateTime.now(LOCAL_ZONE);
    }

    public static String normalizeIp(String xForwardedForHeader, String remoteAddr) {
        try {
            if (xForwardedForHeader != null && !xForwardedForHeader.isBlank()) {
                // choose the first non-empty token
                String[] parts = xForwardedForHeader.split(",");
                for (String p : parts) {
                    String ip = p.trim();
                    if (!ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                        // if IPv6 loopback, convert
                        if (ip.equals("0:0:0:0:0:0:0:1") || ip.equals("::1")) return "127.0.0.1";
                        return ip;
                    }
                }
            }
            if (remoteAddr != null) {
                if (remoteAddr.equals("0:0:0:0:0:0:0:1") || remoteAddr.equals("::1")) return "127.0.0.1";
                return remoteAddr;
            }
        } catch (Exception ex) {
            // fallback
            return remoteAddr;
        }
        return null;
    }

    public static String shortUserAgent(String ua) {
        if (ua == null) return null;
        ua = ua.trim();
        // Simple heuristics — enough for most cases
        String browser = null;
        String version = null;
        if (ua.contains("Chrome/")) {
            Matcher m = Pattern.compile("Chrome/([0-9\\.]+)").matcher(ua);
            if (m.find()) version = m.group(1);
            browser = "Chrome";
        } else if (ua.contains("Firefox/")) {
            Matcher m = Pattern.compile("Firefox/([0-9\\.]+)").matcher(ua);
            if (m.find()) version = m.group(1);
            browser = "Firefox";
        } else if (ua.contains("Safari/") && ua.contains("Version/")) {
            Matcher m = Pattern.compile("Version/([0-9\\.]+)").matcher(ua);
            if (m.find()) version = m.group(1);
            browser = "Safari";
        } else if (ua.contains("Edge/")) {
            Matcher m = Pattern.compile("Edge/([0-9\\.]+)").matcher(ua);
            if (m.find()) version = m.group(1);
            browser = "Edge";
        } else if (ua.contains("MSIE") || ua.contains("Trident/")) {
            browser = "Internet Explorer";
        } else {
            // fallback to first token
            browser = ua.split(" ")[0];
        }

        String os = "Unknown OS";
        if (ua.contains("Windows NT 10.0")) os = "Windows 10";
        else if (ua.contains("Windows NT 6.1")) os = "Windows 7";
        else if (ua.contains("Mac OS X")) os = "macOS";
        else if (ua.contains("Android")) os = "Android";
        else if (ua.contains("iPhone") || ua.contains("iPad")) os = "iOS";
        else if (ua.contains("Linux")) os = "Linux";

        if (version != null) {
            return String.format("%s %s on %s", browser, version, os);
        } else {
            return String.format("%s on %s", browser, os);
        }
    }
}
