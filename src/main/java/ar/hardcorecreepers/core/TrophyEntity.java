package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class TrophyEntity extends BlockEntity {
    private UUID owner;
    private String name = "";
    private int kills;

    public TrophyEntity(BlockPos pos, BlockState state) {
        super(Trophies.TYPE.get(), pos, state);
    }

    public Variant variant() { return ((TrophyBlock)getBlockState().getBlock()).variant; }
    public String ownerName() { return name; }
    public boolean gold() { return ((TrophyBlock)getBlockState().getBlock()).gold; }
    boolean belongsTo(UUID id) { return id.equals(owner); }
    public int kills() { return kills; }

    private void read(CompoundTag tag) {
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        name = tag.getString("name");
        kills = Math.max(0, tag.getInt("kills"));
    }

    private CompoundTag write(CompoundTag tag) {
        if (owner != null) tag.putUUID("owner", owner);
        tag.putString("name", name);
        tag.putInt("kills", kills);
        return tag;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider access) {
        super.loadAdditional(tag, access);
        read(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider access) {
        super.saveAdditional(tag, access);
        write(tag);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        read(input.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder output) {
        super.collectImplicitComponents(output);
        output.set(DataComponents.CUSTOM_DATA, CustomData.of(write(new CompoundTag())));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider access) { return write(new CompoundTag()); }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    void refresh(ServerLevel world, boolean placed) {
        int count = kills;
        if (owner != null) {
            var player = world.getServer().getPlayerList().getPlayer(owner);
            count = player != null ? Bestiary.journal(player).getCompound(variant().getSerializedName()).getInt("kills")
                : Math.max(kills, Trophies.Scores.get(world.getServer()).kills(owner.toString(), variant()));
        }
        if (placed || kills != count) {
            kills = count;
            setChanged();
            world.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
