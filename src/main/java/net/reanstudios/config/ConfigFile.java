package net.reanstudios.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;

public class ConfigFile {

    private final Plugin plugin;
    private final String name;
    private final File file;
    private FileConfiguration config;

    public ConfigFile(final @NotNull Plugin plugin, final @NotNull String name) {
        this.plugin = plugin;
        this.name = name.endsWith(".yml") ? name : name + ".yml";
        this.file = new File(plugin.getDataFolder(), this.name);
        load();
    }

    public final void load() {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();

        if (!file.exists()) {
            try (final InputStream in = plugin.getResource(name)) {
                if (in != null) {
                    plugin.saveResource(name, false);
                } else {
                    file.createNewFile();
                }
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to create config: " + name, e);
            }
        }

        config = YamlConfiguration.loadConfiguration(file);

        try (final InputStream defaults = plugin.getResource(name)) {
            if (defaults != null) {
                final YamlConfiguration def = YamlConfiguration.loadConfiguration(new InputStreamReader(defaults, StandardCharsets.UTF_8));
                config.setDefaults(def);
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Failed to load defaults for: " + name, e);
        }
    }

    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save config: " + name, e);
        }
    }

    public void reload() {
        load();
    }

    public @NotNull FileConfiguration raw() {
        return config;
    }

    public @NotNull File file() {
        return file;
    }

    public @NotNull String name() {
        return name;
    }
}
