package net.reanstudios.message;

import net.reanstudios.utility.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class MessageService {

    public @NotNull Component parse(final @NotNull String input) {
        return ColorUtil.parse(input);
    }

    public @NotNull Component parse(final @NotNull String input, final @NotNull Map<String, String> placeholders) {
        return ColorUtil.parse(replace(input, placeholders));
    }

    public @NotNull String replace(final @NotNull String input, final @NotNull Map<String, String> placeholders) {
        String result = input;
        for (final Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("<" + entry.getKey() + ">", entry.getValue());
        }
        return result;
    }

    public @NotNull String replace(final @NotNull String input, final @NotNull Object... pairs) {
        String result = input;
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result = result.replace("<" + pairs[i] + ">", String.valueOf(pairs[i + 1]));
        }
        return result;
    }

    public void send(final @NotNull CommandSender sender, final @NotNull String message) {
        sender.sendMessage(parse(message));
    }

    public void send(final @NotNull CommandSender sender, final @NotNull String message, final @NotNull Object... placeholders) {
        sender.sendMessage(ColorUtil.parse(replace(message, placeholders)));
    }

    public void actionBar(final @NotNull Player player, final @NotNull String message) {
        player.sendActionBar(parse(message));
    }

    public void actionBar(final @NotNull Player player, final @NotNull String message, final @NotNull Object... placeholders) {
        player.sendActionBar(ColorUtil.parse(replace(message, placeholders)));
    }

    public void title(final @NotNull Player player, final @NotNull String title, final @NotNull String subtitle) {
        player.showTitle(net.kyori.adventure.title.Title.title(parse(title), parse(subtitle)));
    }
}
