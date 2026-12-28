package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;

/**
 * Open-air damage goals in hearts on Hard. Convert the reference loadouts to raw
 * damage before interpolation. Actual equipment, shields and difficulty are then
 * handled by the game. No curve depends on the victim's current or maximum HP.
 */
final class BlastCurves {
    private static final int[] DISTANCES = {1,3,4,5,6,7,8,10,12,13,14,15,16,18,20};
    private static final int[] COLLAPSE_DISTANCES = {1,3,5,10,15,20};

    // A featured encounter replaces the ordinary bonus. Custom server settings
    // remain an independent scalar and are never baked into the reference curve.
    static double bonus(Balance mode, Variant variant, WorldEvent encounter) {
        if (encounter != null && encounter.variants().contains(variant.getSerializedName()))
            return encounter.blastMultiplier(mode);
        if (mode != Balance.HARDCORE) return 1;
        return switch (variant) {
            case EMBOSCADOR, KAMIKAZE, FANTASMA -> 1.05;
            case DEMOLEDOR, CAZADOR, TEMPESTAD -> 1.10;
            case SINGULARIDAD -> 1.15;
            default -> 1;
        };
    }

    private enum Curve {
        NORMAL(
            new Anchor(1, 21, 9, 8.25, 3.16, 0.48),
            new Anchor(5, 21.3, 9, 8.36, 3.2, 0.49),
            new Anchor(6, 17, 7.5, 4, 1.7, 0.25),
            new Anchor(10, 18, 8, 4.5, 2, 0.25),
            new Anchor(15, 19, 8, 4.5, 2, 0.25),
            new Anchor(20, 11, 5, 3.7, 2, 0.2),
            new Anchor(25, 12, 5.5, 4, 2.4, 0.2),
            new Anchor(40, 14, 6, 4.5, 3.2, 0.25)),
        ACECHADOR(
            new Anchor(5, 27, 13, 9, 8, 4.5, 2, 0.55),
            new Anchor(6, 25, 9, 6.8, 5, 2.6, 1, 0.3),
            new Anchor(10, 26, 9.5, 7, 5.4, 3, 1.4, 0.3),
            new Anchor(15, 31, 12, 9, 6, 3.5, 1.5, 0.35),
            new Anchor(20, 15, 8, 6, 4.6, 2.5, 1, 0.2),
            new Anchor(25, 17, 10, 7.5, 5.5, 3, 1.2, 0.25),
            new Anchor(40, 22, 13, 10, 8, 5, 2.5, 0.3)),
        EMBOSCADOR(
            new Anchor(5, 33, 16, 11, 8.8, 5, 2.4, 0.65),
            new Anchor(6, 30, 12, 8.8, 6, 3.2, 1.5, 0.35),
            new Anchor(10, 31, 13, 9, 6.5, 3.5, 1.6, 0.35),
            new Anchor(15, 37, 15, 12, 8.5, 4.5, 2, 0.45),
            new Anchor(20, 18, 11, 8, 6, 3, 1.5, 0.25),
            new Anchor(25, 21, 13, 10, 7, 4, 2, 0.3),
            new Anchor(40, 29, 18, 15, 11, 7, 3, 0.4)),
        DEMOLEDOR(
            new Anchor(6, 66, 51, 44, 38, 32, 27, 23, 17, 11, 9, 8, 6.8, 5.8, 4.3, 3),
            new Anchor(10, 68, 52, 45, 39, 33, 28, 24, 18, 11.5, 9.5, 8, 7, 6, 4.5, 3.1),
            new Anchor(15, 79, 63, 55, 48, 42, 36, 30, 22, 15, 13, 11, 9, 7, 4.8, 3.2),
            new Anchor(20, 42, 34, 30, 27, 24, 21, 19, 15, 11, 9, 7, 5.5, 4.5, 3, 2),
            new Anchor(25, 51, 42, 37, 33, 30, 27, 24, 18, 13, 11, 9, 7, 5.5, 4, 2.5),
            new Anchor(40, 75, 62, 56, 51, 46, 41, 36, 26, 21, 19, 17, 15, 13, 10, 7)),
        KAMIKAZE(
            new Anchor(10, 28, 14, 11, 8.8, 7, 5.4, 4, 2.5, 0.3),
            new Anchor(15, 35, 19, 15, 12, 9, 7, 5, 3, 0.4),
            new Anchor(20, 17, 11, 9, 7.5, 6, 4.5, 3, 1.5, 0.2),
            new Anchor(25, 21, 14, 12, 10, 8, 6, 4, 2, 0.25),
            new Anchor(40, 32, 22, 19, 16, 13, 10, 7, 4, 0.3)),
        CAZADOR(
            new Anchor(15, 41, 22, 17, 13, 10, 7, 4, 0.5),
            new Anchor(20, 20, 13, 11, 8, 6, 4, 2, 0.25),
            new Anchor(25, 24, 16, 13, 10, 7, 5, 3, 0.3),
            new Anchor(40, 36, 25, 21, 17, 13, 10, 6, 0.5)),
        CORRUPTOR(
            new Anchor(15, 34, 17, 13, 10, 7, 5, 3, 0.45),
            new Anchor(20, 16, 10, 8, 6, 4, 2.5, 1.5, 0.2),
            new Anchor(25, 20, 13, 10, 8, 6, 4, 2, 0.2),
            new Anchor(40, 28, 19, 16, 13, 10, 7, 4, 0.4)),
        FANTASMA(
            new Anchor(20, 16, 9, 6, 4, 0.3),
            new Anchor(25, 19, 11, 8, 5, 0.4),
            new Anchor(40, 26, 15, 11, 8, 0.4)),
        TEMPESTAD(
            new Anchor(25, 35, 26, 22, 18, 16, 15, 14, 10, 7, 6, 5, 4, 3, 1.5, 0.2),
            new Anchor(40, 46, 36, 31, 26, 23, 21, 19, 15, 11, 9, 8, 7, 6, 3, 0.3)),
        SINGULARIDAD(
            new Anchor(25, 40, 30, 25, 19, 16, 14, 12, 8, 5, 3, 1.5, 0.7, 0.2),
            new Anchor(40, 54, 41, 34, 28, 24, 21, 18, 12, 8, 6, 4, 2, 0.25)),
        COLLAPSE_STORM(new Anchor(100, 56, 47, 39, 25, 15, 7)),
        COLLAPSE_VOID(new Anchor(100, 68, 57, 48, 30, 17, 6)),
        COLLAPSE_CHARGED(new Anchor(100, 78, 71, 64, 46, 29, 22)),
        HARDCORE_CHARGED(new Anchor(50, 26, 23, 19, 11, 6, 4.5));

        final Anchor[] stages;
        Curve(Anchor... stages) { this.stages = stages; }
    }

    private record Anchor(int day, double... hearts) {
        double at(double distance, int[] blocks, double reach) {
            if (distance <= 1) return hearts[0];
            for (int i = 1; i < hearts.length; i++) {
                if (distance <= blocks[i]) {
                    double t = (distance - blocks[i-1]) / (blocks[i] - blocks[i-1]);
                    return hearts[i-1] + (hearts[i] - hearts[i-1]) * t;
                }
            }
            // The last target can be inside the blast (e.g. the charged 48-block burst).
            int last = hearts.length - 1;
            return hearts[last] * Math.max(0, (reach + 1 - distance) / (reach + 1 - blocks[last]));
        }

        double raw(Balance mode, String id, int defaultPercent, double distance, int[] blocks, double reach,
                   int liveDay, boolean specialist) {
            double scale = switch (mode) {
                case VANILLA -> .55;
                case ADVANCED -> .78;
                default -> 1;
            };
            // Undo the default multiplier at this milestone only. The live multiplier
            // still applies once, including custom config and growth past the final day.
            int base = (int)Math.round(defaultPercent * mode.damage(id));
            int points = Growth.points(day, mode.rate, mode.cap);
            double progress = Growth.fraction(points, WorldDays.unlock(id), mode.rate, mode.cap);
            int percent = (int)Math.round(base * (1 + mode.growth.damage() * progress / 100));
            double hp = at(distance, blocks, reach) * scale * 200 / percent;
            // Charged Hardcore targets use four Blast IV pieces and a raised
            // Bulwark V. Invert the reference set only, regardless of actual gear.
            if (specialist) {
                hp /= .36 * WorldEvent.COLLAPSE.blastMultiplier(mode);
                // Keep 70% of subsequent growth, leaving a narrow survival margin at day 150.
                double live = Growth.fraction(Growth.points(liveDay, mode.rate, mode.cap),
                    WorldDays.unlock(id), mode.rate, mode.cap);
                int now = (int)Math.round(base * (1 + mode.growth.damage() * live / 100));
                if (now > percent) hp *= .70 + .30 * percent / now;
            }
            // Reference sets: iron, diamond, netherite, then netherite Protection IV.
            if (day >= 20) hp /= .36;
            double armor = day <= 5 ? 15 : 20;
            double divisor = day <= 5 ? 2 : day <= 10 ? 4 : 5;
            // Invert the two branches of vanilla armor absorption and Hard's 1.5x.
            double b = (25 - armor) * divisor;
            double quadratic = (Math.sqrt(b*b + 100 * divisor * hp) - b) / 2;
            return Math.max(quadratic, hp / (1 - armor / 125)) / 1.5 / (specialist ? .60 : 1);
        }
    }

    // A round trip through Minecraft's float armor math can leave a few millionths
    // of an HP on exactly lethal hits. Only snap within floating-point noise.
    static float finalHit(double damage) {
        float hit = (float)damage;
        float nearest = Math.round(hit);
        return nearest > 0 && Math.abs(hit - nearest) <= 4 * Math.ulp(nearest) ? nearest : hit;
    }

    static float damage(VariantProfiles profiles, Variant variant, int day, float power,
                        double distance, float raw, boolean collapse, boolean charged) {
        if (raw <= 0 || power <= 0 || distance > 2 * power) return 0;
        String id = variant.getSerializedName();
        boolean specialist = collapse && charged && variant == Variant.SINGULARIDAD && profiles.balance == Balance.HARDCORE;
        var curve = specialist ? Curve.HARDCORE_CHARGED : !collapse ? Curve.valueOf(variant.name()) : variant == Variant.TEMPESTAD
            ? Curve.COLLAPSE_STORM : charged ? Curve.COLLAPSE_CHARGED : Curve.COLLAPSE_VOID;
        int[] blocks = collapse ? COLLAPSE_DISTANCES : DISTANCES;
        boolean singularity = variant == Variant.SINGULARIDAD;
        float reference = profiles.defaultPower(id) * (variant == Variant.TEMPESTAD ? 2 : 1);
        if (collapse) reference = GlobalCombat.power(reference, singularity, charged);
        double reach = reference * 2;
        double position = distance * reference / power;
        int percent = profiles.defaultDamagePercent(id);
        Anchor lo = curve.stages[0], hi = lo;
        for (Anchor stage : curve.stages) {
            hi = stage;
            if (day <= stage.day) break;
            lo = stage;
        }
        double hit = lo.raw(profiles.balance, id, percent, position, blocks, reach, day, specialist);
        if (lo != hi) {
            double t = (double)(day - lo.day) / (hi.day - lo.day);
            hit += (hi.raw(profiles.balance, id, percent, position, blocks, reach, day, specialist) - hit) * t;
        }
        // Preserve configured power, charging, and the original exposure after cover penetration.
        double impact = 1 - distance / (2 * power);
        double open = 1 + (impact * impact + impact) * 7 * power;
        return (float)(hit * power / reference * raw / open);
    }

    private BlastCurves() {}
}
