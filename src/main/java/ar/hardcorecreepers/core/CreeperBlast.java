package ar.hardcorecreepers.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Travels in the original explosion packet, even when block damage is disabled. */
public record CreeperBlast(Variant variant, float power, int burst) implements ParticleOptions {
    public static final int NORMAL_BURST=0, BLUE_BURST=1, ELECTRIC_BURST=2, SAND_BURST=3;
    public boolean collapseBurst() { return burst==BLUE_BURST || burst==ELECTRIC_BURST; }
    public boolean electric() { return burst==ELECTRIC_BURST; }
    public enum Variant implements StringRepresentable {
        NORMAL, ACECHADOR, EMBOSCADOR, DEMOLEDOR, CAZADOR, KAMIKAZE, FANTASMA, CORRUPTOR, TEMPESTAD, FLASHBANG, SINGULARIDAD;

        private final String id = name().toLowerCase(Locale.ROOT);
        private final String tag = "hc4_" + id;
        private static final Variant[] ALL = values();

        public static Variant of(Set<String> tags) {
            for (Variant variant : ALL) if (tags.contains(variant.tag)) return variant;
            return NORMAL;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    private static final MapCodec<CreeperBlast> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
        StringRepresentable.fromEnum(Variant::values).fieldOf("variant").forGetter(CreeperBlast::variant),
        Codec.floatRange(1, 64).fieldOf("power").forGetter(CreeperBlast::power),
        Codec.intRange(0,SAND_BURST).optionalFieldOf("burst", 0).forGetter(CreeperBlast::burst)
    ).apply(builder, CreeperBlast::new));
    private static final StreamCodec<RegistryFriendlyByteBuf, CreeperBlast> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.idMapper(i -> Variant.values()[i], Variant::ordinal), CreeperBlast::variant,
        ByteBufCodecs.FLOAT, CreeperBlast::power, ByteBufCodecs.VAR_INT, CreeperBlast::burst, CreeperBlast::new);
    private static final DeferredRegister<ParticleType<?>> TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, "hc5core");
    public static final Supplier<ParticleType<CreeperBlast>> TYPE = TYPES.register("creeper_blast",
        () -> new ParticleType<CreeperBlast>(true) {
            @Override
            public MapCodec<CreeperBlast> codec() {
                return CODEC;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, CreeperBlast> streamCodec() {
                return STREAM_CODEC;
            }
        });

    public static final Supplier<SimpleParticleType> HORIZON = TYPES.register("event_horizon",
        () -> new SimpleParticleType(true));

    static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    public static CreeperBlast fromTags(Set<String> tags, float power) {
        return new CreeperBlast(Variant.of(tags), power, NORMAL_BURST);
    }

    @Override
    public ParticleType<CreeperBlast> getType() {
        return TYPE.get();
    }
}
