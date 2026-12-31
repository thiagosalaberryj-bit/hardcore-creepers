import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jdk.jfr.consumer.RecordingFile;
import jdk.jfr.consumer.RecordedEvent;

/** Count inclusive stack samples on the server thread. A sample can belong to several buckets. */
class FlightReport {
    record Sample(Instant time, Set<String> buckets) {}

    public static void main(String[] args) throws IOException {
        if (args.length != 1) throw new IllegalArgumentException("Expected a benchmark.jfr path");
        var windows = new ArrayList<RecordedEvent>();
        var samples = new ArrayList<Sample>();
        try (var recording = new RecordingFile(Path.of(args[0]))) {
            while (recording.hasMoreEvents()) {
                var event = recording.readEvent();
                switch (event.getEventType().getName()) {
                    case "hcbench.Window" -> windows.add(event);
                    case "jdk.ExecutionSample" -> {
                        var thread = event.getThread("sampledThread");
                        if (thread == null || !"Server thread".equals(thread.getJavaName())
                                || event.getStackTrace() == null) continue;
                        var buckets = new HashSet<String>();
                        for (var frame : event.getStackTrace().getFrames()) {
                            String type = frame.getMethod().getType().getName().replace('/', '.');
                            if (type.contains(".pathfinder.") || type.contains(".navigation.")) buckets.add("navigation");
                            if (type.equals("net.minecraft.world.level.Explosion")) buckets.add("explosion");
                            if (type.startsWith("ar.hardcorecreepers.core.CloudSpread")) buckets.add("spread");
                            if (type.startsWith("ar.hardcorecreepers.core.CorruptorGas")) buckets.add("gas");
                            if (type.startsWith("io.github.flemmli97.improvedmobs.")) buckets.add("improved");
                        }
                        samples.add(new Sample(event.getStartTime(), buckets));
                    }
                }
            }
        }
        if (windows.size() != 30 || samples.isEmpty()) throw new IOException("Incomplete benchmark or missing CPU samples");
        var keys = new HashSet<String>();
        System.out.println("scenario,count,samples,navigation,explosion,spread,gas,improved");
        for (var window : windows) {
            String key = window.getString("scenario") + "," + window.getInt("count");
            if (!keys.add(key)) throw new IOException("Repeated window " + key);
            var slice = samples.stream().filter(s -> !s.time.isBefore(window.getStartTime())
                && s.time.isBefore(window.getEndTime())).toList();
            var row = new StringBuilder(key).append(',').append(slice.size());
            for (String bucket : List.of("navigation", "explosion", "spread", "gas", "improved"))
                row.append(',').append(slice.stream().filter(s -> s.buckets.contains(bucket)).count());
            System.out.println(row);
        }
    }
}
