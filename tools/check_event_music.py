"""Compare event music with Collapse. Set FFMPEG to the local executable if needed."""
import os
from pathlib import Path
import re
import subprocess


MUSIC = Path(__file__).resolve().parents[1] / "src/main/resources/assets/hc5core/sounds/music"
DURATIONS = {
    "collapse": [600], "storm": [15] + [117] * 5, "horizon": [120, 180, 240, 60],
    **{name: [195] for name in ("sand", "forest", "mist", "visitors", "depths")},
}


def measure(path):
    # The last Vorbis granule is the decoded sample count, excluding codec padding.
    with path.open("rb") as track:
        header = track.read(128)
        packet = header.index(b"\x01vorbis")
        channels = header[packet + 11]
        rate = int.from_bytes(header[packet + 12:packet + 16], "little")
        track.seek(-65536, os.SEEK_END)
        tail = track.read()
    pos = tail.rindex(b"OggS\x00\x04") + 6
    frames = int.from_bytes(tail[pos:pos + 8], "little")
    result = subprocess.run(
        [os.environ.get("FFMPEG", "ffmpeg"), "-nostdin", "-hide_banner", "-nostats",
         "-i", str(path), "-af", "ebur128=peak=true:framelog=verbose", "-f", "null", "-"],
        check=True, capture_output=True,
    )
    loudness = float(re.search(rb"\bI:\s*([-\d.]+) LUFS", result.stderr)[1])
    peak = float(re.search(rb"Peak:\s*([-\d.]+) dBFS", result.stderr)[1])
    return channels, rate, frames, loudness, peak


def check_horizon_intro(path):
    # The fracture and first gravity pulse play on separate channels during the opening.
    audio = subprocess.run(
        [os.environ.get("FFMPEG", "ffmpeg"), "-nostdin", "-v", "error", "-i", str(path),
         "-t", "18", "-f", "s16le", "-"], check=True, capture_output=True,
    ).stdout
    opening = 16 * 48000 * 2 * 2
    return not any(audio[:opening]) and any(audio[opening:])


def main():
    failures = []
    for event, lengths in DURATIONS.items():
        for phase, seconds in enumerate(lengths, 1):
            name = event if phase == 1 else f"{event}{phase}"
            channels, rate, frames, loudness, peak = measure(MUSIC / f"{name}.ogg")
            print(f"{name:10} {frames / rate:7.3f} s  {loudness:5.1f} LUFS  {peak:5.1f} dBTP")
            if name == "horizon" and not check_horizon_intro(MUSIC / "horizon.ogg"):
                failures.append("horizon intro")
            if event == "collapse":
                reference = loudness
            if ((channels, rate, frames) != (2, 48000, seconds * 48000)
                    or abs(loudness - reference) > .5 or peak > -.8):
                failures.append(name)
    if failures:
        raise SystemExit("Check mix or phase length for " + ", ".join(failures))


if __name__ == "__main__":
    main()
