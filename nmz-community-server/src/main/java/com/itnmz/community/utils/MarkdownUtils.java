package com.itnmz.community.utils;

/**
 * Markdown 摘要工具。
 *
 * 首页卡片只展示纯文本摘要，不能把整篇 Markdown 下发；这里先去掉常见标记，
 * 再按 Unicode code point 截断，避免 substring 把 emoji 的代理对劈成乱码。
 */
public final class MarkdownUtils {

    private MarkdownUtils() {
        // 工具类，禁止实例化
    }

    /**
     * 生成纯文本摘要。
     *
     * @param markdown      原始 Markdown 内容
     * @param maxCodePoints 最多保留的字符数（按 code point 计，中文/emoji 都算 1 个）
     * @return 去标记并截断后的纯文本；内容为空时返回空串
     */
    public static String summary(String markdown, int maxCodePoints) {
        if (markdown == null || markdown.isBlank() || maxCodePoints <= 0) {
            return "";
        }

        String text = markdown;
        // 围栏代码块整体丢弃（先处理，避免代码里的 # * 被后面的规则误伤）
        text = text.replaceAll("(?s)```.*?```", " ");
        // 行内代码保留内容
        text = text.replaceAll("`([^`]*)`", "$1");
        // 图片丢弃，链接只保留文字
        text = text.replaceAll("!\\[[^\\]]*\\]\\([^)]*\\)", " ");
        text = text.replaceAll("\\[([^\\]]*)\\]\\([^)]*\\)", "$1");
        // 标题、引用、列表前缀
        text = text.replaceAll("(?m)^\\s{0,3}#{1,6}\\s*", " ");
        text = text.replaceAll("(?m)^\\s*>\\s?", " ");
        text = text.replaceAll("(?m)^\\s*[-*+]\\s+", " ");
        // 强调符号与 HTML 标签
        text = text.replaceAll("[*_~]", "");
        text = text.replaceAll("<[^>]+>", " ");
        // 折叠空白
        text = text.replaceAll("\\s+", " ").trim();

        if (text.codePointCount(0, text.length()) <= maxCodePoints) {
            return text;
        }
        int end = text.offsetByCodePoints(0, maxCodePoints);
        return text.substring(0, end) + "…";
    }
}
