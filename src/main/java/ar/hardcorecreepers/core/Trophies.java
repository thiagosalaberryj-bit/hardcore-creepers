package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import java.util.EnumMap;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Trophies {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("hc5core");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("hc5core");
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "hc5core");
    private static final EnumMap<Variant, Supplier<TrophyBlock>> BASES = new EnumMap<>(Variant.class);
    static final Supplier<TrophyBlock.Top> TOP = BLOCKS.register("trophy_top", TrophyBlock.Top::new);
    private static final Supplier<TrophyBlock> GOLD = BLOCKS.register("trophy_tempestad_gold",
        () -> new TrophyBlock(Variant.TEMPESTAD, true));
    public static final Supplier<BlockEntityType<TrophyEntity>> TYPE = ENTITIES.register("trophy",
        () -> BlockEntityType.Builder.of(TrophyEntity::new,
            java.util.stream.Stream.concat(BASES.values().stream(), java.util.stream.Stream.of(GOLD))
                .map(Supplier::get).toArray(Block[]::new)).build(null));

    static void register(IEventBus bus) {
        for (Variant variant : Variant.values()) {
            String name = "trophy_" + variant.getSerializedName();
            var block = BLOCKS.register(name, () -> new TrophyBlock(variant, false));
            BASES.put(variant, block);
            ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().stacksTo(1).fireResistant()));
        }
        ITEMS.register("trophy_tempestad_gold", () -> new BlockItem(GOLD.get(),
            new Item.Properties().stacksTo(1).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
    }

    // Stable goal IDs are independent of the display order in the book.
    static void display(net.minecraft.world.item.CreativeModeTab.Output output) {
        for (var variant : Variant.values()) output.accept(BASES.get(variant).get());
        output.accept(GOLD.get());
    }

    static boolean challenge(int id) {
        return id >= 28 && id <= 37 || id == 41;
    }

    static Variant variant(int goal) {
        return switch (goal) {
            case 28 -> Variant.NORMAL;
            case 29 -> Variant.ACECHADOR;
            case 30 -> Variant.EMBOSCADOR;
            case 31 -> Variant.DEMOLEDOR;
            case 32 -> Variant.CAZADOR;
            case 33 -> Variant.KAMIKAZE;
            case 34 -> Variant.FANTASMA;
            case 35 -> Variant.CORRUPTOR;
            case 36, 40 -> Variant.TEMPESTAD;
            case 37 -> Variant.FLASHBANG;
            case 41 -> Variant.SINGULARIDAD;
            default -> throw new IllegalArgumentException("Unknown trophy " + goal);
        };
    }

    static ItemStack prize(ServerPlayer player, int goal) {
        var variant = variant(goal);
        var item = new ItemStack(goal == 40 ? GOLD.get() : BASES.get(variant).get());
        var tag = new CompoundTag();
        tag.putUUID("owner", player.getUUID());
        tag.putString("name", player.getGameProfile().getName());
        tag.putInt("kills", Bestiary.journal(player).getCompound(variant.getSerializedName()).getInt("kills"));
        item.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return item;
    }

    // Keep a small world index only for winners. It works across dimensions and while the owner
    // is offline, without loading their player file or forcing any trophy chunks to stay loaded.
    static final class Scores extends SavedData {
        private final CompoundTag owners;

        private Scores(CompoundTag owners) { this.owners = owners; }

        static Scores get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(new Factory<>(
                () -> new Scores(new CompoundTag()), (data, access) -> new Scores(data)), "hc5core_trophies");
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider access) {
            return tag.merge(owners);
        }

        int kills(String owner, Variant variant) {
            return owners.getCompound(owner).getInt(variant.getSerializedName());
        }

        void update(ServerPlayer p, Variant variant, boolean claimed) {
            String id = p.getStringUUID();
            if (!claimed && !owners.contains(id)) return;
            if (!owners.contains(id)) owners.put(id, new CompoundTag());
            String key = variant.getSerializedName();
            int count = Bestiary.journal(p).getCompound(key).getInt("kills");
            owners.getCompound(id).putInt(key, count);
            setDirty();
        }
    }
}
