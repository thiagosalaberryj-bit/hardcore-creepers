package ar.hardcorecreepers.core;

import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One non-saving carrier per clump. Only the reserved cells own the blocks. */
public final class PulseIsland extends Entity {
    private static final EntityDataAccessor<CompoundTag> SHAPE=SynchedEntityData.defineId(
        PulseIsland.class,EntityDataSerializers.COMPOUND_TAG);
    private static final SoundEvent IMPACT=SoundEvent.createVariableRangeEvent(
        ResourceLocation.parse("hc5core:collapse.island"));
    static final int RISE=42, FALL=19, MAX_HEIGHT=19, MAX_BLOCKS=128;
    private BlockPos home;
    private final Map<BlockPos,BlockState> blocks=new LinkedHashMap<>();
    private BooleanSupplier active;
    private long start;
    int height,hold;
    float pitch;
    boolean landed;
    private boolean carrying;
    private final Set<UUID> crushed=new HashSet<>();
    static final int COUNT=18;
    static boolean due(int remaining) { return remaining>=30 && remaining%30==0; }

    PulseIsland(EntityType<PulseIsland> type,Level level) {
        super(type,level);
        noPhysics=true;
        setInvulnerable(true);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(SHAPE,new CompoundTag()); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    public int[] shape() { return entityData.get(SHAPE).getIntArray("blocks"); }
    Map<BlockPos,BlockState> originals() { return Collections.unmodifiableMap(blocks); }
    int duration() { return RISE+hold+FALL; }

    static void pulse(ServerLevel level,EventCalendar clock) {
        long serial=clock.serial();
        BooleanSupplier live=()->clock.serial()==serial && clock.combat()==WorldEvent.COLLAPSE;
        pulse(level,live,false);
    }

    static void horizon(ServerLevel level,EventCalendar clock) {
        long serial=clock.serial();
        pulse(level,()->clock.serial()==serial && clock.horizonPhase()>0,true);
    }

    private static void pulse(ServerLevel level,BooleanSupplier live,boolean small) {
        var groups=new ArrayList<BlockPos>();
        for (var player:level.players()) {
            if (!HorizonField.eligible(player)
                || groups.stream().anyMatch(p->p.closerThan(player.blockPosition(),32))) continue;
            var center=player.blockPosition();
            groups.add(center);
            around(level,center,level.random,live,player.getYRot(),!small && player.onGround() && level.random.nextInt(3)==0,small);
            if(groups.size()>=6) break;
        }
    }

    static List<PulseIsland> around(ServerLevel level,BlockPos center,RandomSource rng,BooleanSupplier live) {
        return around(level,center,rng,live,0,false);
    }

    static List<PulseIsland> around(ServerLevel level,BlockPos center,RandomSource rng,BooleanSupplier live,float yaw,boolean ride) {
        return around(level,center,rng,live,yaw,ride,false);
    }

    static List<PulseIsland> around(ServerLevel level,BlockPos center,RandomSource rng,BooleanSupplier live,float yaw,boolean ride,boolean small) {
        var candidates=new LinkedHashSet<BlockPos>();
        if(ride && surface(level,center).equals(center.below())) candidates.add(center.below());
        // A fan across the player's view, then a spiral around the party.
        double heading=Math.toRadians(yaw)+Math.PI/2;
        for(int i=0;i<(small?160:440);i++) {
            double d=small ? 7+rng.nextDouble()*18 : i<72 ? 17+rng.nextDouble()*23 : 8+rng.nextDouble()*30;
            double angle=heading+(i<72 ? (rng.nextDouble()-.5)*1.34 : i*2.399963);
            var col=center.offset((int)(d*Math.cos(angle)),0,(int)(d*Math.sin(angle)));
            if(!level.hasChunkAt(col)) continue;
            var pos=surface(level,col);
            if(pos.getY()>level.getMinBuildHeight()) candidates.add(pos);
        }
        return launch(level,new ArrayList<>(candidates),rng,live,true,small);
    }

    private static BlockPos surface(ServerLevel l,BlockPos col) {
        return l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,col).below();
    }

    // Shuffle distinct landing slots. The relative order changes even on flat ground.
    static List<PulseIsland> launch(ServerLevel l,List<BlockPos> candidates,RandomSource rng,BooleanSupplier live) {
        return launch(l,candidates,rng,live,false,false);
    }

    private static List<PulseIsland> launch(ServerLevel l,List<BlockPos> candidates,RandomSource rng,BooleanSupplier live,
                                             boolean automatic,boolean small) {
        var result=new ArrayList<PulseIsland>();
        int[] slots={360,376,392,408,424,440};
        int[] heights={7,9,11,14,16,MAX_HEIGHT};
        if(small) {
            slots=new int[]{105,116,125,134,150,158};
            heights=new int[]{5,6,7,7,8,9};
        } else if(automatic) {
            slots=new int[COUNT];
            heights=new int[COUNT];
            for(int i=0;i<COUNT;i++) {
                slots[i]=361+78*i/(COUNT-1);
                heights[i]=7+i%13;
            }
        }
        shuffle(slots,rng);
        shuffle(heights,rng);
        int large=0, other=rng.nextInt(2);
        // Reserve only real terrain. Retry crowded locations with a narrower footprint.
        for(var pos:candidates) {
            if(!live.getAsBoolean() || result.size()==slots.length) break;
            if(!l.hasChunkAt(pos) || !l.getEntitiesOfClass(PulseIsland.class,new AABB(pos).inflate(4,MAX_HEIGHT+3,4)).isEmpty()) continue;
            var island=new PulseIsland(RisingBlock.ISLAND.get(),l);
            island.home=pos.immutable();
            island.active=live;
            island.height=heights[result.size()];
            // Reserve the two widest clumps for columns with room in their own chunk.
            int cx=pos.getX()&15,cz=pos.getZ()&15;
            int reach=small?2:large<2 && cx>=4 && cx<=11 && cz>=4 && cz<=11 ? 4 : 2+(other&1);
            island.hold=small?slots[result.size()]:Math.clamp(slots[result.size()]+(automatic?rng.nextInt(3)-1:rng.nextInt(7)-3),360,440);
            island.pitch=.79f+.29f*rng.nextFloat();
            boolean ready=island.plan(l,rng,reach);
            if(!ready && automatic && reach>2) {
                island.blocks.clear();
                reach=2;
                ready=island.plan(l,rng,reach);
            }
            if(ready && island.takeOff(l)) {
                result.add(island);
                if(reach==4) large++; else other++;
            }
        }
        if(!result.isEmpty()) l.playSound(null,result.getFirst().home,IMPACT,SoundSource.WEATHER,1.4f,.55f);
        return result;
    }

    private static void shuffle(int[] values,RandomSource rng) {
        for(int i=values.length-1;i>0;i--) {
            int j=rng.nextInt(i+1),tmp=values[i]; values[i]=values[j]; values[j]=tmp;
        }
    }

    private boolean plan(ServerLevel l,RandomSource rng,int reach) {
        // All columns and their carrier must unload together.
        int cx=home.getX()&15,cz=home.getZ()&15;
        if((reach>2 && (cx<reach || cx>15-reach || cz<reach || cz>15-reach))
            || !l.hasChunksAt(home.offset(-reach-1,0,-reach-1),home.offset(reach+1,0,reach+1))
            || home.getY()+height+3>=l.getMaxBuildHeight() || !surface(l,home).equals(home)) return false;
        double radius=reach-.12+rng.nextDouble()*.28;
        var queue=new ArrayDeque<BlockPos>();
        var visited=new HashSet<BlockPos>();
        queue.add(home);
        int columns=0;
        column: while(!queue.isEmpty()) {
            var col=queue.remove();
            if(!visited.add(col) || (col.getX()>>4)!=(home.getX()>>4) || (col.getZ()>>4)!=(home.getZ()>>4)) continue;
            double distance=Math.sqrt(home.distSqr(col));
            if(distance>reach+.48 || distance>radius+rng.nextDouble()-.5) continue;
            var top=surface(l,col);
            // Trim an obstructed column instead of rejecting the entire clump.
            // Only enqueue neighbours of a valid column so the deck stays connected.
            if(Math.abs(top.getY()-home.getY())>1 || !l.getWorldBorder().isWithinBounds(top)) continue;
            for(int y=1;y<=height+1;y++) if(!l.isEmptyBlock(top.above(y))) continue column;
            int depth=distance==0?(reach==2?4:5):distance<1.1?3:distance<radius-.65?2:1;
            depth=Math.min(depth,top.getY()-l.getMinBuildHeight());
            if(depth<=0) continue;
            for(int i=0;i<depth;i++) {
                var p=top.below(i);
                var state=l.getBlockState(p);
                if(!RisingBlock.terrain(state) || state.hasBlockEntity()) continue column;
                for(var dir:Direction.Plane.HORIZONTAL) {
                    var side=l.getBlockState(p.relative(dir));
                    if(!side.isAir() && !RisingBlock.terrain(side)) continue column;
                }
            }
            var base=top.below(depth);
            if(!l.getBlockState(base).isFaceSturdy(l,base,Direction.UP)) continue;
            for(int i=0;i<depth;i++) blocks.put(top.below(i),l.getBlockState(top.below(i)));
            columns++;
            for(var dir:Direction.Plane.HORIZONTAL) queue.add(col.relative(dir));
        }
        if(columns<(reach==2?5:9) || blocks.size()>MAX_BLOCKS) return false;
        var connected=new HashSet<BlockPos>();
        queue.add(home);
        while(!queue.isEmpty()) {
            var p=queue.remove();
            if(!blocks.containsKey(p) || !connected.add(p)) continue;
            for(var dir:Direction.values()) queue.add(p.relative(dir));
        }
        return connected.size()==blocks.size();
    }

    private boolean takeOff(ServerLevel l) {
        var data=new CompoundTag();
        int[] shape=new int[blocks.size()*4];
        int i=0;
        for(var e:blocks.entrySet()) {
            var offset=e.getKey().subtract(home);
            shape[i++]=offset.getX(); shape[i++]=offset.getY(); shape[i++]=offset.getZ();
            shape[i++]=Block.getId(e.getValue());
        }
        data.putIntArray("blocks",shape);
        entityData.set(SHAPE,data);
        start=l.getGameTime();
        setPos(home.getX()+.5,home.getY()-3,home.getZ()+.5);
        var claimed=new ArrayList<BlockPos>();
        boolean committed=false;
        try {
            for(var e:blocks.entrySet()) {
                if(!RisingBlock.reserve(l,e.getKey(),e.getValue())) return false;
                claimed.add(e.getKey());
            }
            committed=l.addFreshEntity(this);
            if(committed) debris(l,false);
            return committed;
        } finally {
            if(!committed) restore(l,claimed);
        }
    }

    boolean owns(BlockPos p) {
        return !isRemoved() && blocks.containsKey(p) && level().getGameTime()-start<=duration() && active.getAsBoolean();
    }

    // A source can tick at the simulation border while the carrier is paused.
    // Retire its collision and return the whole island together, bottom first.
    boolean keepReservation(ServerLevel level, BlockPos p) {
        if (owns(p)) return true;
        if (!isRemoved() && !landed && blocks.containsKey(p)) {
            discard();
            restore(level,blocks.keySet());
        }
        return false;
    }

    double offset(int age) {
        if(age<=0 || age>=duration()) return 0;
        if(age<RISE) {
            double t=(double)age/RISE;
            return height*t*t*(3-2*t);
        }
        int t=age-RISE;
        if(t<hold) return height+.22*Math.sin(t*.108)*Math.min(1,Math.min(t,hold-t)/12.);
        double f=(double)(t-hold)/FALL;
        return height*(1-f*f);
    }

    private static void restore(ServerLevel l,Collection<BlockPos> cells) {
        cells.stream().sorted(Comparator.comparingInt(BlockPos::getY))
            .forEach(p->RisingBlock.restore(l,p));
    }

    private void debris(ServerLevel l,boolean impact) {
        for(var e:blocks.entrySet()) {
            var p=e.getKey();
            if(blocks.containsKey(p.above())) continue;
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,e.getValue()),
                p.getX()+.5,p.getY()+1.12,p.getZ()+.5,impact?7:3,.45,.16,.45,impact?.33:.12);
        }
        if(impact) {
            l.sendParticles(ParticleTypes.POOF,home.getX()+.5,home.getY()+1.2,home.getZ()+.5,52,2.5,.38,2.5,.12);
            l.playSound(null,home,IMPACT,SoundSource.WEATHER,2.2f,pitch);
        }
    }

    private double deck(AABB feet) {
        double top=Double.NEGATIVE_INFINITY;
        var cells=shape();
        for(int i=0;i+3<cells.length;i+=4) {
            double x=getX()+cells[i],z=getZ()+cells[i+2];
            if(feet.minX<x+.5 && feet.maxX>x-.5 && feet.minZ<z+.5 && feet.maxZ>z-.5)
                top=Math.max(top,getY()+4+cells[i+1]);
        }
        return top;
    }

    static boolean rider(LivingEntity p) {
        return p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.noPhysics
            && (!(p instanceof Player player) || !player.getAbilities().flying);
    }

    private AABB cell(int[] cells,int i) {
        double x=getX()+cells[i]-.5,y=getY()+3+cells[i+1],z=getZ()+cells[i+2]-.5;
        return new AABB(x,y,z,x+1,y+1,z+1);
    }

    public static Vec3 support(LivingEntity p,Vec3 motion) {
        if(!rider(p) || p.level().dimension()!=Level.OVERWORLD || motion.lengthSqr()==0) return motion;
        var box=p.getBoundingBox();
        var sweep=box.expandTowards(motion).inflate(.0001);
        var shapes=new ArrayList<net.minecraft.world.phys.shapes.VoxelShape>();
        // The lowest tip can extend three blocks below the carrier's tracking box.
        for(var island:p.level().getEntitiesOfClass(PulseIsland.class,sweep.inflate(0,3,0))) {
            if(island.landed || island.carrying) continue;
            var cells=island.shape();
            for(int i=0;i+3<cells.length;i+=4) {
                var cell=island.cell(cells,i);
                if(cell.intersects(sweep)) shapes.add(net.minecraft.world.phys.shapes.Shapes.create(cell));
            }
        }
        if(shapes.isEmpty()) return motion;
        return Entity.collideBoundingBox(p,motion,box,p.level(),shapes);
    }

    private void impact(double dy) {
        var cells=shape();
        var sweep=getBoundingBox().inflate(0,3,0).expandTowards(0,dy,0);
        for(var e:level().getEntitiesOfClass(LivingEntity.class,sweep,
                e->rider(e) && !crushed.contains(e.getUUID()))) {
            var body=e.getBoundingBox();
            for(int i=0;i+3<cells.length;i+=4) {
                var block=cell(cells,i);
                if(block.minY>=body.maxY-.001 && block.expandTowards(0,dy,0).intersects(body)) {
                    crushed.add(e.getUUID());
                    e.hurt(damageSources().fallingBlock(this),20f);
                    break;
                }
            }
        }
    }

    static boolean aboard(LivingEntity p) {
        return p.level().getEntitiesOfClass(PulseIsland.class,p.getBoundingBox().inflate(.1)).stream()
            .anyMatch(i->!i.landed && Math.abs(i.deck(p.getBoundingBox())-p.getY())<.035);
    }

    private boolean contactsDeck(LivingEntity p,double dy) {
        double gap=p.getY()-deck(p.getBoundingBox());
        return Math.abs(gap)<.035 && p.getDeltaMovement().y<=.01 || gap>=0 && gap<dy;
    }

    private void moveDeck(double y) {
        double dy=y-getY();
        if(Math.abs(dy)<1e-7) return;
        var riders=level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().expandTowards(0,dy,0).inflate(.1,.3,.1),
            p->rider(p) && (!level().isClientSide || p instanceof Player player && player.isLocalPlayer())
                && contactsDeck(p,dy));
        if(!level().isClientSide && dy<0 && level().getGameTime()-start>RISE+hold) impact(dy);
        setPos(getX(),y,getZ());
        carrying=true;
        try {
            for(var p:riders) {
                p.move(MoverType.SELF,new Vec3(0,deck(p.getBoundingBox())-p.getY(),0));
                if(Math.abs(p.getY()-deck(p.getBoundingBox()))<.035) {
                    p.setOnGround(true);
                    p.verticalCollisionBelow=true;
                    p.resetFallDistance();
                }
            }
        } finally {
            carrying=false;
        }
    }

    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps) {
        if(level().isClientSide && Math.abs(y-getY())<4) moveDeck(y);
        super.lerpTo(x,y,z,yaw,pitch,steps);
    }

    // Sample a real column and use its lowest block, including the longer tip.
    // Client only, so an island needs no stream of server particle packets.
    private void shed() {
        if(!level().isClientSide || random.nextInt(3)==0) return;
        int[] cells=shape();
        if(cells.length<4) return;
        int base=4*random.nextInt(cells.length/4);
        for(int i=0;i<cells.length;i+=4) {
            if(cells[i]==cells[base] && cells[i+2]==cells[base+2] && cells[i+1]<cells[base+1]) base=i;
        }
        double x=getX()+cells[base]+random.nextDouble()-.5;
        double y=getY()+3+cells[base+1]-.08;
        double z=getZ()+cells[base+2]+random.nextDouble()-.5;
        if(!level().isEmptyBlock(BlockPos.containing(x,y,z))) return;
        var state=Block.stateById(cells[base+3]);
        level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK,state),x,y,z,0,-.06,0);
        level().addParticle(ParticleTypes.ELECTRIC_SPARK,x,y,z,0,-.13,0);
        if(random.nextInt(3)==0)
            level().addParticle(ParticleTypes.END_ROD,x,y,z,random.nextGaussian()*.013,
                -.055-random.nextDouble()*.075,random.nextGaussian()*.013);
        if(random.nextBoolean())
            level().addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST,state),x,y,z,0,0,0);
    }

    @Override public void tick() {
        if(!(level() instanceof ServerLevel l)) { shed(); return; }
        if(home==null) { discard(); return; }
        long age=l.getGameTime()-start;
        // Let the client receive the restored block states and rebuild the chunk
        // before removing its last view of the ground. No second impact or ride.
        if(landed) {
            if(age>=duration()+2) discard();
            return;
        }
        boolean valid=active.getAsBoolean() && blocks.keySet().stream().allMatch(p->RisingBlock.reserved(l,p));
        if(!valid || age>=duration()) {
            if(valid && age==duration()) moveDeck(home.getY()-3);
            restore(l,blocks.keySet());
            landed=valid && age==duration();
            if(landed) debris(l,true);
            else discard();
            return;
        }
        moveDeck(home.getY()-3+offset((int)age));
    }
}
