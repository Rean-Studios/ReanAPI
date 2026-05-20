package net.reanstudios.hook.impl;

import net.reanstudios.hook.Hook;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VaultHook implements Hook {

    private @Nullable Economy economy;

    @Override
    public @NotNull String name() {
        return "Vault";
    }

    @Override
    public boolean isAvailable() {
        return Bukkit.getPluginManager().getPlugin("Vault") != null;
    }

    @Override
    public void onEnable() {
        final RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp != null) economy = rsp.getProvider();
    }

    public boolean hasEconomy() {
        return economy != null;
    }

    public @Nullable Economy economy() {
        return economy;
    }

    public boolean has(final @NotNull OfflinePlayer player, final double amount) {
        return economy != null && economy.has(player, amount);
    }

    public boolean withdraw(final @NotNull OfflinePlayer player, final double amount) {
        return economy != null && economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    public boolean deposit(final @NotNull OfflinePlayer player, final double amount) {
        return economy != null && economy.depositPlayer(player, amount).transactionSuccess();
    }

    public double balance(final @NotNull OfflinePlayer player) {
        return economy == null ? 0.0 : economy.getBalance(player);
    }
}
