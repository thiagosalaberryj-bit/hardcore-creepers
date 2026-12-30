package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Bestiary;
import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.EventGoal;
import net.minecraft.Util;
import ar.hardcorecreepers.core.SpectralVeil;
import ar.hardcorecreepers.core.Stride;
import ar.hardcorecreepers.core.WorldEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import static ar.hardcorecreepers.core.client.BestiaryScreen.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** A fourth ribbon in the existing binding. Only the facing page changes when selecting gear. */
final class EventPages {
    private static final int VIOLET = 0xff593779, GOLD = 0xffbc905e;
    private final BestiaryScreen screen;
    private final EnumMap<WorldEvent, Button> links = new EnumMap<>(WorldEvent.class);
    private final LinkedHashMap<String, Integer> headings = new LinkedHashMap<>();
    private WorldEvent preview;
    private Component castTooltip;

    EventPages(BestiaryScreen screen) { this.screen = screen; }

    private final Minecraft mc = Minecraft.getInstance();
    private final Font font = mc.font;
    private int left, right, top, span;
    private Runnable refresh, guide;
    private CompoundTag book, events, page;
    private List<WorldEvent> order;
    private WorldEvent current;
    private boolean fromGuide, gear, confirm, replaceCore;
    private final List<Integer> slots = new ArrayList<>();
    private int slot = -1, revision;
    private long sealStart;
    private boolean sealSeen;

    void updateBook(CompoundTag data) { book = data; }

    private static Component t(String key, Object... args) {
        return Component.translatable("hc5core.book.event." + key, args);
    }

    private static Component title(WorldEvent e) { return Component.translatable("hc5core.events." + e.id()); }
    private Component power() { return Component.translatable("enchantment.hc5core." + current.power()); }
    private static Component numeral(int n) { return Component.translatable("enchantment.level." + n); }
    private static Component str(Object value) { return Component.literal(value.toString()); }
    private static boolean seen(CompoundTag p) { return p.getInt("encounters") > 0 || p.getInt("wins") > 0; }
    private static boolean pending(CompoundTag p) { return p.contains("claimed") && !p.getBoolean("claimed"); }

    void open(WorldEvent target) {
        fromGuide = target != null;
        if (target != null) preview = target;
        current = target;
        gear = confirm = replaceCore = false;
        slot = -1;
    }

    private void select(WorldEvent event) {
        open(event);
        fromGuide = false;
        refresh.run();
    }

    void init(CompoundTag book, int left, int right, int top, int span, Runnable refresh, Runnable guide) {
        this.book = book;
        this.left = left;
        this.right = right;
        this.top = top;
        this.span = span;
        this.refresh = refresh;
        this.guide = guide;
        events = book.getCompound("events");
        order = Arrays.stream(WorldEvent.values()).filter(e -> events.contains(e.id())).toList();
        if (current != null && !order.contains(current)) open(null);
        if (current == null) {
            indexLinks();
            return;
        }
        page = events.getCompound(current.id());
        if (revision != events.getInt("revision")) confirm = false;
        revision = events.getInt("revision");
        if (!page.getBoolean("learned")) gear = false;
        if (gear) {
            equipment();
            if (current == WorldEvent.HORIZON) {
                boolean off = page.getBoolean("magnetOff");
                screen.link(left, 176, span, t(off ? "magnetOn" : "magnetOff"), false,
                    () -> Bestiary.eventAction(current, -4, revision, off ? 1 : 0));
            }
            screen.link(right, 201, span, t("back"), false, this::back);
        } else {
            if (page.getInt("pictures") > 0 && page.getBoolean("room"))
                screen.link(left, 176, span, t("painting", page.getInt("pictures")), false,
                    () -> Bestiary.eventAction(current, -2, revision, 0));
            if (page.contains("pictureDays") && page.getInt("pictureDays") == 0
                && !page.getBoolean("carryingPicture") && page.getBoolean("room"))
                screen.link(left, 176, span, t("replacePainting"), false,
                    () -> Bestiary.eventAction(current, -5, revision, 0));
            boolean claim = pending(page) && page.getBoolean("claimAllowed") && page.getBoolean("space");
            int width = Math.min(span / 2, font.width(tr("claim")) + 36);
            if (claim) screen.claimButton(right, width, tr("claim"),
                () -> Bestiary.eventAction(current, -1, revision, 0));
            if (page.getBoolean("learned")) {
                if (current == WorldEvent.DEPTHS)
                    screen.link(right, 137, span, t("route"), false, () -> ThreadGuide.menu(screen));
                if (current.global() && page.getString("coreSite").isEmpty() && page.getBoolean("coreRoom")) {
                    int edition=page.getInt("edition");
                    screen.link(right,137,span,t(edition==0 ? current==WorldEvent.STORM ? "core" : "relic."+current.id() : replaceCore?"invalidate":"replaceCore"),false,()->{
                        if(edition>0 && !replaceCore) { replaceCore=true; refresh.run(); return; }
                        replaceCore=false;
                        Bestiary.eventAction(current,-3,edition,0);
                    });
                }
                int start = claim ? width+4 : 0;
                screen.link(right + start, 176, span-start, t("gear"), false, () -> { gear = true; refresh.run(); });
            }
            int i = order.indexOf(current);
            if (i > 0) screen.link(left, 201, 22, str("<"), false, () -> select(order.get(i-1)));
            if (i + 1 < order.size()) screen.link(right + span - 22, 201, 22, str(">"), false, () -> select(order.get(i+1)));
        }
        screen.link(left + 24, 201, span - 48, fromGuide ? t("backEntry", Component.translatable("hc5core.variant.kamikaze"))
            : t("index"), false, fromGuide ? guide : () -> select(null));
    }

    private Component status(CompoundTag p) {
        if (p.getInt("horizonPhase") > 0) return Component.translatable("hc5core.events.horizonPhase"+p.getInt("horizonPhase"));
        return t(p.getBoolean("active") ? "active" : p.getInt("wins") > 0 ? "won" : seen(p) ? "seen" :
            p.getBoolean("ready") ? "ready" : "unknown");
    }

    private void back() {
        if (confirm) confirm = false;
        else if (gear) gear = false;
        else if (fromGuide || current == null) { guide.run(); return; }
        else open(null);
        refresh.run();
    }

    boolean key(int key) {
        if (key == GLFW.GLFW_KEY_ESCAPE && current != null) { back(); return true; }
        if (key == GLFW.GLFW_KEY_HOME && current != null) { select(null); return true; }
        if ((key != GLFW.GLFW_KEY_LEFT && key != GLFW.GLFW_KEY_RIGHT) || order.isEmpty()) return false;
        int step = key == GLFW.GLFW_KEY_LEFT ? -1 : 1;
        if (gear) cycle(step);
        else {
            int index = current == null && step < 0 ? order.size()-1 : order.indexOf(current) + step;
            if (index < order.size()) select(index < 0 ? null : order.get(index));
        }
        return true;
    }

    private static String category(WorldEvent e) {
        return e.legendary() ? "legend" : e.global() ? "rare" : "normal";
    }

    private void indexLinks() {
        links.clear();
        headings.clear();
        int y = 31;
        String group = "";
        for (var e : order) {
            if (!category(e).equals(group)) {
                group = category(e);
                headings.put(group, y+2);
                y += 12;
            }
            var p = events.getCompound(e.id());
            var name = seen(p) ? title(e) : str("?????");
            boolean learned = p.getBoolean("learned");
            var extra = p.contains("claimed") ? tr(pending(p) ? "claim" : "paid") : seen(p) ? t("visited") : status(p);
            int color = p.getBoolean("active") || pending(p) ? RED : learned ? GREEN : seen(p) ? VIOLET : FADED;
            links.put(e, screen.eventLink(y, name, extra, color, links.size()%2 == 0,
                p.contains("claimed") ? p.getBoolean("claimed") : null, () -> select(e)));
            y += 14;
        }
        screen.link(left, 201, span, tr("guide"), false, guide);
        screen.eventGoalsLink();
    }

    private void index(GuiGraphics g, int mx, int my) {
        heading(g, BookRibbon.Section.EVENTS.title, left);
        heading(g, t("index"), right);
        var chronicle = book.getCompound("goals").getCompound("57");
        if (order.isEmpty()) {
            center(g, t("empty"), left, 90, FADED);
            if (chronicle.contains("day")) collection(g, chronicle);
            return;
        }
        headings.forEach((key, y) -> screen.center(g, t(key), right + span/2, top+y, RED));
        if (preview == null || !order.contains(preview))
            preview = order.stream().filter(e -> seen(events.getCompound(e.id()))).findFirst().orElse(order.getFirst());
        int found = 0, won = 0, rewards = 0;
        for (var e : order) {
            var p = events.getCompound(e.id());
            if (links.get(e).isMouseOver(mx, my) || links.get(e).isFocused()) preview = e;
            if (seen(p)) found++;
            if (p.getInt("wins") > 0) won++;
            if (pending(p)) rewards++;
        }
        var p = events.getCompound(preview.id());
        picture(g, preview, seen(p), left, 34, span, 83);
        center(g, seen(p) ? title(preview) : status(p), left, 121, FADED);
        g.fill(left, top+133, left+span, top+134, GOLD);
        screen.row(g, 138, "seen", found + "/" + order.size());
        screen.row(g, 150, "pending", rewards);
        if (chronicle.contains("day")) collection(g, chronicle);
        else {
            screen.row(g, 165, "event.chronicler", won + "/" + order.size());
            screen.bar(g, 179, won, order.size(), GREEN);
        }
    }

    private void collection(GuiGraphics g, CompoundTag chronicle) {
        int total = chronicle.getInt("target");
        screen.row(g, 165, "event.chronicler", chronicle.getInt("progress") + "/" + total);
        screen.bar(g, 179, total, total, 0xffbc8017);
        if (!sealSeen) {
            sealSeen = true;
            if (!chronicle.getBoolean("viewed")) {
                Bestiary.sealViewed();
                if (!BlastPreferences.EVENTS.stillSky.get() && !BlastPreferences.EVENTS.softerFlashes.get())
                    sealStart = Util.getMillis();
            }
        }
        int x = left + span - 13, y = top + 44;
        long elapsed = Util.getMillis() - sealStart;
        if (sealStart != 0 && elapsed < 1800) {
            double t = Math.clamp((elapsed - 800) / 1000., 0., 1.);
            double radius = 1. - t * t * (3. - 2. * t);
            x -= (int)((span / 2 - 13) * radius);
            y += (int)(30 * radius);
            var emblems = chronicle.getList("order", net.minecraft.nbt.Tag.TAG_STRING);
            for (int i = 0; i < emblems.size(); i++) {
                double angle = Math.PI * (2. * i / emblems.size() - .5);
                var event = WorldEvent.valueOf(emblems.getString(i).toUpperCase(java.util.Locale.ROOT));
                g.renderFakeItem(GoalIcons.at(EventGoal.emblem(event)), x - 8 + (int)(44 * radius * Math.cos(angle)),
                    y - 8 + (int)(27 * radius * Math.sin(angle)));
            }
        }
        g.renderFakeItem(GoalIcons.at(57), x - 8, y - 8);
    }

    private void line(GuiGraphics g, Component text, int x, int y, int w, int ink, boolean center) {
        int length = font.width(text);
        float scale = Math.min(1f, w / (float)Math.max(1, length));
        g.pose().pushPose();
        g.pose().translate(x + (center ? Math.round((w - length * scale)/2) : 0), top+y + (int)(4*(1-scale)), 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, text, 0, 0, ink, false);
        g.pose().popPose();
    }

    private void center(GuiGraphics g, Component text, int x, int y, int ink) {
        if (font.width(text) <= span) screen.center(g, text, x + span/2, top+y, ink);
        else line(g, text, x, y, span, ink, true);
    }

    private void heading(GuiGraphics g, Component text, int x) {
        center(g, text.copy().withStyle(ChatFormatting.BOLD), x, 17, RED);
    }

    private void paragraph(GuiGraphics g, Component text, int x, int y, int height, int color) {
        if (font.split(text, span).size() * 10 <= height) {
            screen.wrapped(g, text, x, y, color);
            return;
        }
        float scale = 1;
        var lines = font.split(text, span - 4);
        while (lines.size() * 10 * scale > height && scale > .6f) {
            scale -= .05f;
            lines = font.split(text, (int)((span - 4)/scale));
        }
        g.pose().pushPose();
        g.pose().translate(x+2, top+y, 0);
        g.pose().scale(scale, scale, 1);
        for (int i=0; i<lines.size(); i++) g.drawString(font, lines.get(i), 0, i*10, color, false);
        g.pose().popPose();
    }

    private void picture(GuiGraphics g, WorldEvent e, boolean seen, int x, int y, int w, int h) {
        y += top;
        g.fill(x, y, x+w, y+h, 0xff64351e);
        g.fill(x+1, y+1, x+w-1, y+h-1, 0xffe2b264);
        if (seen) {
            var texture = ResourceLocation.parse("hc5core:textures/gui/events/" + e.id() + ".png");
            g.blit(texture, x+2, y+2, 0, 0, w-4, h-4, w-4, h-4);
        } else {
            g.fillGradient(x+2, y+2, x+w-2, y+h-2, 0xff41324b, 0xff946477);
            for (int i=0; i<w/3; i++) {
                int u=x+3+(i*19+i*i*5)%(w-7), v=y+3+(i*7+i*i)%(h-7);
                g.fill(u,v,u+1,v+1,0xffe2b264);
            }
            int size = h>30 ? 4 : 1;
            var moon = BookRibbon.Section.EVENTS.icon;
            for (int j=0; j<8; j++) for (int i=0; i<8; i++) if ((moon[j] & (128>>i)) != 0) {
                int u=x+w/2+(i-4)*size, v=y+h/2+(j-4)*size;
                g.fill(u,v,u+size,v+size,0xffffdf99);
            }
        }
    }

    void render(GuiGraphics g, int mx, int my) {
        castTooltip = null;
        if (current == null) {
            index(g, mx, my);
            return;
        }
        boolean found = seen(page);
        heading(g, found ? title(current) : str("?????"), left);
        center(g, t(current.legendary() ? "legendary" : current.global() ? "exceptional" : "regional")
            .copy().append(" · ").append(status(page)), left, 34, page.getBoolean("active") ? RED : FADED);
        picture(g, current, found, left, 46, span, 83);
        if (!found) {
            center(g, t("clue"), left, 137, RED);
            paragraph(g, t("hint." + current.id()), left, 151, 44, INK);
        } else {
            paragraph(g, t("desc." + current.id()), left, 134, 39, INK);
            g.fill(left, top+171, left+span, top+172, GOLD);
            int days = page.getInt("pictureDays");
            if (gear) {
                if (current != WorldEvent.HORIZON) paragraph(g, t("tip." + current.id()), left, 175, 20, GREEN);
            } else if (days > 0) {
                center(g, tr("replaceIn", tr(days == 1 ? "oneDay" : "days", days)), left, 181, FADED);
            } else if (page.getBoolean("carryingPicture")) center(g, t("carryingPainting"), left, 181, FADED);
            else if (!page.getBoolean("room")) center(g, t("full"), left, 181, RED);
        }
        if (gear) {
            drawEquipment(g);
            return;
        }
        line(g, tr("page", order.indexOf(current)+1, order.size()), right, 205, span - 22, FADED, true);
        heading(g, t("history"), right);
        int y = 35;
        for (var key : List.of("firstSeen", "encounters", "wins", "deaths", "lastWin")) {
            int n = page.getInt(key);
            var count = key.equals("firstSeen") || key.equals("lastWin") ? n == 0 ? str("—") : t("date", n) : str(n);
            screen.row(g, right, y, t(key), count, key.equals("deaths") && n > 0 ? RED : GREEN);
            y += 10;
        }
        g.fill(right, top+86, right+span, top+87, GOLD);
        if (!found) {
            paragraph(g, t("blank"), right, 106, 70, FADED);
            return;
        }
        var cast = Component.empty();
        int discovered = 0;
        for (String id : current.variants()) {
            if (!cast.getString().isEmpty()) cast.append(" · ");
            boolean known = book.getCompound(id).getInt("stage") > 0;
            if (known) discovered++;
            cast.append(known ? Component.translatable("hc5core.variant."+id) : str("?"));
        }
        if (font.width(cast) > span) {
            castTooltip = cast;
            screen.row(g, right, 90, t("cast"), str(discovered + "/" + current.variants().size()), GREEN);
        } else center(g, cast, right, 90, FADED);
        g.fill(right, top+101, right+span, top+102, GOLD);
        if (!page.getBoolean("learned")) {
            center(g, t(page.getInt("wins") > 0 ? "trial" : "survive"), right, 134, VIOLET);
            if (page.contains("claimed")) drawBonus(g);
            return;
        }
        g.renderFakeItem(new ItemStack(Items.ENCHANTED_BOOK), right, top+103);
        line(g, power().copy().append("  I–").append(numeral(current.global() && !current.legendary() ? 2 : 3)),
            right+18, 107, span-18, RED, false);
        paragraph(g, t("skill." + current.id()), right, 120, 20, INK);
        if (current.global()) {
            var site=page.getString("coreSite");
            if(!site.isEmpty()) line(g,str(site),right,143,span,FADED,false);
            else if(!page.getBoolean("coreRoom")) center(g,t("full"),right,143,RED);
        }
        drawBonus(g);
    }

    private void drawBonus(GuiGraphics g) {
        g.fill(right, top+155, right+span, top+156, GOLD);
        if (page.getInt("wins") == 0) {
            center(g, t("needWin"), right, 161, FADED);
        } else if (!page.contains("claimed")) {
            center(g, t("trial"), right, 161, VIOLET);
        } else if (!pending(page)) {
            var paid = tr("paid");
            rewardBadge(g, right+(span-font.width(paid))/2-8, top+160, true, false);
            screen.center(g, paid, right+span/2+7, top+161, GREEN);
        } else if (!page.getBoolean("claimAllowed")) center(g, tr("pausedGoals"), right, 161, RED);
        else if (!page.getBoolean("space")) center(g, t("full"), right, 161, RED);
        else center(g, t("bonus", page.getInt("bonusXp"), page.getInt("bonusLapis")), right, 161, GREEN);
    }

    private void cycle(int step) {
        if (slots.isEmpty()) return;
        slot = slots.get(Math.floorMod(slots.indexOf(slot) + step, slots.size()));
        confirm = false;
        refresh.run();
    }

    private CompoundTag piece() { return page.getCompound("slot"+slot); }
    private boolean enough() {
        return events.getInt("xp") >= piece().getInt("xp") && events.getInt("lapis") >= piece().getInt("lapis");
    }

    private void equipment() {
        slots.clear();
        for (int i = 36; i < 41; i++) if (page.contains("slot"+i)) slots.add(i);
        for (int i = 0; i < 36; i++) if (page.contains("slot"+i)) slots.add(i);
        if (slots.isEmpty()) { slot = -1; return; }
        if (!slots.contains(slot)) slot = slots.getFirst();
        if (slots.size() > 1) {
            screen.link(right, 45, 22, str("<"), false, () -> cycle(-1));
            screen.link(right+span-22, 45, 22, str(">"), false, () -> cycle(1));
        }
        if (!piece().contains("xp") || !enough()) return;
        int rank = piece().getInt("rank");
        var label = rank > 0 ? t("upgrade", numeral(rank+1)) : t(piece().getInt("xp") == 0 ? "gratis" : "apply");
        screen.actionButton(right, span, confirm ? t("confirm") : label, false, () -> {
            if (confirm) Bestiary.eventAction(current, slot, revision, rank);
            confirm = !confirm;
            refresh.run();
        });
    }

    private void drawEquipment(GuiGraphics g) {
        heading(g, power(), right);
        center(g, t("item."+current.id()), right, 34, FADED);
        if (slots.isEmpty()) {
            paragraph(g, t("need"), right, 90, 65, INK);
            return;
        }
        var item = mc.player.getInventory().getItem(slot);
        var location = slot == 40 ? t("offhand") : slot >= 36 ? t("armor") : slot < 9 ? t("hotbar", slot+1) : t("inventory", slot-8);
        line(g, location.copy().append("  " + (slots.indexOf(slot)+1) + "/" + slots.size()), right+23, 49, span-46, GREEN, true);
        g.fill(right, top+63, right+span, top+89, 0x2271441c);
        g.fill(right+2, top+65, right+22, top+86, 0xff91603c);
        g.fill(right+3, top+66, right+21, top+85, 0xffedcb90);
        g.renderItem(item, right+4, top+67);
        line(g, item.getHoverName(), right+26, 66, span-28, INK, false);
        line(g, t("durability", item.getMaxDamage()-item.getDamageValue(), item.getMaxDamage()), right+26, 77, span-28, FADED, false);
        int rank = piece().getInt("rank");
        int max = page.getInt("maxRank");
        for (int n=1; n<=max; n++) {
            int x = right + span*(n-1)/max, w = right + span*n/max - x - 2;
            boolean done = n <= rank, next = n == rank+1;
            int tint = done ? GREEN : next ? VIOLET : FADED;
            g.fill(x,top+94,x+w,top+110,done ? 0x3026533c : next ? 0x32593779 : 0x1462300c);
            g.fill(x,top+109,x+w,top+111,next || done ? tint : GOLD);
            screen.center(g, numeral(n), x+w/2, top+98, tint);
            if (done) BestiaryScreen.rewardBadge(g, x+3, top+97, true, false);
            if (!next && !done) {
                g.fill(x+5,top+100,x+11,top+105,FADED);
                g.fill(x+6,top+97,x+10,top+101,FADED);
                g.fill(x+7,top+98,x+9,top+100,0xffedcb90);
            }
        }
        if (!piece().contains("xp")) {
            center(g, t("cap"), right, 123, GREEN);
            paragraph(g, t("detail."+current.id()), right, 140, 50, INK);
            return;
        }
        center(g, confirm ? t("review", numeral(rank+1)) : effect(rank+1), right, 115, VIOLET);
        int y = 129;
        for (var key : List.of("xp", "lapis")) {
            int balance = events.getInt(key), price = piece().getInt(key);
            int color = balance >= price ? GREEN : RED;
            var value = balance >= price ? str(balance + " → " + (balance-price)) : t("missing", price-balance);
            screen.row(g, right, y, t(key).copy().append("  −" + price), value, color);
            y += 13;
        }
        center(g, book.getBoolean("eventFailed") ? t("fail") : t("remaining", page.getInt("free")), right, 159, FADED);
        if (!enough()) center(g, t("short"), right, 182, RED);
    }

    private Component effect(int n) {
        return switch (current) {
            case COLLAPSE -> t("seismic",n==1?8:12,n==1?4:6);
            case HORIZON -> t("gravity", n, 2+2*n);
            case SAND -> t("gale"+n);
            case FOREST -> t("stride", Stride.bonusPercent(n));
            case MIST -> t("trail", n+1);
            case VISITORS -> t("veil", SpectralVeil.hearts(n));
            case DEPTHS -> t("distance", ar.hardcorecreepers.core.SoulThread.limit(n));
            default -> t("step", numeral(n));
        };
    }

    void tooltip(GuiGraphics g, int mx, int my) {
        if (current == null || mx < right || mx >= right+span) return;
        int y = my-top;
        if (castTooltip != null && y >= 87 && y < 101)
            g.renderTooltip(font, font.split(castTooltip, span), mx, my);
        if (gear && slot >= 0 && y >= 63 && y < 89)
            g.renderTooltip(font, mc.player.getInventory().getItem(slot), mx, my);
        if (gear && slot >= 0 && y >= 94 && y < 111) {
            int n = 1 + (mx-right)*page.getInt("maxRank")/span;
            int rank = piece().getInt("rank");
            var tip = n <= rank ? t("obtained", numeral(n)) : n == rank+1 ? t("step", numeral(n)) : t("prior", numeral(n-1));
            if (!current.global() || current==WorldEvent.COLLAPSE)
                tip = tip.copy().append("\n").append(effect(n));
            g.renderTooltip(font, font.split(tip, span), mx, my);
        }
        if (!gear && page.getBoolean("learned") && y >= 103 && y < 140) {
            var text = t("item."+current.id()).copy().withStyle(ChatFormatting.GOLD)
                .append(Component.literal("\n").append(t("detail."+current.id())).withStyle(ChatFormatting.WHITE))
                .append(Component.literal("\n").append(t(switch(current) {
                    case SAND -> "galeControls";
                    case FOREST -> "strideControls";
                    case MIST -> "trailControls";
                    case VISITORS -> "veilControls";
                    case DEPTHS -> "threadControls";
                    case COLLAPSE -> "seismicControls";
                    case STORM -> "chainControls";
                    case HORIZON -> "gravityControls";
                }, ThreadGuide.key())).withStyle(ChatFormatting.GRAY));
            g.renderTooltip(font, font.split(text, Math.min(180, mc.getWindow().getGuiScaledWidth()/2)), mx, my);
        }
    }
}
