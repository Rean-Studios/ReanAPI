package net.reanstudios.gui.menu;

import de.flamesmp.api.item.ItemBuilder;
import de.flamesmp.api.utility.ColorUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.view.AnvilView;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public final class AnvilGui implements InventoryHolder {

    private final @NotNull String title;
    private @NotNull ItemStack leftItem;
    private @Nullable Function<String, AnvilResponse> handler;
    private @Nullable Inventory inventory;

    private AnvilGui(final @NotNull String title, final @NotNull ItemStack leftItem) {
        this.title = title;
        this.leftItem = leftItem;
    }

    public static @NotNull AnvilGui of(final @NotNull String title) {
        return new AnvilGui(title, ItemBuilder.of(Material.PAPER).name(" ").build());
    }

    public @NotNull AnvilGui leftItem(final @NotNull ItemStack item) {
        this.leftItem = item;
        return this;
    }

    public @NotNull AnvilGui placeholder(final @NotNull String placeholder) {
        final ItemStack item = ItemBuilder.of(Material.PAPER).name(placeholder).build();
        this.leftItem = item;
        return this;
    }

    public @NotNull AnvilGui onSubmit(final @NotNull Function<String, AnvilResponse> handler) {
        this.handler = handler;
        return this;
    }

    public void open(final @NotNull Player player) {
        this.inventory = org.bukkit.Bukkit.createInventory(this, org.bukkit.event.inventory.InventoryType.ANVIL, ColorUtil.parse(title));
        inventory.setItem(0, leftItem);
        player.openInventory(inventory);
    }

    @Override
    public @NotNull Inventory getInventory() {
        if (inventory == null) throw new IllegalStateException("AnvilGui not opened yet");
        return inventory;
    }

    public @NotNull ItemStack leftItemStack() {
        return leftItem;
    }

    public void handleClick(final @NotNull InventoryClickEvent event) {
        if (!(event.getInventory() instanceof AnvilInventory anvil)) return;
        if (event.getRawSlot() != 2) {
            event.setCancelled(true);
            return;
        }
        event.setCancelled(true);
        final ItemStack result = anvil.getItem(2);
        if (result == null) return;
        final ItemMeta meta = result.getItemMeta();
        final String text = meta != null && meta.hasDisplayName() ? plainText(meta) : "";
        if (handler == null) {
            event.getWhoClicked().closeInventory();
            return;
        }
        final AnvilResponse response = handler.apply(text);
        switch (response.action()) {
            case CLOSE -> event.getWhoClicked().closeInventory();
            case KEEP_OPEN -> { }
            case REPLACE_TEXT -> {
                if (response.newText() != null && event.getView() instanceof AnvilView view) {
                    view.setRepairCost(0);
                    final ItemStack updated = leftItem.clone();
                    final ItemMeta m = updated.getItemMeta();
                    if (m != null) {
                        m.displayName(ColorUtil.parse(response.newText()));
                        updated.setItemMeta(m);
                    }
                    anvil.setItem(0, updated);
                }
            }
        }
    }

    public void handlePrepare(final @NotNull PrepareAnvilEvent event) {
        if (event.getView() instanceof AnvilView view) view.setRepairCost(0);
    }

    private @NotNull String plainText(final @NotNull ItemMeta meta) {
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(meta.displayName() == null ? net.kyori.adventure.text.Component.empty() : meta.displayName());
    }

    public enum ResponseAction {
        CLOSE, KEEP_OPEN, REPLACE_TEXT
    }

    public record AnvilResponse(@NotNull ResponseAction action, @Nullable String newText) {

        public static @NotNull AnvilResponse close() {
            return new AnvilResponse(ResponseAction.CLOSE, null);
        }

        public static @NotNull AnvilResponse keepOpen() {
            return new AnvilResponse(ResponseAction.KEEP_OPEN, null);
        }

        public static @NotNull AnvilResponse replaceText(final @NotNull String newText) {
            return new AnvilResponse(ResponseAction.REPLACE_TEXT, newText);
        }
    }
}
