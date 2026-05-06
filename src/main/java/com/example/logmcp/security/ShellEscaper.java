package com.example.logmcp.security;

import java.util.regex.Pattern;

/**
 * Shell 命令转义工具类
 * 用于防止命令注入攻击
 */
public class ShellEscaper {

    // 危险的 shell 元字符
    private static final Pattern DANGEROUS_CHARS = Pattern.compile("[;&|`$(){}\\[\\]<>\\n\\r]");

    /**
     * 转义字符串用于 shell 命令
     * 使用单引号包裹，并转义内部的单引号
     *
     * @param input 输入字符串
     * @return 转义后的字符串
     */
    public static String escape(String input) {
        if (input == null) {
            return "''";
        }

        // 将单引号替换为 '\''
        // 这会关闭当前的单引号，添加一个转义的单引号，然后重新开始单引号
        String escaped = input.replace("'", "'\\''");

        return "'" + escaped + "'";
    }

    /**
     * 为 grep 命令转义关键词
     *
     * @param keyword 搜索关键词
     * @param isRegex 是否为正则表达式
     * @return 转义后的关键词
     * @throws IllegalArgumentException 如果非正则模式下包含危险字符
     */
    public static String escapeForGrep(String keyword, boolean isRegex) {
        if (keyword == null) {
            return "''";
        }

        // 如果不是正则表达式模式，检查危险字符
        if (!isRegex && containsDangerousChars(keyword)) {
            throw new IllegalArgumentException(
                "Keyword contains dangerous characters. Use regex mode or remove special characters."
            );
        }

        return escape(keyword);
    }

    /**
     * 检查字符串是否包含危险的 shell 元字符
     *
     * @param input 输入字符串
     * @return 如果包含危险字符返回 true
     */
    public static boolean containsDangerousChars(String input) {
        if (input == null) {
            return false;
        }

        return DANGEROUS_CHARS.matcher(input).find();
    }
}
