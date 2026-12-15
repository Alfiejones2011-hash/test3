package dev.lumen;

import com.google.gson.*;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

final class Config {
    static int profile = 1;
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lumen-" + profile + ".json"); }

    static void save() {
        JsonObject root = new JsonObject();
        for (Module m : Modules.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            for (var s : m.settings) o.addProperty(s.name, s.value);
            root.add(m.name, o);
        }
        try { Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(root)); }
        catch (Exception e) { System.err.println("Lumen: save failed: " + e); }
    }

    static void load() {
        if (!Files.exists(file())) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            for (Module m : Modules.ALL) {
                JsonObject o = root.getAsJsonObject(m.name);
                if (o == null) continue;
                m.key = o.get("key").getAsInt();
                for (var s : m.settings) if (o.has(s.name)) s.set(o.get(s.name).getAsDouble());
                m.setEnabled(o.get("enabled").getAsBoolean());
            }
        } catch (Exception e) { System.err.println("Lumen: load failed: " + e); }
    }
}
