package net.reanstudios.item;

import net.reanstudios.utility.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ItemBuilder {

    private final ItemStack item;
    private final ItemMeta meta;

    private ItemBuilder(final @NotNull Material material, final int amount) {
        this.item = new ItemStack(material, amount);
        this.meta = item.getItemMeta();
    }

    public static @NotNull ItemBuilder of(final @NotNull Material material) {
        return new ItemBuilder(material, 1);
    }

    public static @NotNull ItemBuilder of(final @NotNull Material material, final int amount) {
        return new ItemBuilder(material, amount);
    }

    public @NotNull ItemBuilder name(final @NotNull String name) {
        if (meta != null) meta.displayName(ColorUtil.parse(name));
        return this;
    }

    public @NotNull ItemBuilder lore(final @NotNull String... lines) {
        return lore(Arrays.asList(lines));
    }

    public @NotNull ItemBuilder lore(final @NotNull List<String> lines) {
        if (meta == null) return this;
        final List<Component> components = new ArrayList<>(lines.size());
        for (final String line : lines) components.add(ColorUtil.parse(line));
        meta.lore(components);
        return this;
    }

    public @NotNull ItemBuilder enchant(final @NotNull Enchantment enchantment, final int level) {
        if (meta != null) meta.addEnchant(enchantment, level, true);
        return this;
    }

    public @NotNull ItemBuilder glow() {
        if (meta == null) return this;
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        return this;
    }

    public @NotNull ItemBuilder hideAttributes() {
        if (meta != null) meta.addItemFlags(ItemFlag.values());
        return this;
    }

    public @NotNull ItemBuilder unbreakable() {
        if (meta != null) meta.setUnbreakable(true);
        return this;
    }

    public @NotNull ItemBuilder leatherColor(final @NotNull Color color) {
        if (meta instanceof LeatherArmorMeta leather) leather.setColor(color);
        return this;
    }

    public @NotNull ItemBuilder modelData(final int data) {
        if (meta != null) meta.setCustomModelData(data);
        return this;
    }

    public @NotNull ItemStack build() {
        if (meta != null) item.setItemMeta(meta);
        return item;
    }
}
