package ar.hardcorecreepers.core;

import java.util.List;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The source owns the material even across saves. Its moving entity never drops or saves a second copy. */
public final class RisingBlock extends Entity {
    // Append only. Indices are stored in the chunk until the scheduled recovery tick.
    private static final List<Block> MATERIALS=List.of(Blocks.DIRT,Blocks.GRASS_BLOCK,Blocks.STONE,
        Blocks.SAND,Blocks.RED_SAND,Blocks.GRAVEL,Blocks.COARSE_DIRT,Blocks.PODZOL,Blocks.TERRACOTTA,
        Blocks.MYCELIUM,Blocks.ANDESITE,Blocks.GRANITE,Blocks.DIORITE);
    private static final IntegerProperty MATERIAL=IntegerProperty.create("material",0,MATERIALS.size()-1);
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"hc5core");
    public static final java.util.function.Supplier<EntityType<RisingBlock>> TYPE=TYPES.register("rising_block",
        () -> EntityType.Builder.<RisingBlock>of(RisingBlock::new,MobCategory.MISC).sized(.98f,.98f)
            .clientTrackingRange(6).updateInterval(1).noSave().noSummon().build("hc5core:rising_block"));
    public static final java.util.function.Supplier<EntityType<PulseIsland>> ISLAND=TYPES.register("pulse_island",
        () -> EntityType.Builder.<PulseIsland>of(PulseIsland::new,MobCategory.MISC).sized(9f,5f)
            .clientTrackingRange(6).updateInterval(1).noSave().noSummon().build("hc5core:pulse_island"));
    private static java.util.function.Supplier<Source> source;
    private static final EntityDataAccessor<Integer> INDEX=SynchedEntityData.defineId(RisingBlock.class,EntityDataSerializers.INT);
    private BlockPos home;
    private long serial, returnAt;
    private HorizonTimeline.Lift lift;

    static void register(DeferredRegister.Blocks blocks,IEventBus bus) {
        source=blocks.register("lifted_terrain",Source::new);
        TYPES.register(bus);
    }

    private RisingBlock(EntityType<RisingBlock> type,Level level) {
        super(type,level);
        noPhysics=true;
        setInvulnerable(true);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(INDEX,0); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    public BlockState material() { return MATERIALS.get(entityData.get(INDEX)).defaultBlockState(); }

    static boolean terrain(BlockState state) {
        return MATERIALS.contains(state.getBlock()) && state==state.getBlock().defaultBlockState();
    }

    static boolean reserve(ServerLevel level,BlockPos pos,BlockState expected) {
        if (level.getBlockState(pos)!=expected || !terrain(expected)) return false;
        var slot=source.get().defaultBlockState().setValue(MATERIAL,MATERIALS.indexOf(expected.getBlock()));
        return level.setBlock(pos,slot,Block.UPDATE_ALL);
    }

    static boolean reserved(ServerLevel level,BlockPos pos) {
        return level.getBlockState(pos).is(source.get());
    }

    static void restore(ServerLevel level,BlockPos pos) { Source.restore(level,pos); }

    static boolean raise(ServerLevel level,BlockPos pos,int phase,long serial,int hold) {
        var state=level.getBlockState(pos);
        int index=MATERIALS.indexOf(state.getBlock());
        if (index<0 || state!=state.getBlock().defaultBlockState() || !level.canSeeSky(pos.above())
            || !level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)
            || !level.getWorldBorder().isWithinBounds(pos)) return false;
        for (var dir:Direction.Plane.HORIZONTAL) {
            var next=pos.relative(dir);
            var side=level.getBlockState(next);
            if (!(side.isAir() || MATERIALS.contains(side.getBlock()))) return false;
        }
        double height=.85+phase*1.05+level.random.nextDouble()*(.7+.58*phase);
        for (int i=1;i<=Math.ceil(height)+1;i++) if (!level.isEmptyBlock(pos.above(i))) return false;
        var rock=new RisingBlock(TYPE.get(),level);
        rock.entityData.set(INDEX,index);
        rock.home=pos.immutable();
        rock.serial=serial;
        rock.lift=new HorizonTimeline.Lift(pos.getY(),height,hold);
        rock.returnAt=level.getGameTime()+rock.lift.duration();
        rock.setPos(pos.getBottomCenter());
        if (!reserve(level,pos,state)) return false;
        if (level.addFreshEntity(rock)) return true;
        Source.restore(level,pos);
        return false;
    }

    @Override public void tick() {
        if (!(level() instanceof ServerLevel level)) return;
        if (home==null || !level.getBlockState(home).is(source.get())) { discard(); return; }
        var clock=WorldEvents.get(level.getServer()).natural;
        if (level.getGameTime()>=returnAt || clock.serial()!=serial || clock.horizonPhase()==0) {
            Source.restore(level,home);
            discard();
            return;
        }
        int age=lift.duration()-(int)(returnAt-level.getGameTime());
        setPos(home.getX()+.5,lift.y(age),home.getZ()+.5);
    }

    private static final class Source extends Block {
        Source() {
            super(Properties.of().noCollission().noOcclusion().noLootTable().strength(-1,3600000)
                .pushReaction(PushReaction.BLOCK));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(MATERIAL); }
        @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) { return Shapes.empty(); }
        @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moved) {
            if (!l.isClientSide) l.scheduleTick(p,this,90);
        }
        @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r) {
            // The eight-second pulse can outlive the recovery timer. Only its own live
            // carrier may extend the reservation, never an unrelated neighbouring block.
            var area=new net.minecraft.world.phys.AABB(p).expandTowards(0,10,0);
            for (var rock:l.getEntitiesOfClass(RisingBlock.class,area,e -> p.equals(e.home))) {
                // Block ticks can continue at the simulation border while the carrier is paused.
                long left=rock.returnAt-l.getGameTime();
                var clock=WorldEvents.get(l.getServer()).natural;
                if (left>0 && rock.serial==clock.serial() && clock.horizonPhase()!=0) {
                    l.scheduleTick(p,this,(int)Math.min(90,left+1));
                    return;
                }
                rock.discard();
            }
            for (var island:l.getEntitiesOfClass(PulseIsland.class,new net.minecraft.world.phys.AABB(p).inflate(5,5,5).expandTowards(0,PulseIsland.MAX_HEIGHT,0))) {
                if (island.keepReservation(l,p)) {
                    l.scheduleTick(p,this,40);
                    return;
                }
            }
            restore(l,p);
        }
        static void restore(ServerLevel l,BlockPos p) {
            var state=l.getBlockState(p);
            if (!state.is(source.get())) return;
            var original=MATERIALS.get(state.getValue(MATERIAL)).defaultBlockState();
            l.setBlock(p,Block.pushEntitiesUp(state,original,l,p),Block.UPDATE_ALL);
        }
    }
}
