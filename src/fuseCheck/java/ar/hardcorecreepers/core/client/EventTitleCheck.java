package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Wind;
import ar.hardcorecreepers.core.WorldEvent;
import net.minecraft.network.chat.contents.TranslatableContents;

/** GUI coordinates are in scaled pixels. The default 820 x 480 test client can run at scale 2. */
public final class EventTitleCheck {
    public static void run() {
        checkClock(Wind.WEATHER, WorldEvent.SAND);
        checkClock(Wind.FOREST, WorldEvent.FOREST);
        checkClock(Wind.MIST, WorldEvent.MIST);
        checkClock(Wind.DEPTHS, WorldEvent.DEPTHS);
        checkClock(Wind.VISITORS, WorldEvent.VISITORS);
        for (int kind : new int[]{Wind.BLACKOUT, Wind.REGIONAL_SCORE, Wind.SUPERCELL, Wind.VEIL})
            if (WindVisuals.regionalEvent(kind) != null)
                throw new AssertionError("Unexpected regional clock for signal " + kind);
        for (int width : new int[]{320, 410, 427, 640, 820, 1280}) {
            for (int pixels : new int[]{58, 106, 152, 222, 360}) {
                for (int limit : new int[]{2, 4}) {
                    float scale = EventTitle.scale(width, pixels, limit);
                    if (scale <= 0 || scale > limit || scale * pixels > width - 19)
                        throw new AssertionError("Event title exceeds GUI width " + width);
                }
            }
        }
        for (int height = 240; height <= 720; height++) {
            for (int chat = 20; chat <= 180; chat++) {
                int y = EventTitle.regionalTimerY(height, 100, 320, chat);
                if (y < 4 || y + 11 >= height - 40 - chat)
                    throw new AssertionError("Regional clock intersects chat " + chat + " at " + height);
            }
            var layout = EventTitle.layout(height);
            int clock = EventTitle.clockY(height, 284, 320);
            if (layout.center() - 10 * layout.titleScale() < 32
                    || layout.center() + 13 * layout.subtitleScale() >= clock - 4 || clock + 23 >= height - 130)
                throw new AssertionError("Event notice overlaps toast, clock or chat at height " + height);
        }
        if (EventTitle.clockY(480, 400, 320) != 368)
            throw new AssertionError("Clock should stay in place when chat fits beside it");
        if (EventTitle.scale(820, 106, 4) != 4 || EventTitle.scale(820, 222, 2) != 2)
            throw new AssertionError("Wide screens should keep full-size text");
        System.out.println("Event titles: narrow, scaled and wide GUI layouts, five regional clocks OK");
    }

    private static void checkClock(int kind, WorldEvent expected) {
        var event = WindVisuals.regionalEvent(kind);
        if (event != expected) throw new AssertionError("Wrong clock for " + expected);
        var line = PhaseClock.regionalTime(event, 65);
        if (!(line.getContents() instanceof TranslatableContents text)
                || !text.getKey().equals("hc5core.events." + expected.id() + "Clock")
                || !java.util.Arrays.equals(text.getArgs(), new Object[]{1, "05"}))
            throw new AssertionError("Expected a localized 1:05 timer for " + expected);
    }
}
