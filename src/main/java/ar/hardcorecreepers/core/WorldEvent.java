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
    COLLAPSE("tempestad", "singularidad");

    private final String[] variants;
    WorldEvent(String... variants) { this.variants = variants; }
    public String id() { return name().toLowerCase(Locale.ROOT); }
    // Book packets used slot 7 for the retired preview. Never apply that request to Collapse.
    int packetId() { return this == COLLAPSE ? 8 : ordinal(); }
    static WorldEvent fromPacket(int id) {
        for (var event : values()) if (event.packetId() == id) return event;
        return null;
    }
    public boolean legendary() { return this == STORM || this == HORIZON; }
    // Collapse stays in the book and lab until its encounter is complete.
    public boolean global() { return legendary() || this == COLLAPSE; }
    public java.util.List<String> variants() {
        return java.util.List.of(variants);
    }
    double blastMultiplier(Balance mode) {
        if (mode == Balance.CUSTOM) return 1;
        return switch (this) {
            case SAND -> bonus(mode, 10, 15, 25);
            case FOREST -> bonus(mode, 5, 10, 20);
            case MIST, VISITORS, DEPTHS -> bonus(mode, 5, 10, 15);
            case STORM, COLLAPSE -> bonus(mode, 10, 15, 20);
            case HORIZON -> bonus(mode, 10, 20, 30);
        };
    }
    private static double bonus(Balance mode, int vanilla, int advanced, int hardcore) {
        return 1 + (mode == Balance.VANILLA ? vanilla : mode == Balance.ADVANCED ? advanced : hardcore) / 100.;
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
            case COLLAPSE -> "impacto_sismico";
        };
    }
    boolean followsBiome() { return this == SAND || this == FOREST || this == MIST; }

    boolean nightOnly() { return this == VISITORS || this == HORIZON || this == COLLAPSE; }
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
        return result;
    }
}
