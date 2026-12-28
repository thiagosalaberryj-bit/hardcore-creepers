package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.ModConfigSpec;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** Disposable integrated server. Only the calendar clock is accelerated. */
final class EconomyLab {
    private static volatile boolean reopen, done;
    private static int checks, failures, resumed;
    private static AreaEffectCloud cloud;
    private static long started;
    private static CompoundTag saved;
    private static int levels, lapis;

    static void tick(Minecraft mc, MinecraftServer server, int tick) {
        if (done || tick > 900) {
            BookLab.finish(mc, done && failures == 0);
            return;
        }
        if (reopen) {
            reopen = false;
            resumed = tick + 30;
            String world = server.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString();
            mc.level.disconnect();
            mc.disconnect();
            mc.setScreen(new TitleScreen());
            mc.createWorldOpenFlows().openWorld(world, mc::stop);
        } else if (tick == 30 || tick == resumed || tick > 30 && resumed == 0 && tick % 5 == 0) {
            server.execute(() -> {
                if (reopen || done) return;
                var p = server.getPlayerList().getPlayers().getFirst();
                if (tick == 30) start(p);
                else if (tick == resumed) restored(p);
                else gas(p);
            });
        }
    }

    private static void check(boolean ok, String what) {
        checks++;
        if (!ok) failures++;
        System.out.println("ECON " + (ok ? "PASS " : "FAIL ") + what);
    }

    private static VariantProfiles settings() { return BestiaryGoals.settings(); }
    private static CompoundTag history(ServerPlayer p) { return WorldEvents.get(p.server).natural.player(p.getUUID()); }
    private static int blue(ServerPlayer p) { return p.getInventory().countItem(Items.LAPIS_LAZULI); }
    private static int revision(ServerPlayer p) { return EventBook.snapshot(p, settings(), 61).getInt("revision"); }
    private static boolean send(ServerPlayer p, WorldEvent e, int slot, int rev, int rank) {
        return EventBook.submit(p, settings(), e.packetId(), slot, rev, rank);
    }
    private static void reset(ServerPlayer p) {
        var inv = p.getInventory();
        inv.clearContent();
        inv.selected = 0;
        inv.setItem(0, Bestiary.BOOK.toStack());
    }

    private static void cover(ServerPlayer p) {
        var level = p.serverLevel();
        var episode = WorldEvents.get(p.server).data.getCompound("episode");
        var base = p.blockPosition().offset(2,0,0);
        var savedWall = java.util.stream.IntStream.range(0,4).mapToObj(y -> level.getBlockState(base.above(y))).toList();
        for (int i=0;i<3;i++) {
            var singularity = new Creeper(EntityType.CREEPER,level);
            var storm = new Creeper(EntityType.CREEPER,level);
            singularity.moveTo(p.getX()+4,p.getY(),p.getZ(),0,0);
            storm.moveTo(singularity.getX(),p.getY(),p.getZ()+(i==1 ? 16.01 : 16),0,0);
            level.addFreshEntity(singularity);
            level.addFreshEntity(storm);
            singularity.addTag("hc5_ready");
            singularity.addTag("hc4_singularidad");
            storm.addTag("hc5_ready");
            storm.addTag("hc4_tempestad");
            singularity.setTarget(p);
            if (i==0) singularity.ignite();
            Singularity.tick(singularity,level,0,100);
            check(!episode.contains("secret"),"no credit before taking cover "+i);
            storm.discard();
            for (int y=0;y<4;y++) level.setBlockAndUpdate(base.above(y),Blocks.STONE.defaultBlockState());
            Singularity.tick(singularity,level,1,100);
            check(episode.getCompound("secret").getBoolean(p.getStringUUID())==(i==2),
                List.of("manual ignition excluded","16.01 out of range","solid cover after valid trigger at 16").get(i));
            for (int y=0;y<4;y++) level.setBlockAndUpdate(base.above(y),savedWall.get(y));
            singularity.discard();
        }
        check(!BestiaryGoals.claim(p,60,false),"escape stays secret before dawn");
    }

    private static void episode(ServerPlayer p, WorldEvent e, boolean die) {
        var clock = WorldEvents.get(p.server).natural;
        var host = new EventCalendar.Visitor(p.getUUID(), 0, 60, 0, e);
        var people = List.of(host);
        var events = EnumSet.of(e);
        long start = 1440000L + (e.nightOnly() ? 12000 : 0);
        clock.begin(e, host, new EventCalendar.Window(61, start, true, events), people);
        EventCalendar.Notice notice = null;
        for (int i = 1; i <= 720 && clock.current() != null; i++) {
            long time = start + 20L*i;
            notice = clock.step(new EventCalendar.Window(1 + (int)(time / WorldDays.LENGTH), time, true, events), people);
            if (e==COLLAPSE && i==25 && EventGoal.OFFBEAT.day(history(p))==0) cover(p);
            if (die && i == 50) clock.died(p.getUUID());
        }
        check(notice != null && notice.phase().equals("end") && notice.winners().contains(p.getUUID()) != die,
            e + (die ? " death" : " survival"));
    }

    private static void start(ServerPlayer p) {
        for (String cmd : List.of("hc5_profile advanced", "gamerule doDaylightCycle false", "time set 1000"))
            p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withSuppressedOutput(), cmd);
        reset(p);
        check(BestiaryGoals.eligible(p) && p.experienceLevel == 0 && blue(p) == 0, "fresh survival account");
        episode(p, FOREST, true);
        pictures(p);
        for (var e : values()) episode(p, e, false);
        check(send(p, FOREST, -2, 0, 0), "new encounter ignores old replacement cooldown");
        payments(p);
        gear(p);
        var inv=p.getInventory();
        int before=p.experienceLevel;
        inv.setItem(2,new ItemStack(Items.LAPIS_LAZULI,32));
        inv.setItem(40,new ItemStack(Items.LAPIS_LAZULI,64));
        check(send(p,COLLAPSE,1,revision(p),0) && p.experienceLevel==before-10 && blue(p)==64,"seismic I after free credits");
        check(send(p,COLLAPSE,1,revision(p),1) && p.experienceLevel==before-28 && blue(p)==0,"seismic II exact charge");
        var page=EventBook.snapshot(p,settings(),61).getCompound("collapse");
        check(page.getInt("maxRank")==2 && !send(p,COLLAPSE,1,revision(p),2),"seismic II cap");
        for (var e : List.of(STORM, HORIZON, COLLAPSE)) relic(p, e);
        compatibility(p);
        reset(p);
        BestiaryGoals.ledger(p).putInt("corruptor", settings().studyKills.get());
        cloud = cloud(p);
        started = p.server.overworld().getGameTime();
    }

    private static void pictures(ServerPlayer p) {
        var inv = p.getInventory();
        check(!send(p, FOREST, -1, 0, 0) && send(p, FOREST, -2, 0, 0) && !send(p, FOREST, -2, 0, 0), "death gives one landscape only");
        var painting = inv.removeItemNoUpdate(1);
        var level = p.server.overworld();
        long due = level.getDayTime() + WorldDays.WEEK;
        level.setDayTime(due - 1);
        check(!send(p, FOREST, -5, 0, 0), "one tick before week");
        level.setDayTime(due);
        p.containerMenu.setCarried(painting);
        check(!send(p, FOREST, -5, 0, 0), "same landscape on cursor");
        p.containerMenu.setCarried(ItemStack.EMPTY);
        painting.set(DataComponents.CUSTOM_NAME, Component.literal("Mi bosque"));
        inv.setItem(40, painting);
        check(EventBook.snapshot(p, settings(), 61).getCompound("forest").getBoolean("carryingPicture"), "renamed landscape in book");
        check(!send(p, FOREST, -5, 0, 0), "renamed landscape in offhand");
        inv.setItem(40, Collectibles.landscape(SAND));
        check(send(p, FOREST, -5, 0, 0) && !send(p, FOREST, -5, 0, 0), "different landscape at week boundary");
        reset(p);
    }

    private static void payments(ServerPlayer p) {
        var inv = p.getInventory();
        var h = history(p);
        reset(p);
        for (int i = 1; i < 36; i++) inv.setItem(i, new ItemStack(Items.STONE, 64));
        inv.setItem(1, new ItemStack(Items.LAPIS_LAZULI, 57));
        check(!send(p, SAND, -1, 0, 0) && !BestiaryGoals.claim(p, 44, false) && blue(p) == 57
            && p.experienceLevel == 0 && !h.getBoolean("claimed_sand"), "full inventory short by one, no partial payment");
        inv.setItem(1, new ItemStack(Items.LAPIS_LAZULI, 56));
        check(send(p, SAND, -1, 0, 0) && !send(p, SAND, -1, 0, 0) && !BestiaryGoals.claim(p, 44, false)
            && p.experienceLevel == 3 && blue(p) == 64 && h.getBoolean("claimed_sand"), "event then 44, exact merge");
        reset(p);
        check(BestiaryGoals.claim(p, 49, false) && !send(p, STORM, -1, 0, 0) && !BestiaryGoals.claim(p, 49, false)
            && p.experienceLevel == 9 && blue(p) == 16 && h.getBoolean("claimed_storm"), "49 then event");
        h.putBoolean("chainMaster", true);
        check(!BestiaryGoals.claim(p, 55, false) && BestiaryGoals.snapshot(p).getCompound("55").getBoolean("paid")
            && p.experienceLevel == 9 && blue(p) == 16, "legacy chainMaster");
        settings().goals.rewards.set(false);
        check(!send(p, FOREST, -1, 0, 0) && !BestiaryGoals.claim(p, 45, false), "rewards disabled");
        settings().goals.rewards.set(true);
        settings().goals.automatic.set(true);
        check(BestiaryGoals.claim(p, 45, true) && !send(p, FOREST, -1, 0, 0) && blue(p) == 24, "automatic shares payment");
        settings().goals.automatic.set(false);
        // An old win counts for its one-time payment, even without a power on record.
        h.remove("learned_mist");
        var old = EventBook.snapshot(p, settings(), 61).getCompound("mist");
        check(old.getBoolean("claimAllowed") && !old.getBoolean("learned"), "old win shows only the payment");
        check(send(p, MIST, -1, 0, 0) && !BestiaryGoals.claim(p, 46, false)
            && EventBook.snapshot(p, settings(), 61).getCompound("mist").getBoolean("claimed"), "old win shared payment");
        h.putInt("learned_mist", 1);
        check(send(p,COLLAPSE,-1,0,0) && !send(p,COLLAPSE,-1,0,0)
            && h.getInt("learned_collapse")==1 && !send(p,COLLAPSE,1,revision(p),0),
            "collapse pays once and refuses invalid gear");
        check(!BestiaryGoals.claim(p,52,false) && BestiaryGoals.snapshot(p).getCompound("52").getBoolean("paid")
            && !BestiaryGoals.claim(p,56,false) && EventGoal.OFFBEAT.day(h)>0, "shared 52, locked 56, earned 60");
        EventGoal.LIGHT.record(h, 61);
        for (int i = 2; i < 35; i++) inv.setItem(i, new ItemStack(Items.STONE));
        int before = p.experienceLevel;
        check(!BestiaryGoals.claim(p, 59, false) && inv.countItem(Items.POTION) == 0 && p.experienceLevel == before, "two potions require two slots");
        inv.setItem(34, ItemStack.EMPTY);
        check(BestiaryGoals.claim(p, 59, false) && inv.countItem(Items.POTION) == 2 && p.experienceLevel == before + 6, "both potions and six levels");
        before = p.experienceLevel;
        check(!BestiaryGoals.claim(p,60,false) && !EventGoal.OFFBEAT.paid(h) && before==p.experienceLevel,
            "no partial disc payment");
        inv.setItem(33,ItemStack.EMPTY);
        check(BestiaryGoals.claim(p,60,false) && !BestiaryGoals.claim(p,60,false) && before+10==p.experienceLevel
            && inv.getItem(33).is(Collectibles.THUNDER_DISC.get()) && inv.getItem(33).has(DataComponents.JUKEBOX_PLAYABLE)
            && p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.JUKEBOX_SONG)
                .getHolder(Collectibles.THUNDER_SONG).isPresent(),"60 playable disc and ten levels");
        var level = p.serverLevel();
        var pos = p.blockPosition().above(4);
        var original = level.getBlockState(pos);
        level.setBlockAndUpdate(pos,Blocks.JUKEBOX.defaultBlockState());
        var box = (net.minecraft.world.level.block.entity.JukeboxBlockEntity)level.getBlockEntity(pos);
        box.setTheItem(inv.removeItemNoUpdate(33));
        var player = box.getSongPlayer();
        check(player.isPlaying() && player.getSong().lengthInTicks()==3200 && box.getComparatorOutput()==13
            && player.getSong().soundEvent().value().getLocation().toString().equals("hc5core:music.despues_del_trueno"),
            "After the Thunder actually plays in a jukebox");
        inv.setItem(33,box.splitTheItem(1));
        check(!player.isPlaying() && inv.getItem(33).is(Collectibles.THUNDER_DISC.get()),
            "jukebox stops and returns the awarded record");
        level.setBlockAndUpdate(pos,original);
        int lapisBefore=blue(p);
        inv.setItem(32,ItemStack.EMPTY);
        EventGoal.MAKE_WAY.mastery(p);
        check(BestiaryGoals.claim(p,56,false) && !BestiaryGoals.claim(p,56,false) && before+19==p.experienceLevel
            && blue(p)==lapisBefore+32,"56 mastery reward");
        EventGoal.sync(p, settings());
        boolean enabled = settings().events.enabled.get();
        for (boolean all : List.of(false,true)) {
            settings().events.enabled.set(all);
            var totals = BestiaryGoals.objective(p,1).getString();
            var expected = Component.translatable("hc5core.book.treeSummary",all ? 52 : 50,all ? 6 : 5);
            check(totals.endsWith(expected.getString()), "root summary, all events="+all);
        }
        settings().events.enabled.set(enabled);
        var nodes = new java.util.ArrayList<net.minecraft.advancements.AdvancementHolder>();
        for (var g : EventGoal.values())
            nodes.add(p.server.getAdvancements().get(ResourceLocation.parse("hc5core:events/" + g.path)));
        var positions = new java.util.HashSet<String>();
        for (var node : GoalTree.display(p,java.util.Set.copyOf(nodes),nodes)) {
            var display = node.value().display().orElseThrow();
            check(positions.add(display.getX()+"/"+display.getY()),"unique position "+node.id());
        }
        for (var g : EventGoal.values()) if (g.day(h) > 0) {
            var adv = p.server.getAdvancements().get(ResourceLocation.parse("hc5core:events/" + g.path));
            check(adv != null && p.getAdvancements().getOrStartProgress(adv).isDone(), "advancement " + g.id);
        }
    }

    private static void gear(ServerPlayer p) {
        var inv = p.getInventory();
        var h = history(p);
        reset(p);
        for (var e : values()) {
            var power = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(
                ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("hc5core:" + e.power())));
            check(!power.is(EnchantmentTags.TRADEABLE) && !power.is(EnchantmentTags.ON_RANDOM_LOOT)
                && !power.is(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT) && !power.is(EnchantmentTags.ON_TRADED_EQUIPMENT)
                && !power.is(EnchantmentTags.IN_ENCHANTING_TABLE)
                && power.tags().noneMatch(tag -> tag.location().getPath().startsWith("trades/")), e + " excluded from vanilla pools");
            var base = new ItemStack(switch (e) {
                case SAND, COLLAPSE -> Items.DIAMOND_BOOTS;
                case MIST -> Items.DIAMOND_SWORD;
                case VISITORS, HORIZON -> Items.DIAMOND_CHESTPLATE;
                case STORM -> Items.BOW;
                case FOREST -> Items.DIAMOND_LEGGINGS;
                case DEPTHS -> Items.DIAMOND_HELMET;
                default -> throw new AssertionError();
            });
            inv.setItem(1, base.copy());
            inv.setItem(2, base.copy());
            int rev = revision(p);
            int before = p.experienceLevel;
            check(!send(p, e, 1, rev, 1) && send(p, e, 1, rev, 0) && !send(p, e, 1, rev, 0)
                && !send(p, e, 2, rev, 0) && inv.getItem(1).getEnchantments().getLevel(power) == 1
                && p.experienceLevel == before && blue(p) == 0, e + " free I, rank and duplicate guards");
            check(!send(p, e, 1, revision(p), 1) && p.experienceLevel == before, e + " missing lapis");
            var menu = new AnvilMenu(1, inv);
            menu.getSlot(0).set(base.copy());
            menu.getSlot(1).set(inv.getItem(1).copy());
            check(menu.getSlot(2).getItem().isEmpty(), e + " anvil transfer refused");
            menu.getSlot(1).set(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(power, 1)));
            check(menu.getSlot(2).getItem().isEmpty(), e + " stored power refused");
            if (e == SAND) {
                var worn = inv.getItem(1).copy();
                worn.setDamageValue(55);
                menu.getSlot(0).set(worn);
                menu.getSlot(1).set(new ItemStack(Items.DIAMOND));
                menu.setItemName("Mis botas");
                var result = menu.getSlot(2).getItem();
                check(!result.isEmpty() && result.getDamageValue() == 0 && result.getEnchantments().getLevel(power) == 1
                    && result.getHoverName().getString().equals("Mis botas"), "repair and rename");
            }
            episode(p, e, false);
            check(EventBook.snapshot(p, settings(), 61).getCompound(e.id()).getInt("free") == 1
                && send(p, e, 2, revision(p), 0) && inv.getItem(2).getEnchantments().getLevel(power) == 1
                && p.experienceLevel == before && blue(p) == 0 && h.getInt("used_" + e.id()) == 2,
                e + " second win, free I on another piece");
        }
        p.giveExperienceLevels(100);
        inv.setItem(1, new ItemStack(Items.DIAMOND_BOOTS));
        inv.setItem(2, new ItemStack(Items.LAPIS_LAZULI, 32));
        inv.setItem(40, new ItemStack(Items.LAPIS_LAZULI, 64));
        int rev = revision(p);
        int before = p.experienceLevel;
        inv.setItem(0, ItemStack.EMPTY);
        check(!send(p, SAND, 1, rev, 0) && !BestiaryGoals.claim(p, 50, false), "missing book");
        inv.setItem(0, Bestiary.BOOK.toStack());
        var price = (ModConfigSpec.IntValue) settings().spec.getValues().get("events.eventRules.sand.eventRewards.rank1Levels");
        int old = price.get();
        p.giveExperienceLevels(-before);
        check(!send(p, SAND, 1, rev, 0) && blue(p) == 96 && p.experienceLevel == 0, "insufficient levels");
        p.giveExperienceLevels(before);
        price.set(old + 1);
        EventBook.invalidateQuotes();
        check(!send(p, SAND, 1, rev, 0) && p.experienceLevel == before && blue(p) == 96, "stale price refused");
        check(send(p, SAND, 1, revision(p), 0) && p.experienceLevel == before - old - 1 && blue(p) == 80, "new quote accepted");
        price.set(old);
        EventBook.invalidateQuotes();
        rev = revision(p);
        var item = inv.getItem(1);
        item.set(DataComponents.CUSTOM_NAME, Component.literal("Otras botas"));
        check(!send(p, SAND, 1, rev, 1), "changed slot refused");
        int learned = h.getInt("learned_sand");
        h.remove("learned_sand");
        check(!send(p, SAND, 1, revision(p), 1), "borrowed gear cannot teach or upgrade");
        h.putInt("learned_sand", learned);
        before = p.experienceLevel;
        check(send(p, SAND, 1, revision(p), 1) && send(p, SAND, 1, revision(p), 2)
            && !send(p, SAND, 1, revision(p), 3) && p.experienceLevel == before - 20 && blue(p) == 0
            && inv.getItem(1).getHoverName().getString().equals("Otras botas"), "II then III, exact charge across hands");
    }

    private static void relic(ServerPlayer p, WorldEvent e) {
        reset(p);
        var block = (e == STORM ? StormCore.CORE : e == COLLAPSE ? StormCore.COLLAPSE : StormCore.HORIZON).get();
        var pos = p.blockPosition().below();
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        check(send(p, e, -3, 0, 0) && !send(p, e, -3, 0, 0) && send(p, e, -3, 1, 0), e + " relic edition");
        var first = new BlockPlaceContext(p, InteractionHand.MAIN_HAND, p.getInventory().getItem(1), hit);
        var second = new BlockPlaceContext(p, InteractionHand.MAIN_HAND, p.getInventory().getItem(2), hit);
        check(block.getStateForPlacement(first) == null && block.getStateForPlacement(second) != null, e + " obsolete relic rejected");
    }

    private static void compatibility(ServerPlayer p) {
        var profiles = settings();
        for (String id : List.of("cazador", "kamikaze")) {
            var mob = new net.minecraft.world.entity.monster.Creeper(net.minecraft.world.entity.EntityType.CREEPER, p.serverLevel());
            mob.addTag("hc4_" + id);
            mob.setGlowingTag(true);
            var tag = mob.saveWithoutId(new CompoundTag());
            tag.remove("hc5LocalOutline");
            mob.load(tag);
            check(!mob.hasGlowingTag(), id + " clears legacy permanent outline");
            mob.setGlowingTag(true);
            mob.load(mob.saveWithoutId(new CompoundTag()));
            check(mob.hasGlowingTag(), id + " keeps later manual outline");
        }
        var data = BestiaryGoals.ledger(p);
        var trophy = new CompoundTag();
        trophy.putLong("day", 1);
        trophy.putInt("levels", 12);
        trophy.putBoolean("paid", true);
        trophy.putBoolean("trophyPending", true);
        data.put("28", trophy);
        int before = p.experienceLevel;
        check(BestiaryGoals.snapshot(p).getCompound("28").getBoolean("trophyOnly")
            && BestiaryGoals.claim(p, 28, false) && trophy.getBoolean("trophyClaimed")
            && p.experienceLevel == before && !BestiaryGoals.claim(p, 28, false), "old trophy, no repeat levels");
        var sand = (ModConfigSpec.BooleanValue) profiles.spec.getValues().get("events.sand");
        var corruptor = (ModConfigSpec.BooleanValue) profiles.spec.getValues().get("corruptor.enabled");
        var journal = Bestiary.journal(p);
        var page = EventCalendar.section(journal, "corruptor");
        page.putLong("first", 1);
        page.putInt("kills", 7);
        var copy = journal.copy();
        profiles.events.enabled.set(true);
        var goals = BestiaryGoals.snapshot(p);
        check(!goals.contains("58") && goals.contains("59") && goals.contains("53"), "secret and public visibility");
        sand.set(false);
        corruptor.set(false);
        var hidden = Bestiary.snapshot(p);
        check(!hidden.contains("corruptor") && !hidden.getCompound("goals").contains("21")
            && !hidden.getCompound("goals").contains("44") && !hidden.getCompound("events").contains("sand")
            && !hidden.getCompound("events").contains("mist"), "hidden variant, related events and goals");
        sand.set(true);
        corruptor.set(true);
        profiles.events.enabled.set(false);
        for (var balance : Balance.values()) {
            p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withSuppressedOutput(), "hc5_profile " + balance.id());
            var book = Bestiary.snapshot(p);
            check(book.contains("corruptor") && journal.equals(copy) && book.getCompound("goals").getCompound("44").getBoolean("paid")
                && book.getCompound("events").getCompound("sand").getBoolean("claimed")
                && book.getString("profile").equals(balance.id()) && book.getCompound("acechador").getInt("stage") == 0,
                "restored " + balance + ", no accidental discovery");
        }
    }

    private static AreaEffectCloud cloud(ServerPlayer p) {
        var area = new AreaEffectCloud(p.serverLevel(), p.getX(), p.getY(), p.getZ());
        p.serverLevel().addFreshEntity(area);
        p.server.getCommands().performPrefixedCommand(area.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
            "function hc4:cloud/convert with storage hc4:variant_profiles abilities.corruptor");
        return area;
    }

    private static int phase;
    private static void gas(ServerPlayer p) {
        long now = p.server.overworld().getGameTime();
        var ledger = BestiaryGoals.ledger(p);
        if (phase == 0 && now - started >= 210) {
            check(ledger.contains("21") && !ledger.contains("35") && p.isAlive(), "21 in ordinary cloud");
            cloud.discard();
            p.removeAllEffects();
            cloud = cloud(p);
            started = now;
            phase++;
        } else if (phase == 1 && now - started >= 25) {
            check(CorruptorGas.contains(p) && WorldEvents.get(p.server).natural.current() == null, "ordinary gas, no encounter");
            p.connection.teleport(p.getX() + CombatSettings.GAS_RADIUS + 4, p.getY(), p.getZ(), 0, 0);
            check(!CorruptorGas.contains(p), "outside at milk");
            new ItemStack(Items.MILK_BUCKET).finishUsingItem(p.serverLevel(), p);
            started = now;
            phase++;
        } else if (phase == 2 && now - started >= 105) {
            check(ledger.contains("35") && !CorruptorGas.contains(p), "35 milk and five seconds outside");
            check(BestiaryGoals.claim(p, 35, false) && ledger.getCompound("35").getBoolean("trophyClaimed"), "35 trophy");
            cloud.discard();
            levels = p.experienceLevel;
            lapis = blue(p);
            var pending=EventCalendar.section(history(p),Seismic.RECOVERY);
            pending.putInt("cm",1234);
            pending.putInt("hits",2);
            saved = history(p).copy();
            WorldEvents.get(p.server).setDirty();
            reopen = true;
        }
    }

    private static void restored(ServerPlayer p) {
        var h = history(p);
        for (String key : List.of("wins", "encounters", "deaths", "claimed_sand", "claimed_storm", "learned_sand",
            "used_sand", "pictureAfter_forest", "coreEdition", "horizonEdition", "collapseEdition", "used_collapse", Seismic.RECOVERY, "chainMaster", "paid_borrowed_light", "paid_make_way", "paid_offbeat", "claimed_collapse"))
            check(saved.contains(key) && saved.get(key).equals(h.get(key)), "restored " + key);
        check(p.isHolding(Bestiary.BOOK.get()) && !BestiaryGoals.claim(p, 44, false) && !send(p, STORM, -1, 0, 0)
            && !BestiaryGoals.claim(p,52,false) && !BestiaryGoals.claim(p,56,false) && !BestiaryGoals.claim(p,60,false)
            && !BestiaryGoals.claim(p, 55, false) && !BestiaryGoals.claim(p, 59, false)
            && p.experienceLevel == levels && blue(p) == lapis, "reload cannot repay");
        check(BestiaryGoals.ledger(p).getCompound("35").getBoolean("trophyClaimed")
            && Bestiary.journal(p).getCompound("corruptor").getInt("kills") == 7, "restored journal and trophy");
        System.out.println("ECON checks=" + checks + " failures=" + failures);
        done = true;
    }
}
