package ar.hardcorecreepers.core;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.joml.Vector3f;

/** A single compact packet paints a whole contracting ring on each tracking client. */
record GravityWave(int entity, int radius, int tick, float progress, boolean expanding) implements CustomPacketPayload {
    private static final Type<GravityWave> TYPE = new Type<>(ResourceLocation.parse("hc5core:gravity_wave"));
    private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(.47f,.16f,1), 1.35f);
    private static final DustParticleOptions LIGHT = new DustParticleOptions(new Vector3f(.89f,.78f,1), 1.1f);

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GravityWave::entity, ByteBufCodecs.VAR_INT, GravityWave::radius,
            ByteBufCodecs.VAR_INT, GravityWave::tick, ByteBufCodecs.FLOAT, GravityWave::progress,
            ByteBufCodecs.BOOL, GravityWave::expanding, GravityWave::new),
            (wave, ctx) -> {
                if (ctx.player().level().getEntity(wave.entity) instanceof Creeper c) wave.paint(c);
            });
    }

    private void paint(Creeper c) {
        ar.hardcorecreepers.core.client.SingularityCharge.update(c, tick, progress);
        float amount = BlastPreferences.of(CreeperBlast.Variant.SINGULARIDAD).amount();
        if (amount <= 0) return;
        double r = expanding ? radius : radius * (1 - tick % 24 / 24.0);
        int points = Math.max(8, Math.round((float)(12 + r * 2.4) * amount));
        for (int i = 0; i < points; i++) {
            double a = i * Math.TAU / points + tick * .12;
            double d = i % 4 == 0 ? .6 + progress * 1.25 : r;
            double h = i % 4 == 0 ? c.getBbHeight() * .52 + Math.sin(a + tick * .15) * .4 : .18;
            c.level().addParticle(i % 4 == 0 || progress > .8 ? LIGHT : VIOLET,
                c.getX() + Math.cos(a)*d, c.getY()+h, c.getZ()+Math.sin(a)*d, 0, 0, 0);
        }
    }

    @Override public Type<GravityWave> type() { return TYPE; }
}
