package ar.hardcorecreepers.core;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Each world records the last issued copy and the location of a placed core, even if unloaded. */
public final class StormCore extends Block implements EntityBlock {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("hc5core");
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("hc5core");
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"hc5core");
    static final java.util.function.Supplier<StormCore> CORE=BLOCKS.register("storm_core",()->new StormCore(WorldEvent.STORM));
    static final java.util.function.Supplier<StormCore> HORIZON=BLOCKS.register("contained_singularity",()->new StormCore(WorldEvent.HORIZON));
    static final java.util.function.Supplier<StormCore> COLLAPSE=BLOCKS.register("collapse_core",()->new StormCore(WorldEvent.COLLAPSE));
    private final WorldEvent event;

    static String edition(WorldEvent e) { return e == WorldEvent.COLLAPSE ? "collapseEdition" : e == WorldEvent.HORIZON ? "horizonEdition" : "coreEdition"; }
    static String site(WorldEvent e) { return e == WorldEvent.COLLAPSE ? "collapseSite" : e == WorldEvent.HORIZON ? "horizonSite" : "coreSite"; }
    static final java.util.function.Supplier<BlockEntityType<Pedestal>> TYPE=ENTITIES.register("storm_core",
        ()->BlockEntityType.Builder.of(Pedestal::new,CORE.get(),HORIZON.get(),COLLAPSE.get()).build(null));

    static void register(IEventBus bus){
        RisingBlock.register(BLOCKS,bus);
        ITEMS.register("storm_core",()->new BlockItem(CORE.get(),new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
        ITEMS.register("contained_singularity",()->new BlockItem(HORIZON.get(),new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
        ITEMS.register("collapse_core",()->new BlockItem(COLLAPSE.get(),new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
    }

    private StormCore(WorldEvent event){
        super(Properties.of().strength(1.3f,1200).sound(SoundType.DEEPSLATE).lightLevel(s->7)
            .noOcclusion().pushReaction(PushReaction.BLOCK));
        this.event = event;
    }

    static boolean claim(ServerPlayer p,CompoundTag history,int edition,WorldEvent event){
        if(history.contains(site(event)) || history.getInt(edition(event))!=edition || p.getInventory().getFreeSlot()<0) return false;
        var tag=new CompoundTag();
        tag.putUUID("author",p.getUUID());
        tag.putString("name",p.getGameProfile().getName());
        tag.putInt("day",history.getCompound("firstWin").getInt(event.id()));
        tag.putInt("edition",edition+1);
        if(!p.getInventory().add(item(tag,event))) return false;
        history.putInt(edition(event),edition+1);
        return true;
    }

    private static ItemStack item(CompoundTag tag,WorldEvent event){
        var stack=new ItemStack(event == WorldEvent.COLLAPSE ? COLLAPSE.get() : event == WorldEvent.HORIZON ? HORIZON.get() : CORE.get());
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        return stack;
    }

    private static CompoundTag data(ItemStack stack){
        return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        if(!c.getLevel().getBlockState(c.getClickedPos().below()).isFaceSturdy(c.getLevel(),c.getClickedPos().below(),
            net.minecraft.core.Direction.UP)) return null;
        if(c.getLevel() instanceof ServerLevel world){
            var t=data(c.getItemInHand());
            if(!t.hasUUID("author")) return null;
            var h=WorldEvents.get(world.getServer()).natural.player(t.getUUID("author"));
            if(t.getInt("edition")<=0 || t.getInt("edition")!=h.getInt(edition(event)) || h.contains(site(event))) return null;
        }
        return defaultBlockState();
    }

    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        if(level instanceof ServerLevel world && world.getBlockEntity(pos) instanceof Pedestal be){
            be.info=data(stack);
            be.facing=placer==null ? 180 : (int)placer.getDirection().getOpposite().toYRot();
            be.setChanged();
            world.sendBlockUpdated(pos,state,state,Block.UPDATE_CLIENTS);
            if(!be.info.hasUUID("author"))return;
            var w=WorldEvents.get(world.getServer());
            var h=w.natural.player(be.info.getUUID("author"));
            h.putString(site(event),world.dimension().location().getPath()+" "+pos.toShortString());
            w.setDirty();
        }
    }

    @Override protected void onRemove(BlockState state, Level l, BlockPos pos, BlockState next, boolean moving){
        if (!next.is(this) && l instanceof ServerLevel world && l.getBlockEntity(pos) instanceof Pedestal b && b.info.hasUUID("author")){
            var w=WorldEvents.get(world.getServer());
            var h=w.natural.player(b.info.getUUID("author"));
            if(h.getInt(edition(event))==b.info.getInt("edition")) h.remove(site(event));
            w.setDirty();
        }
        super.onRemove(state,l,pos,next,moving);
    }

    @Override protected List<ItemStack> getDrops(BlockState state,LootParams.Builder params){
        if(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof Pedestal b && b.info.hasUUID("author"))
            return List.of(item(b.info,event));
        return List.of();
    }

    @Override protected InteractionResult useWithoutItem(BlockState s,Level world,BlockPos pos,Player p,BlockHitResult hit){
        if(!world.isClientSide && world.getBlockEntity(pos) instanceof Pedestal b)
            p.displayClientMessage(Component.translatable("hc5core.events.coreInfo",getName(),b.info.getString("name"),b.info.getInt("day")),true);
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    @Override protected VoxelShape getShape(BlockState state,BlockGetter world,BlockPos pos,CollisionContext ctx){
        return Shapes.or(box(.125,0,1,15.875,9,15),box(3,9,3,13,16,13));
    }

    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState state){ return new Pedestal(p,state); }

    static final class Pedestal extends BlockEntity {
        CompoundTag info=new CompoundTag();
        int facing=180;

        @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
            // Only the inscription and its orientation are visible to other players.
            var label=new CompoundTag();
            label.putString("name",info.getString("name"));
            label.putInt("day",info.getInt("day"));
            var tag=new CompoundTag();
            tag.put("victory",label);
            tag.putInt("facing",facing);
            return tag;
        }

        @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
            return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
        }
        Pedestal(BlockPos p,BlockState s){super(TYPE.get(),p,s);}
        @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider provider){
            super.loadAdditional(tag,provider);
            info=tag.getCompound("victory");
            facing=tag.contains("facing") ? tag.getInt("facing") : 180;
        }
        @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider provider){
            super.saveAdditional(tag,provider);
            tag.put("victory",info.copy());
            tag.putInt("facing",facing);
        }
    }
}
