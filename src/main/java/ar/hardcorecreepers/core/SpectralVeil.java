package ar.hardcorecreepers.core;

import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** One pool per player and world. A replacement chestplate never supplies a free refill. */
public final class SpectralVeil {
    private static final ResourceKey<Enchantment> POWER = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.parse("hc5core:velo_espectral"));
    private static final String HP = "veilHealth", READY = "veilReady";
    private record Display(int rank, float hp) {}
    private static final WeakHashMap<ServerPlayer,Display> sent = new WeakHashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(SpectralVeil::tick);
        bus.addListener(EventPriority.LOWEST, SpectralVeil::absorb);
        bus.addListener(EventPriority.LOWEST, SpectralVeil::kill);
    }

    private static int rank(ServerPlayer p) {
        var armor = p.getItemBySlot(EquipmentSlot.CHEST);
        if (!armor.isEnchanted()) return 0;
        var power = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(POWER);
        return Math.min(3,armor.getTagEnchantments().getLevel(power));
    }

    public static int hearts(int rank) {
        return switch (rank) {
            case 1 -> 2;
            case 2 -> 3;
            case 3 -> 5;
            default -> 0;
        };
    }

    static float health(ServerPlayer p,int rank) {
        var state = WorldEvents.get(p.server);
        var data = state.natural.player(p.getUUID());
        int capacity=hearts(rank);
        // Older saves recorded the rank. Their maximum was rank + 1 hearts.
        int best=data.contains("veilCapacity") ? data.getInt("veilCapacity") : data.getInt("veilRank")+1;
        if (!data.contains(HP) || best<capacity || data.getFloat(HP)>2*capacity) {
            float hp=data.contains(HP) ? data.getFloat(HP)+2*Math.max(0,capacity-best) : 2*capacity;
            data.putFloat(HP,Math.min(hp,2*capacity));
            data.putInt("veilCapacity",Math.max(best,capacity));
            data.remove("veilRank");
            state.setDirty();
        }
        return data.getFloat(HP);
    }

    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        int rank = rank(p);
        if (rank == 0) {
            if (sent.remove(p)!=null) Wind.veil(p,0,0);
            return;
        }
        float hp = health(p,rank);
        var last = sent.get(p);
        if (last == null || last.rank!=rank || last.hp!=hp) {
            Wind.veil(p,rank,hp);
            sent.put(p,new Display(rank,hp));
        }
    }

    private static void absorb(LivingDamageEvent.Pre e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getNewDamage()<=0
            || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        int rank = rank(p);
        if (rank==0) return;
        var state = WorldEvents.get(p.server);
        var data = state.natural.player(p.getUUID());
        float used = Math.min(health(p,rank),e.getNewDamage());
        if (used<=0) return;
        data.putFloat(HP,data.getFloat(HP)-used);
        e.setNewDamage(e.getNewDamage()-used);
        state.setDirty();
        p.playNotifySound(SoundEvents.AMETHYST_BLOCK_BREAK,SoundSource.PLAYERS,.42f,1.35f);
    }

    private static void kill(LivingDeathEvent e) {
        var src = e.getSource();
        if (!(src.getEntity() instanceof ServerPlayer p) || !(e.getEntity() instanceof Enemy)
            || !p.isAlive() || p.isSpectator() || p.isAlliedTo(e.getEntity())
            || e.getEntity() instanceof OwnableEntity pet && p.getUUID().equals(pet.getOwnerUUID())) return;
        if (!(src.is(DamageTypes.PLAYER_ATTACK) && src.getDirectEntity()==p)
            && !(src.getDirectEntity() instanceof AbstractArrow a && a.getOwner()==p && src.is(DamageTypeTags.IS_PROJECTILE))) return;
        int rank = rank(p);
        if (rank==0) return;
        var state = WorldEvents.get(p.server);
        var data = state.natural.player(p.getUUID());
        long now = p.server.overworld().getGameTime();
        if (now<data.getLong(READY)) return;
        float hp = health(p,rank);
        if (hp>=2*hearts(rank)) return;
        data.putFloat(HP,Math.min(hp+2,2*hearts(rank)));
        data.putLong(READY,now+60);
        state.setDirty();
        p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.75f,1.55f);
    }
}
