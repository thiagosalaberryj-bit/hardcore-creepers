"""Make the 5.2 review from the actual server ticks, in-game captures and the mod's mono sound."""
import base64
import csv
import json
import math
from pathlib import Path
import re
import subprocess
import sys

from PIL import Image

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
LAB = ROOT / "build/collapse-islands"
OUT = ROOT / "build/muestras/colapso-5.2"
SOUND = ROOT / "src/main/resources/assets/hc5core/sounds/impact_island.ogg"
FF = sys.argv[1] if len(sys.argv) > 1 else "ffmpeg"


def run(*args):
    subprocess.run([FF, "-hide_banner", "-loglevel", "error", "-nostdin", "-y", *args], check=True)


def videos():
    with (LAB / "impacts.csv").open() as f:
        events = [tuple(map(float, row)) for row in csv.reader(f)]
    if len(events) != 6 or len(set(e[0] for e in events)) != 6:
        raise ValueError("Incomplete pulse")
    mix = []
    cues = [(240, 8.5, 12.5, .55, .37)]
    for tick, x, z, pitch, hold, blocks in events:
        if tick != 240 + 42 + hold + 19 or not 360 <= hold <= 440:
            raise ValueError("Bad touchdown")
        cues.append((tick, x, z, pitch, .91))
        print(f"{tick/20:.2f}s   {int(blocks)} blocks   {hold/20:.2f}s in the air")
    # The raw frame grab cannot record game audio. Reuse the actual asset, pitches
    # and landing ticks with stereo placement relative to the camera facing south.
    for i, (tick, x, z, pitch, volume) in enumerate(cues):
        distance = math.hypot(x-.5, z-.5)
        pan = .5 - .37 * (x-.5) / distance
        gain = volume * (1-distance/78)
        a, b = gain*math.sqrt(1-pan), gain*math.sqrt(pan)
        mix.append(f"[1:a]aresample=48000,asetrate={round(48000*pitch)},aresample=48000,"
                   f"pan=stereo|c0={a:.5f}*c0|c1={b:.5f}*c0,adelay={round(tick*50)}:all=1[c{i}]")
    inputs = "".join(f"[c{i}]" for i in range(len(cues)))
    mix.append(f"{inputs}amix=inputs={len(cues)}:normalize=0,alimiter=limit=0.93:level=false,"
               "apad=whole_dur=48,atrim=end=48[a]")
    film = OUT / "Islas.mp4"
    run("-i", LAB/"estudio.mp4", "-i", SOUND, "-filter_complex", ";".join(mix),
        "-map", "0:v", "-map", "[a]", "-c:v", "copy", "-c:a", "aac", "-b:a", "224k",
        "-movflags", "+faststart", film)
    run("-ss", "30.5", "-i", film, "-t", "11", "-c:v", "libx264", "-crf", "16",
        "-threads", "4", "-preset", "veryfast", "-c:a", "aac", "-b:a", "224k",
        "-movflags", "+faststart", OUT / "Caidas.mp4")


def gallery(lab, out, study, phase, title_text, titles):
    src = (HERE/f"java/ar/hardcorecreepers/core/{study}.java").read_text()
    times = [int(n) for n in re.search(r"FRAMES=\{([^}]+)", src)[1].split(",")]
    names = re.findall(r'"([\w-]+)"', re.search(r"SHOTS=\{([^}]+)", src)[1])
    shots = []
    for tick, name, title in zip(times, names, titles, strict=True):
        file = lab / "screenshots" / (name+".png")
        with Image.open(file) as image:
            if image.size != (1920,1080):
                raise ValueError(name)
            image.verify()
        shots.append(dict(title=title, stamp=f"{tick/30:05.2f} s",
                          src="data:image/png;base64,"+base64.b64encode(file.read_bytes()).decode()))
    html = (HERE/"galeria.html").read_text(encoding="utf-8").replace("5.1", phase)
    html = html.replace("Cielo y tormenta", title_text).replace("Estudio de cielo", title_text)
    (out/"Galeria.html").write_text(html.replace("__FRAMES__",json.dumps(shots)),encoding="utf-8")



if __name__ == "__main__":
    report = (LAB/"study.result").read_text()
    if not report.startswith("ok shots=18 ") or "film=true" not in report:
        raise ValueError(report)
    OUT.mkdir(parents=True, exist_ok=True)
    videos()
    gallery(LAB, OUT, "IslandLab", "5.2", "Islas y pulsos", ["Antes del pulso", "Pulso", "Despegue", "Ascenso", "En el aire", "Seis islas",
              "El núcleo", "Vista lateral", "Suspensión", *[f"Caída {i}" for i in range(1,7)],
              "Polvo", "Suelo recuperado", "Amanecer"])
    (OUT/"Islas.png").write_bytes((LAB/"screenshots/conjunto.png").read_bytes())
