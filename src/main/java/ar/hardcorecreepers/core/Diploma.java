package ar.hardcorecreepers.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

/** The displayed details are a snapshot. Only the authenticated ledger can issue another copy. */
public final class Diploma extends HorizontalDirectionalBlock implements EntityBlock {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("hc5core");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("hc5core");
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "hc5core");
    private static final Supplier<Diploma> BLOCK = BLOCKS.register("diploma", () -> new Diploma());
    private static final Supplier<Diploma> CHRONICLER = BLOCKS.register("chronicler_certificate", () -> new Diploma());
    static final Supplier<BlockItem> CERTIFICATE = ITEMS.register("chronicler_certificate", () -> new BlockItem(CHRONICLER.get(),
        new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    static final Supplier<BlockItem> ITEM = ITEMS.register("diploma", () -> new BlockItem(BLOCK.get(),
        new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final Supplier<BlockEntityType<Record>> TYPE = ENTITIES.register("diploma",
        () -> BlockEntityType.Builder.of(Record::new, BLOCK.get(), CHRONICLER.get()).build(null));
    private static final com.mojang.serialization.MapCodec<Diploma> CODEC = simpleCodec(Diploma::new);
    private static final VoxelShape NORTH = box(0, 1, 15, 16, 15, 16);
    private static final VoxelShape SOUTH = box(0, 1, 0, 16, 15, 1);
    private static final VoxelShape WEST = box(15, 1, 0, 16, 15, 16);
    private static final VoxelShape EAST = box(0, 1, 0, 1, 15, 16);

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
    }

    static ItemStack create(CompoundTag award) {
        var stack = new ItemStack(ITEM.get());
        var tag = new CompoundTag();
        for (String key : new String[]{"owner", "profile", "day", "kills", "deaths"})
            if (award.contains(key)) tag.put(key, award.get(key).copy());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    static ItemStack certificate(CompoundTag award) {
        var stack = new ItemStack(CERTIFICATE.get());
        var tag = new CompoundTag();
        for (String key : new String[]{"owner", "day", "order", "firstWin"})
            if (award.contains(key)) tag.put(key, award.get(key).copy());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                          Player player, BlockHitResult hit) {
        if (!state.is(CHRONICLER.get()) || !(level.getBlockEntity(pos) instanceof Record record)
            || record.events().isEmpty()) return InteractionResult.PASS;
        if (level.isClientSide) ar.hardcorecreepers.core.client.CertificateScreen.open(record);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private Diploma() {
        this(Properties.of().strength(.5f).sound(SoundType.WOOD).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));
    }
    private Diploma(Properties settings) { super(settings); }
    @Override protected com.mojang.serialization.MapCodec<Diploma> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction face = ctx.getClickedFace();
        return face.getAxis().isVertical() ? null : defaultBlockState().setValue(FACING, face);
    }
    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction face = state.getValue(FACING);
        BlockPos back = pos.relative(face.getOpposite());
        return level.getBlockState(back).isFaceSturdy(level, back, face);
    }
    @Override protected BlockState updateShape(BlockState state, Direction dir, BlockState adjacent,
                                               LevelAccessor level, BlockPos pos, BlockPos other) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> SOUTH;
        };
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Record(pos, state); }

    public static final class Record extends BlockEntity {
        private CompoundTag details = new CompoundTag();
        public Record(BlockPos pos, BlockState state) { super(TYPE.get(), pos, state); }
        public CompoundTag details() { return details; }
        public java.util.List<WorldEvent> events() {
            return getBlockState().is(CHRONICLER.get()) ? Chronicler.order(details) : java.util.List.of();
        }
        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider access) {
            super.saveAdditional(tag, access);
            tag.put("details", details.copy());
        }
        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider access) {
            super.loadAdditional(tag, access);
            details = tag.getCompound("details");
        }
        @Override protected void applyImplicitComponents(DataComponentInput input) {
            super.applyImplicitComponents(input);
            details = input.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        }
        @Override protected void collectImplicitComponents(DataComponentMap.Builder output) {
            super.collectImplicitComponents(output);
            output.set(DataComponents.CUSTOM_DATA, CustomData.of(details));
        }
        @Override public CompoundTag getUpdateTag(HolderLookup.Provider access) { return saveWithoutMetadata(access); }
        @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    }
}
