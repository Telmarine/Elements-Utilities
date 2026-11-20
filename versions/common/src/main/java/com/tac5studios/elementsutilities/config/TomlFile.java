package com.tac5studios.elementsutilities.config;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import com.tac5studios.elementsutilities.ElementsUtilities;
import net.neoforged.fml.loading.FMLPaths;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A hand-written TOML file in config/elements_utilities/.
 * The first time, the default file (with all its comments) is copied out of the mod jar.
 * After that the server owner's copy is read and never rewritten.
 * Keys missing from the owner's copy (added in a later version) fall back to the jar's default.
 */
public class TomlFile {

    private final String name;
    private Config data = Config.inMemory();
    private Config defaults = Config.inMemory();

    public TomlFile(String name) {
        this.name = name;
    }

    public Path path() {
        return FMLPaths.CONFIGDIR.get().resolve(ElementsUtilities.MOD_ID).resolve(name);
    }

    /** Copy the default if missing, then read the file. Returns false if it could not be read. */
    public boolean load() {
        defaults = readDefaults();
        Path p = path();
        try {
            if (!Files.exists(p)) {
                Files.createDirectories(p.getParent());
                try (InputStream in = jarDefault()) {
                    if (in == null) throw new IllegalStateException("default " + name + " missing from the jar");
                    Files.copy(in, p);
                }
            }
            // Parsed straight from the file: some night-config versions can't copy a loaded file config.
            try (java.io.Reader in = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                data = new TomlParser().parse(in);
            }
            return true;
        } catch (Exception e) {
            ElementsUtilities.LOGGER.error("[Utilities] Could not read {}. Using built-in defaults.", p, e);
            data = Config.inMemory();
            return false;
        }
    }

    private InputStream jarDefault() {
        return ElementsUtilities.class.getResourceAsStream("/defaults/" + name);
    }

    private Config readDefaults() {
        try (InputStream in = jarDefault()) {
            if (in == null) return Config.inMemory();
            return new TomlParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (Exception e) {
            ElementsUtilities.LOGGER.error("[Utilities] Built-in {} could not be read.", name, e);
            return Config.inMemory();
        }
    }

    private Object value(String key) {
        Object v = data.get(key);
        return v != null ? v : defaults.get(key);
    }

    public String str(String key, String def) {
        return value(key) instanceof String s ? s : def;
    }

}
