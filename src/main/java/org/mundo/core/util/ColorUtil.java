package org.mundo.core.util;

import net.md_5.bungee.api.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtil {

    private static final Pattern GRADIENT_PATTERN =
            Pattern.compile("<#([A-Fa-f0-9]{6})>(.*?)</#([A-Fa-f0-9]{6})>");

    private static final Pattern HEX_PATTERN =
            Pattern.compile("<#([A-Fa-f0-9]{6})>");

    public static String color(String text) {
        if (text == null) return "";

        text = applyGradient(text);
        text = applyHex(text);

        return org.bukkit.ChatColor.translateAlternateColorCodes('&', text);
    }

    private static String applyGradient(String text) {
        Matcher matcher = GRADIENT_PATTERN.matcher(text);
        StringBuffer buffer = new StringBuffer();

        while (matcher.find()) {
            String startHex = matcher.group(1);
            String content = matcher.group(2);
            String endHex = matcher.group(3);

            String replacement = gradient(content, startHex, endHex);
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static String applyHex(String text) {
        Matcher matcher = HEX_PATTERN.matcher(text);
        StringBuffer buffer = new StringBuffer();

        while (matcher.find()) {
            String hex = matcher.group(1);
            matcher.appendReplacement(
                    buffer,
                    Matcher.quoteReplacement(ChatColor.of("#" + hex).toString())
            );
        }

        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static String gradient(String text, String startHex, String endHex) {
        if (text == null || text.isEmpty()) return "";

        int[] start = hexToRgb(startHex);
        int[] end = hexToRgb(endHex);

        int length = text.length();
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < length; i++) {
            double t = length == 1 ? 0.0 : (double) i / (length - 1);

            // 색 변화 강도 세분화
            t = smoothStep(t);

            int r = gammaMix(start[0], end[0], t);
            int g = gammaMix(start[1], end[1], t);
            int b = gammaMix(start[2], end[2], t);

            builder.append(ChatColor.of(String.format("#%02x%02x%02x", r, g, b)));
            builder.append(text.charAt(i));
        }

        return builder.toString();
    }

    private static double smoothStep(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static int gammaMix(int a, int b, double t) {
        double gamma = 2.2;

        double ca = Math.pow(a / 255.0, gamma);
        double cb = Math.pow(b / 255.0, gamma);

        double mixed = ca + (cb - ca) * t;

        return clamp((int) Math.round(Math.pow(mixed, 1.0 / gamma) * 255.0));
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static int[] hexToRgb(String hex) {
        return new int[]{
                Integer.parseInt(hex.substring(0, 2), 16),
                Integer.parseInt(hex.substring(2, 4), 16),
                Integer.parseInt(hex.substring(4, 6), 16)
        };
    }
}