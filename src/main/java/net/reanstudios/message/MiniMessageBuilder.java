package net.reanstudios.message;

import net.kyori.adventure.text.Component;
import net.reanstudios.utility.ColorUtil;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MiniMessageBuilder {

    private final StringBuilder buffer = new StringBuilder();
    private final Map<String, String> placeholders = new LinkedHashMap<>();

    private MiniMessageBuilder() {
    }

    public static @NotNull MiniMessageBuilder builder() {
        return new MiniMessageBuilder();
    }

    public static @NotNull MiniMessageBuilder of(final @NotNull String initial) {
        final MiniMessageBuilder b = new MiniMessageBuilder();
        b.buffer.append(initial);
        return b;
    }

    public @NotNull MiniMessageBuilder append(final @NotNull String text) {
        buffer.append(text);
        return this;
    }

    public @NotNull MiniMessageBuilder line(final @NotNull String text) {
        buffer.append(text).append('\n');
        return this;
    }

    public @NotNull MiniMessageBuilder newline() {
        buffer.append('\n');
        return this;
    }

    public @NotNull MiniMessageBuilder colored(final @NotNull String color, final @NotNull String text) {
        buffer.append('<').append(color).append('>').append(text).append("</").append(color).append('>');
        return this;
    }

    public @NotNull MiniMessageBuilder gradient(final @NotNull String fromColor, final @NotNull String toColor, final @NotNull String text) {
        buffer.append("<gradient:").append(fromColor).append(':').append(toColor).append('>').append(text).append("</gradient>");
        return this;
    }

    public @NotNull MiniMessageBuilder bold(final @NotNull String text) {
        buffer.append("<bold>").append(text).append("</bold>");
        return this;
    }

    public @NotNull MiniMessageBuilder italic(final @NotNull String text) {
        buffer.append("<italic>").append(text).append("</italic>");
        return this;
    }

    public @NotNull MiniMessageBuilder underline(final @NotNull String text) {
        buffer.append("<underlined>").append(text).append("</underlined>");
        return this;
    }

    public @NotNull MiniMessageBuilder hover(final @NotNull String visibleText, final @NotNull String hoverText) {
        buffer.append("<hover:show_text:'").append(hoverText).append("'>").append(visibleText).append("</hover>");
        return this;
    }

    public @NotNull MiniMessageBuilder clickRun(final @NotNull String visibleText, final @NotNull String command) {
        buffer.append("<click:run_command:'").append(command).append("'>").append(visibleText).append("</click>");
        return this;
    }

    public @NotNull MiniMessageBuilder clickSuggest(final @NotNull String visibleText, final @NotNull String command) {
        buffer.append("<click:suggest_command:'").append(command).append("'>").append(visibleText).append("</click>");
        return this;
    }

    public @NotNull MiniMessageBuilder placeholder(final @NotNull String key, final @NotNull Object value) {
        placeholders.put(key, String.valueOf(value));
        return this;
    }

    public @NotNull String raw() {
        String result = buffer.toString();
        for (final Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("<" + entry.getKey() + ">", entry.getValue());
        }
        return result;
    }

    public @NotNull Component build() {
        return ColorUtil.parse(raw());
    }
}
