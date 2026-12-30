package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Balance;
import ar.hardcorecreepers.core.Growth;
import ar.hardcorecreepers.core.Bestiary;
import ar.hardcorecreepers.core.BestiaryStats;
import ar.hardcorecreepers.core.CreeperBlast.Variant;
import ar.hardcorecreepers.core.BestiaryRoster;
import ar.hardcorecreepers.core.EventGoal;
import java.util.Arrays;
import java.util.BitSet;
import java.util.stream.IntStream;
import ar.hardcorecreepers.core.client.BookRibbon.Section;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public final class BestiaryScreen extends Screen {
    private static final Variant[] ORDER = { Variant.NORMAL, Variant.ACECHADOR, Variant.EMBOSCADOR,
        Variant.DEMOLEDOR, Variant.FLASHBANG, Variant.KAMIKAZE, Variant.CAZADOR, Variant.CORRUPTOR,
        Variant.FANTASMA, Variant.TEMPESTAD, Variant.SINGULARIDAD };
    static final int INK = 0xff392519, RED = 0xff842f21, GREEN = 0xff26533c, FADED = 0xff785237;
    private static final int[] STAGES = {FADED, 0xff27536b, RED, GREEN};
    // A single sheet can also use the space normally reserved for page controls.
    private static final int SINGLE_SHEET = 14, LINES = 12;
    private static final String[] TABS = {"stats", "skills", "habitat", "journal"};
    @FunctionalInterface
    private interface NoteLine {
        void draw(GuiGraphics g, int y);
    }
    private final List<NoteLine> lines = new ArrayList<>();
    private int tipStart = -1;
    private CompoundTag data;
    private int page, tab, sheet, ticks, left, right, top, span;
    private final EventPages phenomena = new EventPages(this);
    private boolean details, bare;
    private Balance previewProfile;
    private int previewDay;
    private Section section = Section.GUIDE;
    private int category, goal;
    // IDs are persisted on the server. Group by activity without renumbering existing awards.
    private static final int SECRETS = 4, PHENOMENA = 5;
    private static final int[][] CATEGORIES = {
        {1,2,3,4,5,6,7},
        {8,14,16,15,9,17,43,10,11,12,13},
        {22,18,25,19,21,20,23,42,24,26,27},
        {28,29,30,31,37,33,32,35,34,36,41},
        {38,39,40,58,59,60},
        {45,44,53,46,47,48,54,49,55,50,52,56,57}
    };
    private BestiaryRoster roster;
    private Variant[] order;
    private int[][] categories;
    private int[] categoryIds;

    private void rebuildIndex(CompoundTag goals) {
        // A missing mask denotes an older server with the full catalog.
        roster = new BestiaryRoster(goals.contains("roster") ? goals.getInt("roster") : (1 << ORDER.length) - 1);
        order = Arrays.stream(ORDER).filter(roster::includes).toArray(Variant[]::new);
        int mask = goals.getInt("eventMask");
        var events = new BitSet();
        EventGoal.bookIds(mask, false).forEach(events::set);
        EventGoal.bookIds(mask, true).forEach(events::set);
        int[][] filtered = Arrays.stream(CATEGORIES).map(ids -> Arrays.stream(ids)
            .filter(id -> id <= 43 ? roster.visible(id) : events.get(id)).toArray()).toArray(int[][]::new);
        categoryIds = IntStream.of(0, 1, 2, 3, PHENOMENA, SECRETS).filter(i -> filtered[i].length > 0).toArray();
        categories = Arrays.stream(categoryIds).mapToObj(i -> filtered[i]).toArray(int[][]::new);
        page = tab = sheet = goal = category = 0;
        details = false;
        previewProfile = null;
    }

    private static boolean secret(int id) {
        if (id <= 43) return id >= 38 && id <= 40;
        var event = EventGoal.find(id);
        return event != null && event.secret();
    }
    private int position() {
        int[] ids = categories[category];
        for (int i = 0; i < ids.length; i++) if (ids[i] == goal) return i;
        return -1;
    }
    private void adjacent(int step) {
        int[] ids = categories[category];
        int pos = position() + step;
        if (pos >= 0 && pos < ids.length) selectGoal(ids[pos]);
    }
    private static final int[] BAR_COLORS = {0xffc23c32, 0xff689329, 0xffde731d, 0xffedb527};
    private static final ResourceLocation HEART = ResourceLocation.withDefaultNamespace("hud/heart/full");
    private static final ResourceLocation OUTLINE = ResourceLocation.withDefaultNamespace("hud/heart/container");
    private static final ResourceLocation HALF = ResourceLocation.withDefaultNamespace("hud/heart/half");
    private static final ResourceLocation GOLD = ResourceLocation.withDefaultNamespace("hud/heart/absorbing_full");
    private Creeper model;
    private CreeperModel<Creeper> shadow;
    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    private BestiaryScreen(CompoundTag data) {
        super(Component.translatable("item.hc5core.bestiary"));
        this.data = data;
        rebuildIndex(data.getCompound("goals"));
    }

    public static void receive(CompoundTag data) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isAlive() || mc.level == null) return;
        if (mc.screen instanceof BestiaryScreen screen) {
            if (screen.data.equals(data)) return;
            var old = screen.data;
            screen.data = data;
            if (old.getCompound("goals").getInt("roster") != data.getCompound("goals").getInt("roster")
                || old.getCompound("goals").getInt("eventMask") != data.getCompound("goals").getInt("eventMask")) {
                screen.rebuildIndex(data.getCompound("goals"));
                screen.rebuildWidgets();
                return;
            }
            if (screen.section == Section.EVENTS) {
                if (!old.getCompound("events").equals(data.getCompound("events"))
                    || old.getBoolean("eventFailed") != data.getBoolean("eventFailed")) screen.rebuildWidgets();
                else screen.phenomena.updateBook(data);
                return;
            }
            if (screen.section != Section.GUIDE) {
                if (screen.section == Section.RECORD || !old.getCompound("goals").equals(data.getCompound("goals"))
                    || old.getInt("failed") != data.getInt("failed")) screen.rebuildWidgets();
                return;
            }
            if (screen.page > 0) {
                if (!old.getCompound(screen.id()).equals(screen.entry())
                    || !old.getString("weather").equals(data.getString("weather"))
                    || !old.getString("biome").equals(data.getString("biome"))
                    || old.getInt("study") != data.getInt("study")) screen.rebuildWidgets();
            } else {
                for (var variant : screen.order) {
                    String id = variant.getSerializedName();
                    if (old.getCompound(id).getInt("stage") != data.getCompound(id).getInt("stage")
                        || old.getCompound(id).getBoolean("open") != data.getCompound(id).getBoolean("open")) {
                        screen.rebuildWidgets();
                        break;
                    }
                }
            }
        } else if (data.getBoolean("open") && mc.screen == null) mc.setScreen(new BestiaryScreen(data));
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void tick() {
        if (minecraft.player == null || !minecraft.player.isAlive() || !minecraft.player.isHolding(Bestiary.BOOK.get())) {
            onClose();
        } else if (++ticks % 40 == 0) Bestiary.refresh();
    }

    static Component tr(String key, Object... args) {
        return Component.translatable("hc5core.book." + key, args);
    }

    private static Component name(String id, int stage) {
        return stage == 0 ? Component.literal("?????") : Component.translatable("hc5core.variant." + id);
    }

    private static Component status(CompoundTag entry) {
        int stage = entry.getInt("stage");
        return stage == 0 && !entry.getBoolean("open") ? tr("locked") : tr("stage." + stage);
    }

    private String id() { return order[page - 1].getSerializedName(); }
    private CompoundTag entry() { return data.getCompound(id()); }

    private void turn(int target, int section, int subpage) {
        if (target < 0 || target > order.length) return;
        this.section = Section.GUIDE;
        if (target != page || section != tab) details = false;
        previewProfile = null;
        page = target;
        tab = section;
        sheet = subpage;
        flip();
    }

    private void flip() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
        rebuildWidgets();
    }

    @Override
    protected void init() {
        int middle = width / 2;
        span = Math.min(164, middle - 27);
        top = height / 2 - 116;
        left = middle - span - 12;
        right = middle + 12;
        model = null;
        lines.clear();
        tipStart = -1;
        boolean compact = right + span + 33 > width;
        for (Section target : Section.values()) {
            int x = compact ? right + span - 97 + target.ordinal() * 25 : right + span + 10;
            int y = compact ? Math.max(0, top - 8) : top + 29 + target.ordinal() * 30;
            addRenderableWidget(new BookRibbon(x, y, compact, target, target == section, () -> {
                if (target == Section.EVENTS) phenomena.open(null);
                section = target;
                flip();
            }));
        }
        if (section == Section.EVENTS) {
            phenomena.init(data, left, right, top, span, this::flip,
                () -> { section = Section.GUIDE; flip(); });
            return;
        }
        if (section != Section.GUIDE) {
            if (section == Section.GOALS) goalLinks();
            else recordLinks();
            link(left, 201, span, tr("guide"), false, () -> turn(0, 0, 0));
            return;
        }
        if (page == 0) {
            for (int i = 0; i < order.length; i++) {
                String id = order[i].getSerializedName();
                int stage = data.getCompound(id).getInt("stage");
                int target = i + 1;
                addRenderableWidget(new Link(right, top + 32 + 15 * i, span, 14, name(id, stage),
                    status(data.getCompound(id)), STAGES[stage], i % 2 == 0, () -> turn(target, 0, 0)));
            }
        } else {
            int stage = entry().getInt("stage");
            if (stage == 0) {
                shadow = new CreeperModel<>(minecraft.getEntityModels().bakeLayer(ModelLayers.CREEPER));
            } else {
                boolean charged = order[page - 1] == Variant.TEMPESTAD;
                model = new Creeper(EntityType.CREEPER, minecraft.level) {
                    @Override public boolean isPowered() { return charged; }
                };
            }
            if (stage >= 2) {
                int collapsedWidth = (span - font.width(tr(TABS[tab])) - 22) / (TABS.length - 1);
                int x = right;
                for (int i = 0; i < TABS.length; i++) {
                    int index = i;
                    int w = i == tab ? span - collapsedWidth * (TABS.length - 1) : collapsedWidth;
                    addRenderableWidget(new EntryTab(x, top + 15, w, tr(TABS[i]), i, i == tab,
                        () -> turn(page, index, 0)));
                    x += w;
                }
                if (tab == 0 && previewProfile != null) {
                    growthControls();
                    navigation();
                    return;
                }
                if (showAttributes()) {
                    if (entry().contains("preview")) link(right, 201, span - 26, tr("progression"), false, () -> {
                        resetPreview();
                        flip();
                    });
                    var gear = !bare && entry().contains("shield") ? tr("shield", entry().getInt("shield"))
                        : tr(bare ? "bare" : "equipped");
                    link(right, 116, span, gear, false, () -> {
                        bare = !bare;
                        rebuildWidgets();
                    });
                    link(right + span - 55, 180, 55, tr("details"), false, () -> {
                        details = true;
                        turn(page, tab, 0);
                    });
                    navigation();
                    return;
                }
                contents(entry(), stage);
                int sheets = sheets();
                if (tab == 0 && details) link(right + 25, 180, span - 50, tr("summary"), false, () -> {
                    details = false;
                    turn(page, tab, 0);
                });
                sheet = Math.clamp(sheet, 0, Math.max(0, sheets - 1));
                if (sheet > 0) link(right, 180, 24, Component.literal("<"), false, () -> turn(page, tab, sheet - 1));
                if (sheet + 1 < sheets) link(right + span - 24, 180, 24, Component.literal(">"), false,
                    () -> turn(page, tab, sheet + 1));
            } else {
                if (stage == 0 && !entry().getBoolean("open")) {
                    paragraph(entry().getBoolean("enabled") ? tr("wait", entry().getInt("unlock")) : tr("disabled"));
                } else paragraph(tr(stage == 0 ? "find" : "fight"));
                blankLine();
                paragraph(tr("study", data.getInt("study")));
            }
        }
        navigation();
    }

    private boolean showAttributes() {
        return tab == 0 && previewProfile == null && !details && entry().contains("hit3");
    }

    private void resetPreview() {
        previewProfile = Balance.valueOf(data.getString("profile").toUpperCase(java.util.Locale.ROOT));
        previewDay = data.getInt("day");
    }

    private void growthControls() {
        link(right, 54, span, Component.translatable("hc5core.profile." + previewProfile.id()), true, () -> {
            Balance[] all = Balance.values();
            previewProfile = all[(previewProfile.ordinal() + 1) % all.length];
            flip();
        });
        for (int step : new int[]{-10, -1, 1, 10}) {
            int offset = step == -10 ? 0 : step == -1 ? 22 : step == 1 ? span - 39 : span - 21;
            link(right + offset, 73, Math.abs(step) == 10 ? 21 : 17,
                Component.literal((step > 0 ? "+" : "") + step), false, () -> {
                    previewDay = Math.clamp(previewDay + step, 1, Math.max(data.getInt("day"), Math.max(150, entry().getInt("unlock"))));
                    rebuildWidgets();
                });
        }
        link(right, 179, span / 2 - 1, tr("today"), false, () -> { resetPreview(); flip(); });
        link(right + span / 2 + 1, 179, span / 2 - 1, tr("summary"), false, () -> turn(page, 0, 0));
    }

    private String[] growthValues(Growth.Stats stats, double blastBonus) {
        return new String[]{number(Math.round(stats.health() * 100) / 100.0),
            "×" + number(stats.damagePercent() / 100.0 * blastBonus),
            number(Math.round(stats.blocksPerSecond() * 10) / 10.0), number(stats.fuseTicks() / 20.0) + "s"};
    }

    private void growthTable(GuiGraphics g) {
        var p = entry().getCompound("preview").getCompound(previewProfile.id());
        int unlock = entry().getInt("unlock");
        int points = Growth.points(previewDay, previewProfile.pace(), Math.min(previewProfile.cap, data.getInt("statLimit")));
        double portion = Growth.fraction(points, unlock, previewProfile.pace(), previewProfile.cap);
        var base = new Growth.Stats(p.getDouble("maxHealth"), p.getInt("damagePercent"),
            p.getDouble("movementSpeed"), p.getInt("fuseTicks"));
        var limits = new Growth(p.getDouble("hpGain"), p.getDouble("damageGain"),
            p.getDouble("speedGain"), p.getDouble("fuseCut"));
        double bonus = p.contains("blastBonus") ? p.getDouble("blastBonus") : 1;
        String[] initial = growthValues(base, bonus);
        String[] current = growthValues(limits.apply(base, id(), portion, data.getBoolean("scaleDamage")), bonus);
        center(g, tr("simDay", previewDay), right + span / 2, top + 77, INK);
        int first = right + span - 60, last = right + span - 19;
        center(g, tr("base"), first, top + 95, FADED);
        center(g, tr("projected"), last, top + 95, GREEN);
        String[] keys = {"health", "damage", "groundSpeed", "shortFuse"};
        for (int i = 0; i < keys.length; i++) {
            int y = top + 107 + i * 13;
            if (i % 2 == 0) g.fill(right, y - 2, right + span, y + 10, 0x2077452d);
            g.drawString(font, tr(keys[i]), right + 1, y, INK, false);
            center(g, Component.literal(decimal(initial[i])), first, y, FADED);
            center(g, Component.literal(decimal(current[i])), last, y, GREEN);
        }
        boolean fixed = limits.apply(base, id(), 1, data.getBoolean("scaleDamage")).equals(base);
        meter(g, right, top + 159, span, fixed ? 0 : BestiaryStats.segments(portion, 1), GREEN);
        center(g, previewDay < unlock ? tr("availableDay", unlock) : fixed ? tr("fixed") : tr("growthProgress", Math.round(portion * 100)),
            right + span / 2, top + 169, FADED);
    }

    private void navigation() {
        if (sandLink()) link(right, 201, span - 25, tr("event.link"), false, () -> {
            phenomena.open(ar.hardcorecreepers.core.WorldEvent.SAND);
            section = Section.EVENTS;
            flip();
        });
        if (page > 0) link(left, 201, 24, Component.literal("<"), false, () -> turn(page - 1, 0, 0));
        if (page < order.length) link(right + span - 24, 201, 24, Component.literal(">"), false, () -> turn(page + 1, 0, 0));
        if (page > 0) link(left + 28, 201, span - 28, tr("index"), false, () -> turn(0, 0, 0));
        else link(left, 201, span, Component.translatable("gui.done"), false, this::onClose);
    }

    private boolean sandLink() {
        return page > 0 && id().equals("kamikaze") && entry().getInt("stage") > 0
            && data.getCompound("events").getCompound("sand").getInt("encounters") > 0
            && !(showAttributes() && entry().contains("preview"));
    }

    private void selectCategory(int index) {
        category = index;
        selectGoal(0);
    }

    void eventGoalsLink() {
        int index = IntStream.range(0, categoryIds.length).filter(i -> categoryIds[i] == PHENOMENA).findFirst().orElse(-1);
        if (index < 0) return;
        link(right, 201, span, tr("event.goals"), false, () -> {
            section = Section.GOALS;
            selectCategory(index);
        });
    }

    private void selectGoal(int index) {
        goal = index;
        flip();
    }

    private Component goalName(int index) {
        return secret(index) && !earned(award(index)) ? Component.literal("?????") : tr("goal." + index + ".name");
    }

    private CompoundTag award(int index) {
        return data.getCompound("goals").getCompound(Integer.toString(index));
    }

    private static boolean earned(CompoundTag award) { return award.contains("day"); }

    private Component reward(CompoundTag award) {
        int levels = award.getInt("levels");
        if (award.contains("lapis") && award.getInt("lapis") > 0)
            return tr("event.bonus", levels, award.getInt("lapis"));
        var text = tr(levels == 1 ? "oneLevel" : "levelsAward", levels).copy();
        if (award.getBoolean("items")) text.append(" · ").append(tr("items." + goal));
        if (award.getBoolean("trophyPending") || award.getBoolean("trophyClaimed")) {
            var item = Component.translatable("block.hc5core.trophy_" + award.getString("trophy"));
            if (award.getBoolean("trophyOnly")) return item;
            text.append(" · ").append(item);
        }
        return text;
    }

    private void goalLinks() {
        var goals = data.getCompound("goals");
        for (int i = 0; i < categories.length; i++) {
            int index = i;
            int done = 0;
            for (int j : categories[i]) if (earned(award(j))) done++;
            addRenderableWidget(new Link(left, top + 32 + i * 16, span, 15, tr("category." + categoryIds[i]),
                Component.literal(done + "/" + categories[i].length), i == category ? GREEN : FADED,
                i == category, () -> selectCategory(index)));
        }
        int[] ids = categories[category];
        if (goal == 0) {
            int spacing = Math.min(14, 164 / Math.max(1, ids.length));
            for (int row = 0; row < ids.length; row++) {
                int i = ids[row];
                int index = i;
                var a = award(i);
                Component status = earned(a) ? tr(a.getBoolean("paid") ? "paid" : "claim")
                    : a.contains("studyFirst") ? tr("studyLock")
                    : a.isEmpty() ? Component.literal("—") : Component.literal(a.getInt("progress") + "/" + a.getInt("target"));
                addRenderableWidget(new Link(right, top + 33 + row * spacing, span, spacing, goalName(i),
                    status, earned(a) ? a.getBoolean("paid") ? GREEN : RED : FADED, row % 2 == 0, () -> selectGoal(index), i));
            }
        } else {
            if (award(goal).getBoolean("canReplace")) {
                claimButton(tr(goal == 7 ? "reprint" : "replace"), -goal);
            } else if (earned(award(goal)) && !award(goal).getBoolean("paid") && goals.getBoolean("eligible")
                && goals.getBoolean("rewards")) {
                claimButton(tr("claimReward"), goal);
            }
            if (position() > 0) link(right, 201, 22, Component.literal("<"), false, () -> adjacent(-1));
            link(right + 23, 201, span - 46, tr("list"), false, () -> selectGoal(0));
            if (position() + 1 < ids.length) link(right + span - 22, 201, 22, Component.literal(">"), false, () -> adjacent(1));
        }
    }

    private void claimButton(Component label, int id) {
        int width = Math.min(span, font.width(label) + 40);
        claimButton(right + (span - width) / 2, width, label, () -> Bestiary.claim(id));
    }

    void claimButton(int x, int width, Component label, Runnable claim) {
        actionButton(x, width, label, true, claim);
    }

    void actionButton(int x, int width, Component label, boolean gift, Runnable claim) {
        addRenderableWidget(new Button(x, top + 174, width, 20, label,
            button -> claim.run(), narration -> narration.get()) {
            @Override
            protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
                boolean hover = isHoveredOrFocused();
                int x = getX(), y = getY(), w = getWidth(), h = getHeight();
                g.fill(x, y, x + w, y + h, 0xff522e1c);
                g.fill(x + 1, y + 1, x + w - 1, y + h - 1, hover ? 0xffffdf81 : 0xffc78b36);
                g.fill(x + 2, y + 2, x + w - 2, y + h - 2, hover ? 0xff397148 : GREEN);
                g.fill(x + 2, y + 2, x + w - 2, y + 3, 0x48ffffff);
                g.fill(x + 2, y + h - 4, x + w - 2, y + h - 2, 0x39000000);
                if (gift) rewardBadge(g, x + (w - font.width(label) - 14) / 2, y + 5, false, hover);
                center(g, fit(label, w - (gift ? 20 : 6)), x + w / 2 + (gift ? 7 : 0), y + 6, 0xfffff1c7);
            }
        });
    }

    int wrapped(GuiGraphics g, Component value, int x, int y, int color) {
        for (var line : font.split(value, span)) {
            g.drawString(font, line, x, top + y, color, false);
            y += 10;
        }
        return y;
    }

    private void goals(GuiGraphics g) {
        var goals = data.getCompound("goals");
        var a = award(goal);
        row(g, 134, "catalog", goals.getInt("completed") + "/" + java.util.Arrays.stream(categories).mapToInt(ids -> ids.length).sum());
        row(g, 146, "pending", goals.getInt("pending"));
        boolean active = !a.isEmpty();
        if (active) {
            if (data.getInt("failed") == goal && !a.getBoolean("paid")
                || data.getInt("failed") == -goal && a.getBoolean("canReplace"))
                center(g, tr("full"), left + span / 2, top + 162, RED);
            else if (a.contains("studyFirst")) row(g, 160, "studyRemaining", a.getInt("studyRemaining"));
            else if (earned(a)) row(g, 160, "earned", tr("level", a.getLong("day")));
            else row(g, 160, "goalProgress", a.getInt("progress") + "/" + a.getInt("target"));
        }
        if (a.getBoolean("paid")) {
            if (!a.getBoolean("canReplace")) {
                int days = a.getInt("replacementDays");
                if (days > 0) center(g, tr("replaceIn", tr(days == 1 ? "oneDay" : "days", days)), left + span / 2, top + 181, FADED);
                var paid = tr("paid");
                rewardBadge(g, right + (span - font.width(paid)) / 2 - 8, top + 179, true, false);
                center(g, paid, right + span / 2 + 7, top + 180, GREEN);
            }
        }
        else if (secret(goal) && !active) wrapped(g, tr("secretLocked"), left, 162, FADED);
        else if (!goals.getBoolean("eligible") || !goals.getBoolean("rewards"))
            center(g, tr(!goals.getBoolean("eligible") ? "pausedGoals" : "noRewards"), left + span / 2, top + 181, RED);
        else if (!active) wrapped(g, tr("howToClaim"), left, 162, GREEN);
        else if (a.contains("studyFirst")) wrapped(g, tr("studyFirst",
            Component.translatable("hc5core.variant." + a.getString("studyFirst"))), left, 175, RED);
        else if (!earned(a)) meter(g, left, top + 180, span, Math.min(9,
            BestiaryStats.segments(a.getInt("progress"), a.getInt("target"))), GREEN);
        center(g, tr("category." + categoryIds[category]).copy().withStyle(ChatFormatting.BOLD), right + span / 2, top + 17, RED);
        if (goal == 0) {
            center(g, tr("page", category + 1, categories.length), right + span / 2, top + 205, FADED);
            return;
        }
        g.renderFakeItem(GoalIcons.at(active && !a.contains("studyFirst") ? goal : 0), right, top + 35);
        int y = 36;
        for (var line : font.split(goalName(goal).copy().withStyle(ChatFormatting.BOLD), span - 20)) {
            g.drawString(font, line, right + 20, top + y, GREEN, false);
            y += 10;
        }
        y = Math.max(56, y + 4);
        if (secret(goal) && !active) {
            y = wrapped(g, tr("hint").copy().withStyle(ChatFormatting.BOLD), right, y, GREEN) + 3;
            y = wrapped(g, tr("hint." + goal), right, y, INK) + 9;
            wrapped(g, tr("secret"), right, y, FADED);
            return;
        }
        var task = a.getBoolean("noMuseum") ? tr("noMuseum") : a.contains("alternative")
            ? tr("alternative", Component.translatable("hc5core.variant." + a.getString("alternative")), a.getInt("target"))
            : goal == 16 && roster.specials() == 0 ? tr("normalStreak", a.getInt("target"))
            : goal == 39 ? tr("groupPhoto", roster.photoTarget())
            : tr("goal." + goal + ".task", a.getInt("target"));
        var prize = active ? reward(a) : tr("goal." + goal + ".reward");
        int rows = font.split(task, span).size() + font.split(prize, span).size() + 1;
        int step = Math.min(10, (171 - y - 5) / rows);
        for (var line : font.split(task, span)) {
            g.drawString(font, line, right, top + y, INK, false);
            y += step;
        }
        y += step == 10 ? 7 : 4;
        g.drawString(font, tr(active ? "reward" : "prize").copy().withStyle(ChatFormatting.BOLD), right, top + y, RED, false);
        y += step + 1;
        for (var line : font.split(prize, span)) {
            g.drawString(font, line, right, top + y, INK, false);
            y += step;
        }
    }

    private int countWidth(String key) {
        return Math.max(span >= 150 ? 40 : 26, font.width(tr(key)) + 4);
    }

    private void recordLinks() {
        int killsWidth = countWidth("kills"), deathsWidth = countWidth("deaths");
        int killsX = right + span - deathsWidth - killsWidth / 2;
        int deathsX = right + span - deathsWidth / 2;
        for (int i = 0; i < order.length; i++) {
            int target = i + 1;
            String id = order[i].getSerializedName();
            var p = data.getCompound(id);
            int stage = p.getInt("stage");
            var history = p.getCompound("history");
            var label = name(id, stage);
            String kills = stage == 3 ? Integer.toString(history.getInt("kills")) : "—";
            String deaths = stage == 3 ? Integer.toString(history.getInt("deaths")) : "—";
            var message = label.copy().append(" · ");
            if (stage == 3) message.append(tr("kills")).append(" " + kills + " · ").append(tr("deaths")).append(" " + deaths);
            else message.append(tr("study", data.getInt("study")));
            var killsText = fit(Component.literal(kills), killsWidth - 2);
            var deathsText = fit(Component.literal(deaths), deathsWidth - 2);
            int nameWidth = killsX - right - font.width(killsText) / 2 - 9;
            var visibleName = fit(label, nameWidth);
            boolean shade = i % 2 == 0;
            var link = new Button(right, top + 32 + 15 * i, span, 14, message,
                button -> turn(target, stage >= 2 ? 3 : 0, 0), narration -> narration.get()) {
                @Override
                protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
                    int x = getX(), y = getY();
                    boolean hover = isHoveredOrFocused();
                    if (hover || shade) g.fill(x, y, x + span, y + 14, hover ? 0xff77452d : 0x2062300c);
                    g.fill(x, y + 3, x + 2, y + 11, STAGES[stage]);
                    g.drawString(font, visibleName, x + 5, y + 4, hover ? 0xffffedc2 : INK, false);
                    center(g, killsText, killsX, y + 4,
                        hover ? 0xffffedc2 : stage == 3 ? GREEN : FADED);
                    center(g, deathsText, deathsX, y + 4,
                        hover ? 0xffffedc2 : stage == 3 ? RED : FADED);
                }
            };
            if (stage < 3 || font.width(label) > nameWidth
                || font.width(kills) > killsWidth - 2 || font.width(deaths) > deathsWidth - 2)
                link.setTooltip(Tooltip.create(message));
            addRenderableWidget(link);
        }
    }

    private void record(GuiGraphics g) {
        var totals = data.getCompound("totals");
        row(g, 37, "progress", data.getInt("percent") + "%");
        bar(g, 49, data.getInt("percent"), 100, GREEN);
        row(g, 62, "kills", totals.getLong("kills"));
        row(g, 75, "deaths", totals.getLong("deaths"));
        row(g, 88, "encounters", totals.getLong("encounters"));
        row(g, 101, "studied", data.getInt("studied") + "/" + order.length);
        row(g, 114, "trophies", data.getCompound("goals").getInt("trophies") + "/" + order.length);
        g.fill(left, top + 126, left + span, top + 127, 0xffbc905e);
        int y = 131;
        for (String key : new String[]{"top", "first", "last"}) {
            g.drawString(font, tr(key), left, top + y, FADED, false);
            Component value = !totals.contains(key) ? Component.literal("—")
                : key.equals("top") ? name(totals.getString(key), 1) : time(totals.getLong(key));
            g.drawString(font, value, left, top + y + 10, GREEN, false);
            y += 23;
        }
        int killsWidth = countWidth("kills"), deathsWidth = countWidth("deaths");
        g.drawString(font, tr("byVariant").copy().withStyle(ChatFormatting.BOLD), right + 4, top + 17, RED, false);
        center(g, tr("kills"), right + span - deathsWidth - killsWidth / 2, top + 17, GREEN);
        center(g, tr("deaths"), right + span - deathsWidth / 2, top + 17, RED);
        center(g, tr("openEntry"), right + span / 2, top + 205, FADED);
    }

    Component fit(Component label, int width) {
        return font.width(label) <= width ? label :
            Component.literal(font.plainSubstrByWidth(label.getString(), Math.max(0, width - font.width("…"))) + "…");
    }

    void link(int x, int y, int w, Component text, boolean selected, Runnable action) {
        var link = new Link(x, top + y, w, 16, text, null, selected ? GREEN : RED, selected, action);
        if (font.width(text) > w) link.setTooltip(Tooltip.create(text));
        addRenderableWidget(link);
    }

    Button eventLink(int y, Component label, Component status, int color, boolean shade, Boolean paid, Runnable select) {
        return addRenderableWidget(new Link(right, top+y, span, 14, label, status, color, shade, select, 0, paid));
    }

    private final class Link extends Button {
        private final int icon;
        private final Component label, extra;
        private final int color;
        private final boolean shaded;
        private final Boolean paid;

        Link(int x, int y, int w, int h, Component label, Component extra, int color, boolean shaded, Runnable action) {
            this(x, y, w, h, label, extra, color, shaded, action, 0);
        }

        Link(int x, int y, int w, int h, Component label, Component extra, int color, boolean shaded, Runnable action, int icon) {
            this(x, y, w, h, label, extra, color, shaded, action, icon,
                icon != 0 && earned(award(icon)) ? award(icon).getBoolean("paid") : null);
        }

        Link(int x, int y, int w, int h, Component label, Component extra, int color, boolean shaded,
             Runnable action, int icon, Boolean paid) {
            super(x, y, w, h, extra == null ? label : label.copy().append(" · ").append(extra), b -> action.run(), DEFAULT_NARRATION);
            this.paid = paid;
            this.icon = icon;
            this.label = label;
            this.extra = extra;
            this.color = color;
            this.shaded = shaded;
            if (extra != null && (paid != null || font.width(label) > labelSpace(w)))
                setTooltip(Tooltip.create(getMessage()));
        }

        private int labelInset() { return icon == 0 ? 5 : 19; }

        private int labelSpace(int width) {
            // The 12 px icon ends at x + 17. Keep two pixels clear on both sides of the title.
            return width - labelInset() - (paid != null ? 14 : font.width(extra) + 5);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hover = isHoveredOrFocused();
            if (hover || shaded) g.fill(x, y, x + w, y + h, hover ? 0xff77452d : 0x2062300c);
            if (extra == null) {
                if (shaded) g.fill(x, y + h - 2, x + w, y + h, GREEN);
                center(g, fit(label, w), x + w / 2, y + 4, hover ? 0xffffedc2 : color);
            } else {
                g.fill(x, y + 3, x + 2, y + h - 3, color);
                if (icon != 0) {
                    var entry = award(icon);
                    boolean visibleIcon = earned(entry) || !secret(icon) && !entry.contains("studyFirst");
                    g.pose().pushPose();
                    g.pose().translate(x + 5, y + 1, 0);
                    g.pose().scale(.75f, .75f, 1);
                    g.renderFakeItem(GoalIcons.at(visibleIcon ? icon : 0), 0, 0);
                    g.pose().popPose();
                }
                Component visible = fit(label, labelSpace(w));
                g.drawString(font, visible, x + labelInset(), y + 4, hover ? 0xffffedc2 : INK, false);
                if (paid != null) rewardBadge(g, x + w - 12, y + 3, paid, hover);
                else g.drawString(font, extra, x + w - 3 - font.width(extra), y + 4, hover ? 0xffffedc2 : color, false);
            }
        }
    }

    static void rewardBadge(GuiGraphics g, int x, int y, boolean paid, boolean hover) {
        if (paid) {
            int ink = hover ? 0xffc3ff91 : GREEN;
            for (int i = 0; i < 4; i++) g.fill(x+i, y+4+i, x+i+2, y+6+i, ink);
            for (int i = 0; i < 6; i++) g.fill(x+3+i, y+7-i, x+5+i, y+9-i, ink);
        } else {
            g.fill(x+1, y+2, x+8, y+9, 0xff692718);
            g.fill(x, y+2, x+9, y+5, 0xff692718);
            g.fill(x+2, y+4, x+7, y+8, 0xffb64228);
            g.fill(x+1, y+3, x+8, y+4, 0xffffc74c);
            g.fill(x+4, y+2, x+5, y+8, 0xffffed85);
            g.fill(x+2, y, x+4, y+2, 0xffd99019);
            g.fill(x+5, y, x+7, y+2, 0xffd99019);
        }
    }

    private static String number(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private int sheets() {
        return lines.size() <= (details ? LINES : SINGLE_SHEET) ? 1 : Math.ceilDiv(lines.size(), LINES);
    }

    private void blankLine() {
        lines.add((g, y) -> {});
    }

    private void paragraph(Component text) {
        for (var line : font.split(text, span))
            lines.add((g, y) -> g.drawString(font, line, right, y, INK, false));
    }

    private void heading(String key) {
        var title = tr(key).copy().withStyle(ChatFormatting.BOLD);
        int margin = (span - font.width(title)) / 2 - 5;
        lines.add((g, y) -> {
            if (margin > 0) {
                g.fill(right, y + 4, right + margin, y + 5, 0xffbc905e);
                g.fill(right + span - margin, y + 4, right + span, y + 5, 0xffbc905e);
            }
            center(g, title, right + span / 2, y, RED);
        });
    }

    private void field(String key, Object value) {
        field(tr(key), value instanceof Component c ? c : Component.literal(value.toString()), GREEN);
    }

    private void field(Component label, Component value, int color) {
        boolean stacked = font.width(label) + font.width(value) + 10 > span;
        if (stacked && lines.size() % LINES == LINES - 1) blankLine();
        boolean shade = lines.size() % 2 == 0;
        lines.add((g, y) -> {
            if (shade) g.fill(right, y - 2, right + span, y + 9, 0x2062300c);
            g.drawString(font, label, right + 2, y, INK, false);
            if (!stacked) g.drawString(font, value, right + span - 2 - font.width(value), y, color, false);
        });
        if (stacked) {
            for (var line : font.split(value, span - 6))
                lines.add((g, y) -> g.drawString(font, line, right + 5, y, color, false));
        }
    }

    private void contents(CompoundTag p, int stage) {
        switch (tab) {
            case 0 -> {
                field("health", number(p.getDouble("health")));
                field("groundSpeed", decimal(number(Math.round(Growth.blocksPerSecond(p.getDouble("speed")) * 10) / 10.0)));
                field("size", "×" + number(p.getDouble("size")));
                field("follow", number(p.getDouble("follow")));
                field("power", p.getInt("power"));
                field("damage", "×" + number(p.getDouble("damage")));
                field("fuse", number(p.getInt("fuse") / 20.0) + " s");
                field("cancel", yes(p.getBoolean("cancel")));
                field("penetration", number(p.getDouble("penetration") * 100) + "%");
            }
            case 1 -> {
                paragraph(tr(p.getBoolean("tactics") ? "skill." + id() : "classic"));
                if (p.getBoolean("tactics") && p.contains("search")) field("search", p.getInt("search") + " s");
                if (p.getBoolean("tactics") && p.contains("scentRange")) {
                    field("scentRange", tr("blocks", p.getInt("scentRange")));
                    field("scentChance", p.getInt("scentChance") + "%");
                }
                if (p.getBoolean("tactics") && p.contains("interval")) field("interval", p.getInt("interval") + " s");
                var effects = p.getCompound("effects");
                boolean hasEffects = effects.getAllKeys().stream().anyMatch(k -> effects.contains(k, Tag.TAG_BYTE) && effects.getBoolean(k));
                boolean flash = id().equals("flashbang") && effects.getInt("duration") > 0 && effects.getInt("range") > 0;
                if (effects.contains("trigger")) {
                    if (p.getBoolean("tactics")) {
                        field("trigger", effects.getInt("trigger"));
                        field("range", effects.getInt("range"));
                        field("slow", effects.getInt("slow"));
                        field("growth", decimal(number(p.getDouble("size")) + " → " + number(Math.max(p.getDouble("size"), effects.getDouble("finalScale")))));
                    }
                } else if (hasEffects || flash) {
                    field(p.contains("search") ? "effectRange" : "range", effects.getInt("range"));
                    if (effects.contains("duration")) field("duration", decimal(number(effects.getInt("duration") / 20.0)) + " s");
                    if (effects.contains("cooldown")) field("cooldown", decimal(number(effects.getInt("cooldown") / 20.0)) + " s");
                    if (flash) paragraph(Component.translatable("effect.hc5core.flashed"));
                } else if (effects.contains("range")) paragraph(tr("noEffects"));
                for (String key : effects.getAllKeys().stream().sorted().toList()) {
                    if (effects.contains(key, Tag.TAG_BYTE) && effects.getBoolean(key)) {
                        field(Component.translatable("effect.minecraft." + key).append(" " + (effects.getInt(key + "Amplifier") + 1)),
                            Component.literal(effects.getInt(key + "Seconds") + " s"), RED);
                    }
                }
                var tip = font.split(tr("tip." + id()), span - 8);
                // Move the entire tip to the next page if it would be split.
                if (lines.size() + 1 + tip.size() > SINGLE_SHEET && lines.size() % LINES + 1 + tip.size() > LINES) {
                    while (lines.size() % LINES != 0) blankLine();
                }
                heading("tip");
                tipStart = lines.size();
                for (var line : tip) {
                    lines.add((g, y) -> g.drawString(font, line, right + 6, y, GREEN, false));
                }
            }
            case 2 -> {
                field("firstDay", p.getInt("unlock"));
                if (p.getBoolean("debut")) heading("debut");
                double percent = p.getDouble("chance") * 100;
                field("local", decimal(percent > 0 && percent < .0001 ? "<0.0001%" : number(percent) + "%"));
                if (data.contains("biome")) field("biome", biome(data.getString("biome")));
                field("weather", tr("weather." + data.getString("weather")));
                field("preferred", tr("weather." + p.getString("preferredWeather")));
                var list = p.getList("biomes", Tag.TAG_STRING);
                if (lines.size() % LINES == LINES - 1 && lines.size() + 1 + list.size() > SINGLE_SHEET) blankLine();
                heading("biomes");
                if (list.isEmpty()) paragraph(tr("none"));
                for (var tag : list) {
                    paragraph(Component.literal("• ").withStyle(style -> style.withColor(GREEN & 0xffffff))
                        .append(biome(tag.getAsString()).copy().withStyle(style -> style.withColor(INK & 0xffffff))));
                }
            }
            case 3 -> {
                if (stage < 3) {
                    paragraph(tr("study", data.getInt("study")));
                } else {
                    var history = p.getCompound("history");
                    field("kills", history.getInt("kills"));
                    field(tr("deaths"), Component.literal(Integer.toString(history.getInt("deaths"))), RED);
                    field("encounters", history.getLong("encounters"));
                    heading("timeline");
                    for (String key : new String[]{"first", "last"})
                        field(key, history.contains(key) ? time(history.getLong(key)) : Component.literal("—"));
                }
            }
        }
    }

    private static Component biome(String id) {
        String key = ResourceLocation.parse(id).toLanguageKey("biome");
        return I18n.exists(key) ? Component.translatable(key) : Component.literal(id);
    }

    private static Component time(long ticks) {
        return tr("time", ticks / 24000, ticks / 1200 % 20, ticks / 20 % 60);
    }

    private static Component yes(boolean value) { return Component.translatable(value ? "gui.yes" : "gui.no"); }

    void center(GuiGraphics g, Component text, int x, int y, int color) {
        g.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    void row(GuiGraphics g, int y, String key, Object value) {
        var text = value instanceof Component c ? c : Component.literal(value.toString());
        row(g, left, y, tr(key), text, GREEN);
    }

    void row(GuiGraphics g, int x, int y, Component label, Component value, int color) {
        int end = x + span - font.width(value);
        g.drawString(font, fit(label, end - x - 3), x, top + y, INK, false);
        g.drawString(font, value, end, top + y, color, false);
    }

    void bar(GuiGraphics g, int y, int value, int cap, int color) {
        int filled = BestiaryStats.segments(value, cap);
        meter(g, left, top + y, span, value < cap ? Math.min(9, filled) : filled, color);
    }

    private void overview(GuiGraphics g) {
        center(g, title.copy().withStyle(ChatFormatting.BOLD), left + span / 2, top + 17, RED);
        center(g, tr("index").copy().withStyle(ChatFormatting.BOLD), right + span / 2, top + 17, RED);
        int day = data.getInt("day"), next = data.getInt("next");
        row(g, 34, "profile", Component.translatable("hc5core.profile." + data.getString("profile")));
        row(g, 46, data.getBoolean("manual") ? "manual" : data.getBoolean("paused") ? "paused"
            : day == data.getLong("worldDay") ? "day" : "calendar", day);
        row(g, 58, "difficulty", data.getInt("difficulty") + "/" + data.getInt("cap"));
        bar(g, 69, data.getInt("difficulty"), data.getInt("cap"), RED);
        row(g, 79, "unlocked", data.getInt("unlocked") + "/" + order.length);
        row(g, 91, "next", next < 0 ? tr("none") : tr("level", next));
        row(g, 103, "remaining", next < 0 ? "—" : tr(next - day == 1 ? "oneDay" : "days", next - day));
        row(g, 115, "improved", yes(data.getBoolean("improved")));
        g.fill(left, top + 128, left + span, top + 129, 0xffbc905e);
        row(g, 133, "seen", data.getInt("seen") + "/" + order.length);
        row(g, 145, "defeated", data.getInt("defeated") + "/" + order.length);
        row(g, 157, "studied", data.getInt("studied") + "/" + order.length);
        boolean complete = data.getInt("percent") == 100;
        row(g, 169, complete ? "master" : "progress", data.getInt("percent") + "%");
        bar(g, 179, data.getInt("percent"), 100, complete ? 0xffbc8017 : GREEN);
        if (data.getBoolean("debut")) center(g, tr("debut"), left + span / 2, top + 187, RED);
    }

    private void variant(GuiGraphics g) {
        int stage = entry().getInt("stage"), x = left + span / 2;
        center(g, name(id(), stage).copy().withStyle(ChatFormatting.BOLD), x, top + 17, RED);
        center(g, status(entry()), x, top + 35, STAGES[stage]);
        if (stage == 3) {
            for (int side : new int[]{-1, 1}) {
                int mark = x + side * (font.width(status(entry())) / 2 + 10);
                g.fill(mark - 1, top + 34, mark + 2, top + 43, 0xffa2660c);
                g.fill(mark - 4, top + 37, mark + 5, top + 40, 0xffa2660c);
                g.fill(mark - 1, top + 37, mark + 2, top + 40, 0xffffce48);
            }
        }
        if (stage < 2) center(g, tr("notes"), right + span / 2, top + 24, RED);
        if (model == null) {
            silhouette(g, x, top + 94, entry().getBoolean("open"));
        } else {
            portrait(g, x, top + 94);
        }
        int y = top + 146;
        for (var line : font.split(tr(stage == 0 ? entry().getBoolean("open") ? "unknown" : "lockedDesc" : "desc." + id()), span)) {
            g.drawString(font, line, left, y, INK, false);
            y += 10;
        }
        int limit = sheets() == 1 ? SINGLE_SHEET : LINES;
        int spacing = lines.size() >= 12 ? 11 : lines.size() <= 9 ? 13 : 12;
        int start = sheet * LINES, end = Math.min(start + limit, lines.size());
        int y0 = top + (stage >= 2 ? 44 : 56);
        if (tipStart >= 0 && tipStart < end) {
            g.fill(right, y0 + Math.max(0, tipStart - start) * spacing - 1,
                right + 2, y0 + (end - start - 1) * spacing + 9, GREEN);
        }
        for (int i = start; i < end; i++) {
            lines.get(i).draw(g, y0 + spacing * (i - start));
        }
        if (stage >= 2 && previewProfile != null && tab == 0) growthTable(g);
        if (stage >= 2 && showAttributes()) attributes(g);
        if (stage >= 2 && tab == 3) {
            int kills = entry().getInt("kills"), target = data.getInt("study");
            int filled = BestiaryStats.segments(kills, target);
            Component progress = Component.literal(kills + "/" + target);
            g.fill(right, top + 160, right + span, top + 161, 0xffbc905e);
            g.drawString(font, tr("studyProgress"), right, top + 166, INK, false);
            g.drawString(font, progress, right + span - font.width(progress), top + 166, GREEN, false);
            meter(g, right, top + 179, span, stage == 3 ? 10 : Math.min(9, filled), stage == 3 ? 0xffc78b1d : GREEN);
        }
        if (sheets() > 1 && !details) center(g, Component.literal((sheet + 1) + "/" + sheets()),
            right + span / 2, top + 184, FADED);
    }

    private static void meter(GuiGraphics g, int x, int y, int width, int filled, int color) {
        g.fill(x, y, x + width, y + 7, 0xff926542);
        for (int i = 0; i < 10; i++) {
            int start = x + i * (width - 1) / 10 + 1;
            int end = x + (i + 1) * (width - 1) / 10;
            g.fill(start, y + 1, end, y + 6, i < filled ? color : 0xffe8c897);
            g.fill(start, y + 1, end, y + 2, 0x55ffffff);
            g.fill(start, y + 5, end, y + 6, 0x3738190b);
        }
    }

    private String decimal(String value) {
        return minecraft.getLanguageManager().getSelected().startsWith("es_") ? value.replace('.', ',') : value;
    }

    private void attributes(GuiGraphics g) {
        var p = entry();
        int labelWidth = 0, valueWidth = 0;
        String[] values = {number(Math.round(p.getDouble("health") * 100) / 100.0),
            number(Math.round(Growth.blocksPerSecond(p.getDouble("speed")) * 10) / 10.0),
            Integer.toString(p.getInt("power")), number(p.getInt("fuse") / 20.0) + " s"};
        for (String key : BestiaryStats.METRICS) labelWidth = Math.max(labelWidth, font.width(tr(key)));
        for (String value : values) valueWidth = Math.max(valueWidth, font.width(value));
        int barWidth = span - labelWidth - valueWidth - 8;
        for (int i = 0; i < values.length; i++) {
            String key = BestiaryStats.METRICS.get(i);
            int y = top + 44 + 14 * i;
            String value = decimal(values[i]);
            g.drawString(font, tr(key), right, y, INK, false);
            g.drawString(font, value, right + span - font.width(value), y, INK, false);
            if (barWidth >= 21) meter(g, right + labelWidth + 4, y, barWidth, p.getInt(key + "Bar"), BAR_COLORS[i]);
        }
        g.fill(right, top + 101, right + span, top + 102, 0xffbc905e);
        center(g, tr("estimate").copy().withStyle(ChatFormatting.BOLD), right + span / 2, top + 106, RED);
        damageTable(g, p);
    }

    private String hearts(float points) {
        if (points > 0 && points < .2f) return decimal("<0.1");
        return decimal(number(Math.round(points * 5.0) / 10.0));
    }

    private void heartValue(GuiGraphics g, String text, ResourceLocation icon, int x, int y, int color) {
        int start = x - (font.width(text) + 11) / 2;
        g.drawString(font, text, start, y, color, false);
        heart(g, icon, start + font.width(text) + 2, y - 1);
    }

    private void heart(GuiGraphics g, ResourceLocation icon, int x, int y) {
        g.blitSprite(OUTLINE, x, y, 9, 9);
        g.blitSprite(icon, x, y, 9, 9);
    }

    private void damageTable(GuiGraphics g, CompoundTag p) {
        float life = minecraft.player.getHealth(), extra = minecraft.player.getAbsorptionAmount();
        String mode = bare ? "bare" : "hit";
        int margin = Math.max(26, span / 6);
        int distanceX = right + margin, damageX = right + span / 2, leftX = right + span - margin;
        center(g, tr(span < 145 ? "blocksTitle" : "distance"), distanceX, top + 134, RED);
        center(g, tr("damage"), damageX, top + 134, RED);
        center(g, tr("surviving"), leftX, top + 134, RED);
        int y = top + 145;
        for (int distance : BestiaryStats.DISTANCES) {
            float hit = p.getFloat(mode + distance);
            float remaining = BestiaryStats.remaining(life, extra, hit);
            center(g, span < 145 ? Component.literal(Integer.toString(distance)) : tr("blocks", distance), distanceX, y, INK);
            heartValue(g, hearts(hit), hit > 0 && hit <= 1 ? HALF : HEART, damageX, y, INK);
            if (remaining <= 0) center(g, tr("lethal"), leftX, y, RED);
            else heartValue(g, hearts(remaining), remaining <= 1 ? HALF : HEART, leftX, y, INK);
            y += 12;
        }
        int room = span - 55;
        if (extra > 0) {
            heartValue(g, hearts(life), HEART, right + room / 4, top + 184, GREEN);
            heartValue(g, "+" + hearts(extra), GOLD, right + room * 3 / 4, top + 184, GREEN);
        } else {
            heartValue(g, tr("yourLife", hearts(life)).getString(), HEART, right + room / 2, top + 184, GREEN);
        }
    }

    private void silhouette(GuiGraphics g, int x, int y, boolean open) {
        long now = Util.getMillis();
        float angle = (now % 10000) * .036f;
        g.fill(x - 18, y + 34, x + 18, y + 37, 0x457e5431);
        if (open) {
            for (int i = 0; i < 9; i++) {
                double phase = (now + i * 637) % 3500 / 3500.0;
                int px = x + (int)((i % 2 == 0 ? 1 : -1) * (27 + 6 * Math.sin(i + phase * 5)));
                int py = y + 32 - (int)(64 * phase);
                if (i % 3 == 0) center(g, Component.literal("?"), px, py, FADED);
                else g.fill(px, py, px + 2, py + 2, FADED);
            }
        }
        g.flush();
        Lighting.setupForEntityInInventory();
        var pose = g.pose();
        // Render a slightly larger, recessed outline behind the same rotating model.
        for (int pass = 0; pass < 2; pass++) {
            pose.pushPose();
            pose.translate(x, y, pass == 0 ? 32 : 75);
            float scale = pass == 0 ? 46 : 44;
            pose.scale(scale, scale, scale);
            pose.mulPose(Axis.XP.rotationDegrees(-10));
            pose.mulPose(Axis.YP.rotationDegrees(angle));
            pose.translate(0, -.6875, 0);
            shadow.renderToBuffer(pose, g.bufferSource().getBuffer(RenderType.entityCutoutNoCull(WHITE)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                pass == 0 ? 0xffae8556 : open ? 0xff4c443f : 0xff322e33);
            g.flush();
            pose.popPose();
        }
        Lighting.setupFor3DItems();
        pose.pushPose();
        pose.translate(0, 0, 120);
        if (open) center(g, Component.literal("?").withStyle(ChatFormatting.BOLD), x, y - 5, 0xffffe8ad);
        else {
            g.fill(x - 4, y - 8, x + 4, y - 1, 0xffffdb77);
            g.fill(x - 2, y - 6, x + 2, y - 1, 0xff211b19);
            g.fill(x - 7, y - 3, x + 7, y + 8, 0xff291b11);
            g.fill(x - 6, y - 2, x + 6, y + 7, 0xffe3a437);
            g.fill(x - 6, y - 2, x + 6, y, 0xffffdf81);
            g.fill(x - 1, y + 1, x + 1, y + 5, INK);
        }
        pose.popPose();
    }

    private void portrait(GuiGraphics g, int x, int y) {
        long now = Util.getMillis();
        float angle = (now % 10000) * .036f;
        model.tickCount = (int)(now / 50 % 10000);
        model.yBodyRotO = model.yBodyRot = model.yHeadRotO = model.yHeadRot = 180 + angle;
        model.setYRot(180 + angle);
        float scale = (float)Math.clamp(40 * Math.sqrt(entry().getDouble("size")), 20, model.isPowered() ? 45 : 49);
        g.fill(x - 17, y + (int)(.81 * scale), x + 17, y + (int)(.81 * scale) + 3, 0x457e5431);
        if (order[page - 1] != Variant.NORMAL) {
            int color = switch (order[page - 1]) {
                case ACECHADOR -> 0xffdb961b;
                case EMBOSCADOR -> 0xff398148;
                case DEMOLEDOR -> 0xffb97239;
                case CAZADOR -> 0xffb6322e;
                case KAMIKAZE -> 0xffed5317;
                case FANTASMA -> 0xff199ba9;
                case CORRUPTOR -> 0xff8e41ab;
                case TEMPESTAD -> 0xff357ccb;
                case SINGULARIDAD -> 0xff5325b5;
                default -> 0xffffffff;
            };
            for (int i = 0; i < 13; i++) {
                double t = (now + i * 757) % 3000 / 3000.0;
                int px = x + (int)(Math.sin(i * 2.4 + t * 4) * (22 + i % 4 * 4));
                int py = y + 35 - (int)(70 * t);
                g.fill(px, py, px + 2, py + 2, color);
            }
        }
        var tilt = new Quaternionf().rotateX(-.12f);
        InventoryScreen.renderEntityInInventory(g, x, y, scale, new Vector3f(0, model.getBbHeight() / 2, 0),
            new Quaternionf().rotateZ((float)Math.PI).mul(tilt), tilt, model);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
        int x = left - 14, end = right + span + 14, mid = width / 2;
        g.fill(x + 2, top + 6, end + 2, top + 232, 0x70000000);
        g.fill(x, top + 2, end, top + 230, 0xff321d18);
        g.fill(x + 2, top + 4, end - 2, top + 228, 0xff733c28);
        g.fill(x + 4, top + 6, end - 4, top + 226, 0xffb6783a);
        g.fill(x + 6, top + 7, end - 6, top + 224, 0xffab8050);
        g.fill(x + 6, top + 7, end - 6, top + 221, 0xffe2bd83);
        g.fillGradient(x + 7, top + 7, end - 7, top + 219, 0xffffedbd, 0xffefd29c);
        for (int i = 1; i <= 9; i++) g.fill(mid - i, top + 7, mid + i, top + 219, 0x0e754123);
        g.fill(mid - 1, top + 7, mid + 1, top + 221, 0xffad7a4f);
        for (int side : new int[]{left, right}) {
            g.fill(side, top + 197, side + span, top + 198, 0xffbc905e);
            if (side == left || page == 0 || section != Section.GUIDE) g.fill(side, top + 29, side + span, top + 30, 0xffbc905e);
        }
        if (section == Section.EVENTS) {
            phenomena.render(g, mx, my);
            return;
        }
        if (section != Section.GUIDE) {
            center(g, section.title.copy().withStyle(ChatFormatting.BOLD), left + span / 2, top + 17, RED);
            if (section == Section.GOALS) goals(g);
            else record(g);
            return;
        }
        if (page == 0) overview(g);
        else variant(g);
        if (page > 0 && showAttributes() && entry().contains("preview")) return;
        if (!sandLink()) center(g, tr("page", page + 1, order.length + 1), right + (span - 25) / 2, top + 205, FADED);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        if (section == Section.EVENTS) phenomena.tooltip(g, mx, my);
        if (section == Section.RECORD && mx >= left && mx < left + span && my >= top + 86 && my < top + 100)
            g.renderTooltip(font, font.split(tr("encounterHint"), Math.min(185, width / 2 - 18)), mx, my);
        if (section != Section.GUIDE) return;
        if (page > 0 && tab == 3 && entry().getInt("stage") == 3 && mx >= right && mx < right + span
            && my >= top + 68 && my < top + 160)
            g.renderTooltip(font, font.split(tr(my < top + 81 ? "encounterHint" : "clock"), Math.min(185, width / 2 - 18)), mx, my);
        if (page > 0 && previewProfile != null && mx >= right && mx < right + span && my >= top + 54 && my < top + 70)
            g.renderTooltip(font, font.split(tr("growthHint"), Math.min(185, width / 2 - 18)), mx, my);
        if (page > 0 && showAttributes()
            && mx >= right && mx < right + span && my >= top + 44 && my < top + 116) {
            var hint = tr(my < top + 102 ? "barsHint" : "estimateHint");
            g.renderTooltip(font, font.split(hint, Math.min(185, width / 2 - 18)), mx, my);
        }
        if (page != 0 || mx < left || mx >= left + span) return;
        int y = my - top;
        Component hint = null;
        if (y >= 45 && y < 77) hint = tr("levels", data.getLong("worldDay"));
        else if (y >= 77 && y < 114) {
            boolean next = y >= 90;
            int target = data.getInt("next");
            var list = Component.empty();
            int count = 0;
            for (var variant : order) {
                String id = variant.getSerializedName();
                var p = data.getCompound(id);
                if (!p.getBoolean("enabled") || (next ? p.getInt("unlock") != target : !p.getBoolean("open"))) continue;
                if (count++ > 0) list.append(", ");
                list.append(name(id, p.getInt("stage")));
                if (p.getBoolean("debut")) list.append(" ★");
            }
            hint = tr(next ? "future" : "here", count == 0 ? tr("none") : list);
        } else if (y >= 130 && y < 194) hint = tr("completion", data.getInt("study"));
        if (hint != null) g.renderTooltip(font, font.split(hint, Math.min(185, width / 2 - 18)), mx, my);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (section == Section.EVENTS && phenomena.key(key)) return true;
        if (section != Section.GUIDE) {
            if (key == GLFW.GLFW_KEY_HOME) {
                turn(0, 0, 0);
                return true;
            }
            if (section == Section.GOALS && (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT)) {
                int step = key == GLFW.GLFW_KEY_LEFT ? -1 : 1;
                if (goal == 0) selectCategory(Math.floorMod(category + step, categories.length));
                else adjacent(step);
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_HOME) {
            turn(key == GLFW.GLFW_KEY_HOME ? 0 : page + (key == GLFW.GLFW_KEY_RIGHT ? 1 : -1), 0, 0);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
