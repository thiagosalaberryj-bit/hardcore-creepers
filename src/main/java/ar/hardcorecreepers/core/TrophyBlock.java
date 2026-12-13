package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public final class TrophyBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape BASE = box(.5, 0, 1, 15.5, 8, 15);
    final Variant variant;
    final boolean gold;
    private final ParticleOptions particle;
    private final VoxelShape lower, upper;

    private static Properties stone() {
        return BlockBehaviour.Properties.of().strength(1.2f, 1200).sound(SoundType.DEEPSLATE)
            .noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    TrophyBlock(Variant variant, boolean gold) {
        super(stone());
        this.variant = variant;
        this.gold = gold;
        this.particle = switch (variant) {
            case NORMAL -> ParticleTypes.HAPPY_VILLAGER;
            case ACECHADOR -> new DustParticleOptions(new Vector3f(1, .85f, .06f), 1f);
            case EMBOSCADOR -> new DustParticleOptions(new Vector3f(.52f, .9f, .08f), 1f);
            case DEMOLEDOR -> ParticleTypes.SMOKE;
            case CAZADOR -> new DustParticleOptions(new Vector3f(1, .04f, .09f), 1f);
            case KAMIKAZE -> ParticleTypes.SMALL_FLAME;
            case FANTASMA -> ParticleTypes.SOUL_FIRE_FLAME;
            case CORRUPTOR -> ParticleTypes.WITCH;
            case SINGULARIDAD -> ParticleTypes.REVERSE_PORTAL;
            case TEMPESTAD -> ParticleTypes.ELECTRIC_SPARK;
            case FLASHBANG -> new DustParticleOptions(new Vector3f(1, 1, 1), 1f);
        };
        double size = scale(variant), height = 8 + 13 * size, radius = 3 * size;
        lower = Shapes.or(BASE, box(8-radius, 8, 8-radius, 8+radius, Math.min(16, height), 8+radius));
        upper = height > 16 ? box(8-radius, 0, 8-radius, 8+radius, height-16, 8+radius) : Shapes.empty();
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    public static float scale(Variant v) {
        return switch (v) {
            case SINGULARIDAD -> .40f;
            case FANTASMA -> .55f;
            case ACECHADOR -> .65f;
            case EMBOSCADOR -> .85f;
            case FLASHBANG -> .95f;
            case NORMAL -> 1;
            case KAMIKAZE -> 1.10f;
            case CAZADOR -> 1.20f;
            case CORRUPTOR -> 1.30f;
            case TEMPESTAD -> 1.50f;
            case DEMOLEDOR -> 1.80f;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) { return state.setValue(FACING, rot.rotate(state.getValue(FACING))); }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) { return rotate(state, mirror.getRotation(state.getValue(FACING))); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) { return lower; }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos above = ctx.getClickedPos().above();
        var world = ctx.getLevel();
        if (!upper.isEmpty() && (world.isOutsideBuildHeight(above) || !world.getBlockState(above).isAir()
            || !world.isUnobstructed(null, upper.move(above.getX(), above.getY(), above.getZ())))) return null;
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!upper.isEmpty()) level.setBlock(pos.above(), Trophies.TOP.get().defaultBlockState(), UPDATE_ALL);
        if (level instanceof ServerLevel world && world.getBlockEntity(pos) instanceof TrophyEntity trophy)
            trophy.refresh(world, true);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState next, LevelAccessor level, BlockPos pos, BlockPos adjacent) {
        if (!upper.isEmpty() && dir == Direction.UP && !next.is(Trophies.TOP.get())) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, dir, next, level, pos, adjacent);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new TrophyEntity(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        if (type != Trophies.TYPE.get()) return null;
        if (world.isClientSide) return (level, pos, block, entity) -> particles(level, pos, block.getValue(FACING));
        if (!(world instanceof ServerLevel server)) return null;
        return (level, pos, block, entity) -> {
            if ((level.getGameTime() + pos.hashCode()) % 20 == 0) ((TrophyEntity)entity).refresh(server, false);
        };
    }

    // Stagger the loops across a shelf. Normal particle limits and distance culling still apply.
    private void particles(Level level, BlockPos pos, Direction facing) {
        long tick = level.getGameTime() + pos.hashCode();
        int interval = variant == Variant.NORMAL ? 24 : variant == Variant.TEMPESTAD ? 6 : 3;
        if (tick % interval != 0) return;
        double size = scale(variant);
        double radius = .12 + .17 * size;
        // Alternate sides and leave the face clear, regardless of placement direction.
        double side = ((tick / interval & 1) == 0 ? radius : -radius) * (.9 + level.random.nextDouble() * .18);
        double depth = (level.random.nextDouble() - .5) * .35 * size;
        double x = side * facing.getStepZ() + depth * facing.getStepX();
        double z = side * facing.getStepX() + depth * facing.getStepZ();
        double y = pos.getY() + .57 + level.random.nextDouble() * .70 * size;
        level.addParticle(particle, pos.getX() + .5 + x, y, pos.getZ() + .5 + z, 0, .012, 0);
    }

    // Tall miniatures reserve just their upper hitbox. Only the pedestal holds data and drops loot.
    public static final class Top extends Block {
        Top() { super(stone().dynamicShape().noLootTable()); }

        @Override
        protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return level.getBlockState(pos.below()).getBlock() instanceof TrophyBlock base ? base.upper : Shapes.empty();
        }

        @Override
        protected BlockState updateShape(BlockState state, Direction dir, BlockState next, LevelAccessor level, BlockPos pos, BlockPos adjacent) {
            if (dir == Direction.DOWN && (!(next.getBlock() instanceof TrophyBlock base) || base.upper.isEmpty()))
                return Blocks.AIR.defaultBlockState();
            return super.updateShape(state, dir, next, level, pos, adjacent);
        }

        @Override
        public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
            if (!level.isClientSide && player.isCreative() && level.getBlockState(pos.below()).getBlock() instanceof TrophyBlock)
                level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), UPDATE_SUPPRESS_DROPS | UPDATE_ALL);
            return super.playerWillDestroy(level, pos, state, player);
        }

        @Override
        public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
            return level.getBlockState(pos.below()).getBlock() instanceof TrophyBlock base ? new ItemStack(base) : ItemStack.EMPTY;
        }
    }
}
