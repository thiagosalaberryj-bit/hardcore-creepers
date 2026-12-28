"""Decode the shipped Ogg and compare it with the study client's OpenAL capture."""
import csv
import subprocess
from statistics import median
import numpy as np
from islas import FF, ROOT

study = ROOT/"build/collapse-dusk"
score = ROOT/"src/main/resources/assets/hc5core/sounds/music/collapse.ogg"


def decode(path, start, duration, rate, channels):
    data = subprocess.check_output([FF, "-v", "error", "-xerror", "-ss", str(start), "-i", path,
                                    "-t", str(duration), "-ar", str(rate), "-ac", str(channels), "-f", "f32le", "-"])
    return np.frombuffer(data, dtype="<f4")


def check():
    x = decode(score, 0, 601, 44100, 2)
    assert len(x) == 600 * 44100 * 2, "Score length"
    assert np.isfinite(x).all() and np.abs(x).max() < 1, "Invalid samples or clipping"
    rms = np.sqrt(np.mean(x.reshape(-1, 44100 * 2)**2, axis=1))
    # The ending tapers down to silence.
    assert rms[4:-8].min() > .01, "Unexpected quiet second"
    print(f"600 s stereo, peak {np.abs(x).max():.3f}, lowest RMS before fade {20*np.log10(rms[4:-8].min()):.1f} dBFS")
    with (study/"sync.csv").open() as f:
        offset = median(int(size)/192000 - int(frame)/30 for frame, size in csv.reader(f))
    for t in (2,18,31,41):
        cue = decode(score,t,2,8000,1)
        captured = decode(study/"game.wav",offset+t-1,4,8000,1)
        correlation = np.correlate(captured,cue,"valid")
        i = int(correlation.argmax())
        match = captured[i:i+len(cue)]
        similarity = correlation[i]/np.sqrt((cue@cue)*(match@match))
        print(f"{t} s: similarity {similarity:.3f}, offset {i/8000-1:.3f} s")
        assert similarity > .35, "Wrong cue, muted channel or playback out of sync"


if __name__ == "__main__":
    check()
