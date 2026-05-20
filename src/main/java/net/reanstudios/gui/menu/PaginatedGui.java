package net.reanstudios.gui.menu;

import de.flamesmp.api.gui.component.GuiButton;
import de.flamesmp.api.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class PaginatedGui extends Gui {

    protected final List<ItemStack> items = new ArrayList<>();
    protected final List<Consumer<InventoryClickEvent>> handlers = new ArrayList<>();
    protected final int[] contentSlots;
    protected final int previousSlot;
    protected final int nextSlot;
    protected int currentPage;

    protected @Nullable ItemStack previousButton;
    protected @Nullable ItemStack nextButton;
    protected @Nullable ItemStack filler;

    protected PaginatedGui(final int size, final @NotNull String title, final int @NotNull [] contentSlots, final int previousSlot, final int nextSlot) {
        super(size, title);
        this.contentSlots = contentSlots;
        this.previousSlot = previousSlot;
        this.nextSlot = nextSlot;
    }

    public void addItem(final @NotNull ItemStack item, final @NotNull Consumer<InventoryClickEvent> handler) {
        items.add(item);
        handlers.add(handler);
    }

    public void addItem(final @NotNull ItemStack item) {
        addItem(item, e -> {});
    }

    public void previousButton(final @NotNull ItemStack item) {
        this.previousButton = item;
    }

    public void nextButton(final @NotNull ItemStack item) {
        this.nextButton = item;
    }

    public void filler(final @NotNull ItemStack filler) {
        this.filler = filler;
    }

    public int totalPages() {
        return Math.max(1, (int) Math.ceil((double) items.size() / contentSlots.length));
    }

    public void render() {
        for (final int slot : contentSlots) inventory.setItem(slot, null);
        buttons.clear();

        if (filler != null) {
            for (int i = 0; i < inventory.getSize(); i++) {
                if (inventory.getItem(i) == null) inventory.setItem(i, filler);
            }
        }

        final int start = currentPage * contentSlots.length;
        for (int i = 0; i < contentSlots.length; i++) {
            final int index = start + i;
            if (index >= items.size()) {
                inventory.setItem(contentSlots[i], filler);
                continue;
            }
            setButton(contentSlots[i], items.get(index), handlers.get(index));
        }

        if (currentPage > 0) {
            setButton(previousSlot, previousButton != null ? previousButton : defaultPrevious(), e -> {
                currentPage--;
                render();
            });
        } else if (filler != null) {
            inventory.setItem(previousSlot, filler);
        }

        if (currentPage < totalPages() - 1) {
            setButton(nextSlot, nextButton != null ? nextButton : defaultNext(), e -> {
                currentPage++;
                render();
            });
        } else if (filler != null) {
            inventory.setItem(nextSlot, filler);
        }
    }

    @Override
    public void open(final @NotNull Player player) {
        render();
        super.open(player);
    }

    public void clearItems() {
        items.clear();
        handlers.clear();
        currentPage = 0;
    }

    private @NotNull ItemStack defaultPrevious() {
        return ItemBuilder.of(Material.ARROW).name("<gray>« Previous").build();
    }

    private @NotNull ItemStack defaultNext() {
        return ItemBuilder.of(Material.ARROW).name("<gray>Next »").build();
    }
}
