package com.yule.utils;

import java.util.regex.Pattern;

public class AiInputSanitizer {

    private static final int MAX_INPUT_LENGTH = 200;

    private static final String[] DANGEROUS_SYMBOLS = {
            "<", ">", "\"", "'", "\\", "/", "`", "~", "!", "@", "#", "$", "%", "^",
            "&", "*", "(", ")", "+", "=", "{", "}", "[", "]", "|", ";", ":", "?"
    };

    private static final String[] SQL_KEYWORDS = {
            "select ", "insert ", "update ", "delete ", "drop ", "create ", "alter ",
            "truncate ", "exec ", "execute ", "union ", "join ", "where ", "from ",
            " or ", " and ", " not ", "null", "1=1", "1=2", "--", "/*", "*/",
            "xp_", "sp_", "declare ", "cast(", "convert(", "sleep(", "benchmark("
    };

    private static final Pattern CHINESE_PATTERN = Pattern.compile("[\\u4e00-\\u9fa5a-zA-Z0-9，。！？、；：（）【】《》……—\\-\\s]+");

    public static String sanitize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        String result = input.trim();

        if (result.length() > MAX_INPUT_LENGTH) {
            result = result.substring(0, MAX_INPUT_LENGTH);
        }

        result = removeHtmlTags(result);
        result = filterSqlKeywords(result);
        result = filterDangerousSymbols(result);

        return result.trim();
    }

    public static boolean isDangerous(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        String lower = input.toLowerCase();
        for (String keyword : SQL_KEYWORDS) {
            if (lower.contains(keyword.trim())) {
                return true;
            }
        }

        return false;
    }

    private static String removeHtmlTags(String input) {
        return input.replaceAll("<[^>]*>", "");
    }

    private static String filterSqlKeywords(String input) {
        String lower = input.toLowerCase();
        for (String keyword : SQL_KEYWORDS) {
            if (lower.contains(keyword.trim())) {
                String trimmedKeyword = keyword.trim();
                input = Pattern.compile("(?i)" + Pattern.quote(trimmedKeyword))
                        .matcher(input).replaceAll(maskKeyword(trimmedKeyword));
            }
        }
        return input;
    }

    private static String maskKeyword(String keyword) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keyword.length(); i++) {
            char c = keyword.charAt(i);
            if (Character.isLetter(c)) {
                sb.append("*");
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String filterDangerousSymbols(String input) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (isAllowedChar(c)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean isAllowedChar(char c) {
        if (Character.isLetter(c) || Character.isDigit(c)) {
            return true;
        }
        if (c >= '\u4e00' && c <= '\u9fa5') {
            return true;
        }
        char[] allowed = {'，', '。', '！', '？', '、', '；', '：', '（', '）',
                '【', '】', '《', '》', '…', '—', '-', ' '};
        for (char a : allowed) {
            if (c == a) {
                return true;
            }
        }
        return false;
    }
}
