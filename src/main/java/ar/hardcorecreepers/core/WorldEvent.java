package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.Locale;
import java.util.function.ToIntFunction;

/** Stable IDs in saves, commands and translations. The event-specific effects are separate. */
public enum WorldEvent {
    SAND("demoledor", "kamikaze"),
    FOREST("acechador", "emboscador"),
    MIST("corruptor", "cazador"),
    VISITORS("fantasma"),
    DEPTHS("flashbang", "fantasma"),
    STORM("tempestad"),
    HORIZON("singularidad"),
    MOON(),
    COLLAPSE("tempestad", "singularidad");

    private final String[] variants;
    WorldEvent(String... variants) { this.variants = variants; }
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public boolean legendary() { return this == STORM || this == HORIZON; }
    // Keep previews in the book and lab, but never spend a natural slot on them.
    boolean playable() { return this != MOON && this != COLLAPSE; }
    public boolean global() { return legendary() || this == MOON || this == COLLAPSE; }
    public java.util.List<String> variants() {
        return this == MOON ? java.util.List.of("tempestad", "corruptor", "cazador", "fantasma", "kamikaze")
            : java.util.List.of(variants);
    }
    public String power() {
        return switch (this) {
            case SAND -> "vendaval";
            case FOREST -> "zancada";
            case MIST -> "estela_toxica";
            case VISITORS -> "velo_espectral";
            case DEPTHS -> "hilo_de_almas";
            case STORM -> "cadena_de_tormenta";
            case HORIZON -> "dominio_gravitatorio";
            case MOON -> "filo_lunar";
            case COLLAPSE -> "impacto_sismico";
        };
    }
    boolean followsBiome() { return this == SAND || this == FOREST || this == MIST; }

    boolean nightOnly() { return this == VISITORS || this == HORIZON || this == MOON || this == COLLAPSE; }
    boolean fits(boolean night) {
        if (nightOnly()) return night;
        return !night || this != SAND && this != STORM;
    }

    static WorldEvent find(String id) {
        for (var e : values()) if (e.id().equals(id)) return e;
        return null;
    }

    static EnumSet<WorldEvent> unlocked(int day, ToIntFunction<String> unlock, EnumSet<WorldEvent> allowed) {
        var result = allowed.clone();
        for (var e : allowed) {
            for (var v : e.variants) {
                int first = unlock.applyAsInt(v);
                if (first <= 0 || day < first + (e.legendary() ? 3 : 0)) result.remove(e);
            }
        }
        if (day < 50 || !result.contains(STORM) || !result.contains(HORIZON)) result.remove(COLLAPSE);
        int colors = 0;
        for (var v : new String[]{"tempestad", "corruptor", "cazador", "fantasma", "kamikaze"}) {
            int first = unlock.applyAsInt(v);
            if (first > 0 && day >= first) colors++;
        }
        result.remove(MOON);
        if (allowed.contains(MOON) && day >= 30 && colors >= 2 && result.size() >= 2) result.add(MOON);
        return result;
    }
}
