package ar.hardcorecreepers.core.client;

/** GUI coordinates are in scaled pixels. The default 820 x 480 test client can run at scale 2. */
public final class EventTitleCheck {
    public static void run() {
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
        System.out.println("Event titles: narrow, scaled and wide GUI layouts OK");
    }
}
