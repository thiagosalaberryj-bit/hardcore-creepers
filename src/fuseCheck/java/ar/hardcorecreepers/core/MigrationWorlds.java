package ar.hardcorecreepers.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;

/** Minimal Overworld inputs. The server generates terrain and level.dat on first boot. */
public final class MigrationWorlds {
    private static final String OBJECTIVE = "hc4.sys";

    public static void main(String[] args) throws IOException {
        var root = Files.createTempDirectory(Path.of(args[0]), "migration-");
        write(root, "offset", Map.of("#progress_ticks", 100));
        write(root, "cap", Map.of("#cap_active", 1, "#cap_ticks", 700, "#d", 250));
        write(root, "current", Map.of("#progress_ticks", 1333434, "#progress_from_zero", 1,
            "#daily_calendar", 1, "#calendar_day", 56));
        System.out.println("Migration worlds: " + root);
    }

    private static void write(Path root, String name, Map<String, Integer> scores) throws IOException {
        var folder = Files.createDirectories(root.resolve(name).resolve("world/data"));
        var objective = new CompoundTag();
        objective.putString("Name", OBJECTIVE);
        objective.putString("DisplayName", "\"" + OBJECTIVE + "\"");
        objective.putString("CriteriaName", "dummy");
        objective.putString("RenderType", "integer");
        var objectives = new ListTag();
        objectives.add(objective);
        var entries = new ListTag();
        scores.forEach((key, value) -> {
            var entry = new CompoundTag();
            entry.putString("Name", key);
            entry.putString("Objective", OBJECTIVE);
            entry.putInt("Score", value);
            entry.putBoolean("Locked", true);
            entries.add(entry);
        });
        var data = new CompoundTag();
        data.put("Objectives", objectives);
        data.put("PlayerScores", entries);
        data.put("Teams", new ListTag());
        var file = new CompoundTag();
        file.putInt("DataVersion", 3955); // Minecraft 1.21.1 scoreboard format
        file.put("data", data);
        NbtIo.writeCompressed(file, folder.resolve("scoreboard.dat"));
    }
}
