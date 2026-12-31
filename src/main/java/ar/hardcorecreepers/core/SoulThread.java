package ar.hardcorecreepers.core;

import java.util.HashMap;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class SoulThread {
    public static final int LOOKAHEAD = 10;
    public static final int TOGGLE=0, PAUSE=1, RESUME=2, NEW=3, ERASE=4;
    private static final ResourceKey<Enchantment> POWER = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.parse("hc5core:hilo_de_almas"));
    private static final WeakHashMap<ServerPlayer, Path> active = new WeakHashMap<>();

    private record Action(int id) implements CustomPacketPayload {
        static final Type<Action> TYPE = new Type<>(ResourceLocation.parse("hc5core:thread"));
        public Type<Action> type() { return TYPE; }
    }

    static void network(PayloadRegistrar net) {
        net.playToServer(Action.TYPE, StreamCodec.composite(ByteBufCodecs.VAR_INT, Action::id, Action::new),
            (a, ctx) -> { if (ctx.player() instanceof ServerPlayer p) control(p,a.id); });
    }

    public static void request(int id) { PacketDistributor.sendToServer(new Action(id)); }
    public static int limit(int rank) { return 1024 << Math.clamp(rank,1,3); }

    public static int rank(Player p) {
        var helmet = p.getItemBySlot(EquipmentSlot.HEAD);
        if (!helmet.isEnchanted()) return 0;
        return helmet.getTagEnchantments().getLevel(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(POWER));
    }

    // Only the positions are saved. A session builds its own lookup table to trim loops in O(removed steps).
    static final class Path {
        final String dimension;
        final ListTag points;
        private record Step(int index, double length) {}
        private final HashMap<Long,Step> index = new HashMap<>();
        boolean guide, full, blocked, returning;
        double length;
        BlockPos last;

        Path(String dimension, ListTag points) {
            this.dimension=dimension;
            this.points=points;
            for (int i=0;i<points.size();i++) {
                var at = point(i);
                if (i>0) length+=Math.sqrt(point(i-1).distSqr(at));
                index.put(at.asLong(),new Step(i,length));
            }
        }

        void toggleGuide() {
            guide = !guide;
            returning = guide && length >= 256 && !full;
        }

        BlockPos point(int i) { return BlockPos.of(((LongTag)points.get(i)).getAsLong()); }
        BlockPos end() { return point(points.size()-1); }

        boolean record(BlockPos at, int max) {
            Step found = index.get(at.asLong());
            if (found != null) {
                while (points.size()>found.index+1) {
                    var removed=end();
                    points.remove(points.size()-1);
                    index.remove(removed.asLong());
                }
                // Restore the original prefix exactly, even after a long diagonal detour.
                length=found.length;
                full=false;
                return true;
            }
            if (full) return false;
            double next=length+(points.isEmpty()?0:Math.sqrt(at.distSqr(end())));
            if (next>max+1e-6) { full=true; return false; }
            index.put(at.asLong(),new Step(points.size(),next));
            points.add(LongTag.valueOf(at.asLong()));
            length=next;
            return true;
        }
    }

    private static void tell(ServerPlayer p, String id, Object... args) {
        p.displayClientMessage(Component.translatable("hc5core.thread."+id,args),false);
    }

    private static void stop(ServerPlayer p, String reason) {
        if (active.remove(p)!=null) {
            Wind.signal(p,Wind.THREAD,-1,Vec3.ZERO);
            if (reason!=null) tell(p,reason);
        }
    }

    static void control(ServerPlayer p, int command) {
        if (!p.isAlive() || p.isSpectator() || command<TOGGLE || command>ERASE) return;
        int rank=rank(p);
        if (rank==0) { tell(p,"helmet"); return; }
        var world=WorldEvents.get(p.server);
        var routes=EventCalendar.section(world.natural.player(p.getUUID()),"routes");
        String dim=p.level().dimension().location().toString();
        var points=routes.getList(dim,Tag.TAG_LONG);
        var path=active.get(p);
        if (path!=null && !path.dimension.equals(dim)) { stop(p,null); path=null; }
        if (command==ERASE) {
            stop(p,null);
            routes.remove(dim);
            world.setDirty();
            tell(p,"erased");
            return;
        }
        if (command==PAUSE) { stop(p,null); tell(p,"paused"); return; }
        if (command==RESUME && points.isEmpty()) { tell(p,"empty"); return; }
        int max=limit(rank);
        var at=p.blockPosition();
        if (command==NEW || points.isEmpty()) {
            if (!p.onGround()) { tell(p,"ground"); return; }
            stop(p,null);
            path=new Path(dim,new ListTag());
            path.record(at,max);
            routes.put(dim,path.points);
            world.setDirty();
            tell(p,"marked",max);
        } else if (path==null) {
            path=new Path(dim,points);
            if (!path.index.containsKey(at.asLong())) {
                var end=path.end();
                tell(p,"return",end.getX(),end.getY(),end.getZ());
                return;
            }
            path.record(at,max);
            world.setDirty();
            tell(p,"record",Math.max(0,max-(int)Math.ceil(path.length)));
        } else if (command==RESUME) {
            tell(p,path.guide?"guide":"record",Math.max(0,max-(int)Math.ceil(path.length)));
            return;
        } else if (command==TOGGLE) {
            path.toggleGuide();
            if (path.returning && !EventGoal.learned(p, WorldEvent.DEPTHS)) path.returning = false;
            if (!path.guide) Wind.signal(p,Wind.THREAD,-1,Vec3.ZERO);
            tell(p,path.guide?"guide":"record",Math.max(0,max-(int)Math.ceil(path.length)));
            return;
        }
        path.last=at;
        active.put(p,path);
    }

    static void teleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent e) {
        // Even a short pearl or command can cross a wall. Resume on a recorded block.
        if (e.getEntity() instanceof ServerPlayer p) stop(p,"paused");
    }

    static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var path=active.get(p);
        if (path==null) return;
        int rank=rank(p);
        var at=p.blockPosition();
        if (rank==0 || !p.isAlive() || p.isSpectator() || !p.level().dimension().location().toString().equals(path.dimension)
            || path.last.distSqr(at)>16) { stop(p,"paused"); return; }
        if (p.isPassenger() || p.isFallFlying() || p.getAbilities().flying || !BestiaryGoals.eligible(p))
            path.returning = false;
        if (!at.equals(path.last)) {
            path.last=at;
            double before=path.length;
            int max=limit(rank);
            boolean wasFull=path.full;
            if (path.record(at,max)) {
                WorldEvents.get(p.server).setDirty();
                if (path.points.size()==1 && before>0) {
                    if (path.returning) EventGoal.RETURN.mastery(p);
                    stop(p,"arrived");
                    return;
                }
                if (wasFull || before<max*.80 && path.length>=max*.80 || before<max*.95 && path.length>=max*.95)
                    tell(p,"left",Math.max(0,max-(int)Math.ceil(path.length)));
            } else if (!wasFull) tell(p,"full",path.end().getX(),path.end().getY(),path.end().getZ());
        }
        if (path.guide && !path.full && p.tickCount%6==0) guide(p,path);
    }

    private static void guide(ServerPlayer p, Path path) {
        var level=p.serverLevel();
        int sent=0;
        boolean blocked=false;
        double distance=0;
        for (int i=path.points.size()-2;i>=0 && sent<LOOKAHEAD;i--) {
            var at=path.point(i);
            distance+=Math.sqrt(at.distSqr(path.point(i+1)));
            if (distance>LOOKAHEAD) break;
            if (!level.getBlockState(at).getCollisionShape(level,at).isEmpty()
                || !level.getBlockState(at.above()).getCollisionShape(level,at.above()).isEmpty()
                || Math.abs(at.getY()-path.point(i+1).getY())>1) { blocked=true; break; }
            if (level.getBlockState(at.below()).getCollisionShape(level,at.below()).isEmpty()) {
                if (i==0 || Math.abs(at.getY()-p.getBlockY())>=3 || level.isEmptyBlock(at.below(2))) {
                    blocked=true;
                    break;
                }
                continue;
            }
            var mark=Vec3.atBottomCenterOf(at).add(0,.16,0);
            if (level.clip(new ClipContext(p.getEyePosition(),mark,ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS) break;
            Wind.signal(p,Wind.THREAD,sent++,mark);
        }
        if (blocked && !path.blocked) tell(p,"blocked");
        path.blocked=blocked;
        if (sent==0) Wind.signal(p,Wind.THREAD,-1,Vec3.ZERO);
    }

    private SoulThread() {}
}
