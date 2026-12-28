package ar.hardcorecreepers.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Collectibles {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("hc5core");
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "hc5core");
    public static final ResourceKey<PaintingVariant> FAMILY =
        ResourceKey.create(Registries.PAINTING_VARIANT, ResourceLocation.parse("hc5core:family"));
    public static final ResourceKey<net.minecraft.world.item.JukeboxSong> SONG =
        ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.parse("hc5core:ultimo_siseo"));
    public static final DeferredItem<Item> DISC = ITEMS.register("ultimo_siseo", () -> new Item(
        new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SONG)));
    public static final ResourceKey<net.minecraft.world.item.JukeboxSong> THUNDER_SONG =
        ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.parse("hc5core:despues_del_trueno"));
    public static final DeferredItem<Item> THUNDER_DISC = ITEMS.register("despues_del_trueno", () -> new Item(
        new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).jukeboxPlayable(THUNDER_SONG)));
    private static final DeferredItem<Item> ART = ITEMS.register("family", () -> new Item(
        new Item.Properties().stacksTo(1).rarity(Rarity.RARE)) {
        @Override
        public InteractionResult useOn(UseOnContext ctx) {
            var side = ctx.getClickedFace();
            var pos = ctx.getClickedPos().relative(side);
            var world = ctx.getLevel();
            var player = ctx.getPlayer();
            var stack = ctx.getItemInHand();
            if (side.getAxis().isVertical() || player != null && !player.mayUseItemAt(pos, side, stack))
                return InteractionResult.FAIL;
            var picture = new Painting(world, pos, side, world.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT).getOrThrow(FAMILY));
            if (!picture.survives()) return InteractionResult.FAIL;
            if (!world.isClientSide()) {
                if (!world.addFreshEntity(picture)) return InteractionResult.FAIL;
                picture.playPlacementSound();
                world.gameEvent(player, GameEvent.ENTITY_PLACE, picture.position());
                stack.consume(1, player);
            }
            return InteractionResult.sidedSuccess(world.isClientSide());
        }
    });

    public static ItemStack painting() { return ART.toStack(); }

    static ItemStack landscape(WorldEvent event) {
        var stack = new ItemStack(net.minecraft.world.item.Items.PAINTING);
        var data = new net.minecraft.nbt.CompoundTag();
        data.putString("id", "minecraft:painting");
        data.putString("variant", "hc5core:" + event.id());
        stack.set(net.minecraft.core.component.DataComponents.ENTITY_DATA,
            net.minecraft.world.item.component.CustomData.of(data));
        return stack;
    }

    // A custom name or other anvil data does not change which landscape is carried.
    static boolean isLandscape(ItemStack stack, WorldEvent event) {
        if (!stack.is(net.minecraft.world.item.Items.PAINTING)) return false;
        var data = stack.get(net.minecraft.core.component.DataComponents.ENTITY_DATA);
        return data != null && ("hc5core:" + event.id()).equals(data.copyTag().getString("variant"));
    }

    public static ItemStack artwork(Painting painting) {
        if (painting.getVariant().is(FAMILY)) return painting();
        return painting.getVariant().unwrapKey().map(ResourceKey::location)
            .filter(id -> id.getNamespace().equals("hc5core")).map(id -> WorldEvent.find(id.getPath()))
            .map(Collectibles::landscape).orElse(ItemStack.EMPTY);
    }

    static void register(IEventBus bus) {
        SOUNDS.register("music.ultimo_siseo", SoundEvent::createVariableRangeEvent);
        SOUNDS.register("music.despues_del_trueno", SoundEvent::createVariableRangeEvent);
        SOUNDS.register(bus);
        ITEMS.register(bus);
    }
}
