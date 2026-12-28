package ar.hardcorecreepers.core;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.joml.Vector3f;

/** One packet per wave. Styles 0 and 1 keep the former boolean's wire values. */
record GravityWave(int entity, int radius, int tick, float progress, int style) implements CustomPacketPayload {
    static final int NORMAL=0, HORIZON=1, COLLAPSE=2, CHARGED=3;
    private static final Type<GravityWave> TYPE = new Type<>(ResourceLocation.parse("hc5core:gravity_wave"));
    private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(.47f,.16f,1), 1.35f);
    private static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(.15f,.7f,1),1.55f);
    private static final DustParticleOptions CYAN = new DustParticleOptions(new Vector3f(.58f,.97f,1),1.8f);
    private static final DustParticleOptions LIGHT = new DustParticleOptions(new Vector3f(.89f,.78f,1), 1.1f);

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GravityWave::entity, ByteBufCodecs.VAR_INT, GravityWave::radius,
            ByteBufCodecs.VAR_INT, GravityWave::tick, ByteBufCodecs.FLOAT, GravityWave::progress,
            ByteBufCodecs.VAR_INT, GravityWave::style, GravityWave::new),
            (wave, ctx) -> {
                if (ctx.player().level().getEntity(wave.entity) instanceof Creeper c) wave.paint(c);
            });
    }

    private void paint(Creeper c) {
        ar.hardcorecreepers.core.client.SingularityCharge.update(c, tick, progress);
        float amount = BlastPreferences.of(CreeperBlast.Variant.SINGULARIDAD).amount();
        if (amount <= 0) return;
        double r = style!=NORMAL ? radius : radius * (1 - tick % 24 / 24.0);
        boolean collapse=style==COLLAPSE || style==CHARGED;
        if (collapse) ar.hardcorecreepers.core.client.SingularityCharge.rim(c,radius,amount,progress,style==CHARGED);
        ar.hardcorecreepers.core.client.SingularityCharge.spiral(c,radius,amount,tick,progress,style==CHARGED);
        int points = Math.max(8, Math.round((float)(12 + r * 2.4) * amount));
        for (int i = 0; i < points; i++) {
            double a = i * Math.TAU / points + tick * .12;
            double d = i % 4 == 0 ? .6 + progress * 1.25 : r;
            double h = i % 4 == 0 ? c.getBbHeight() * .52 + Math.sin(a + tick * .15) * .4 : .18;
            c.level().addParticle(style==CHARGED ? (i%4==0 ? CYAN : BLUE) : (i%4==0 || progress>.8 ? LIGHT : VIOLET),
                c.getX() + Math.cos(a)*d, c.getY()+h, c.getZ()+Math.sin(a)*d, 0, 0, 0);
        }
    }

    @Override public Type<GravityWave> type() { return TYPE; }
}
