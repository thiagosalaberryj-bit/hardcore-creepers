"""Check the Minecraft captures and assemble the standalone desktop review."""
from base64 import b64encode
from pathlib import Path
import hashlib
import json
import re
import shutil
import subprocess
import sys

import numpy as np
from PIL import Image

HERE = Path(__file__).resolve().parent
BUILD = HERE.parents[1] / "build"
OUT = BUILD / "muestras" / "colapso-5.1-aro"
TITLES = [
    "Ocaso", "Primer rayo", "Primera fisura", "Tormenta sobre la montaña",
    "Grieta", "Apertura del cielo", "Espacio entre las nubes", "Aparece el núcleo",
    "Encendido", "Disco de acreción", "Expansión", "Tamaño máximo",
    "Atracción eléctrica", "Giro hacia el bosque", "Vista lateral",
    "Regreso al sur", "Convergencia", "Descarga doble", "Últimos rayos",
    "Contracción", "Onda de luz", "Calma", "Amanecer",
]


def verify(folder, soft):
    report = (folder / "study.result").read_text()
    if not report.startswith(f"ok shots={len(TITLES)} ") or not report.endswith("film=true soft=" + str(soft).lower()):
        raise RuntimeError(report)
    source = (HERE / "java/ar/hardcorecreepers/core/CollapseStudy.java").read_text()
    names = re.findall(r'"([\w-]+)"', re.search(r"NAMES=\{([^}]+)", source)[1])
    times = [int(n) for n in re.search(r"STILLS=\{([^}]+)", source)[1].split(",")]
    frames = []
    distinct = set()
    dark = {}
    space = {}
    for title, name, frame in zip(TITLES, names, times, strict=True):
        path = folder / "screenshots" / (name + ".png")
        with Image.open(path) as img:
            if img.size != (1920, 1080):
                raise ValueError(f"{path} {img.size}")
            rgb = np.asarray(img.convert("RGB"))
        distinct.add(hashlib.sha256(rgb).digest())
        centre = rgb[165:560, 730:1190]
        # Count the shader's RGB shadow specifically. Spruce needles are also near black.
        dark[name] = int((centre == [0, 1, 3]).all(axis=2).sum())
        r, g, b = rgb[:550, 470:1450].astype(int).transpose(2, 0, 1)
        space[name] = int(((b < 55) & (r < 12)).sum())
        if name == "grieta" and (g > 210).sum() < 5000:
            raise ValueError("Missing luminous rift")
        if name == "escala":
            if (b - r > 100).sum() < 65000:
                raise ValueError("Missing blue disk")
        if not soft:
            frames.append(dict(title=title, stamp=f"{frame/30:05.2f} s",
                               src="data:image/png;base64," + b64encode(path.read_bytes()).decode()))
    if not (space["fisura"] < space["grieta"] < space["espacio"] and
            dark["espacio"] < 100 and dark["semilla"] > 1000):
        raise ValueError(f"Missing rift or premature disk {space}")
    if len(distinct) != len(names):
        raise ValueError("Duplicate screenshots")
    if not (dark["amanecer"] < 1000 and dark["tormenta"] < dark["ignicion"]
            < dark["contraccion"] < dark["escala"] and dark["escala"] > 95000
            and dark["paisaje"] < 1000 and dark["limite"] > 95000):
        raise ValueError(f"Unexpected position or evolution of shadow {dark}")
    print(folder.name, report, "shadow pixels", dark["escala"])
    return frames


def main(encoder):
    main_dir = BUILD / "collapse-ring"
    soft_dir = BUILD / "collapse-ring-soft"
    frames = verify(main_dir, False)
    verify(soft_dir, True)
    OUT.mkdir(parents=True, exist_ok=True)
    for folder, name in [(main_dir, "El-Colapso"), (soft_dir, "Destellos-suaves")]:
        subprocess.run([encoder, "-nostdin", "-y", "-v", "error", "-i", str(folder / "estudio.mp4"),
                        "-an", "-c:v", "copy", "-movflags", "+faststart", str(OUT / (name + ".mp4"))],
                       check=True)
    template = (HERE / "galeria.html").read_text(encoding="utf-8")
    (OUT / "Galeria.html").write_text(template.replace("__FRAMES__", json.dumps(frames)), encoding="utf-8")
    shutil.copyfile(main_dir / "screenshots/limite.png", OUT / "El-Colapso.png")
    previous = OUT.parent / "colapso-5.1-espacio" / "El-Colapso.mp4"
    if previous.is_file() and Path("C:/Windows/Fonts/segoeuib.ttf").is_file():
        layout = (r"[0:v]scale=1280:720,pad=1280:784:0:64:color=0x131c30,drawtext=fontfile='C\:/Windows/Fonts/segoeuib.ttf':fontsize=30:fontcolor=0xc2d1ef:x=32:y=17:text='El Colapso  /  Aro anterior'[a];"
                  r"[1:v]scale=1280:720,pad=1280:784:0:64:color=0x07203c,drawtext=fontfile='C\:/Windows/Fonts/segoeuib.ttf':fontsize=30:fontcolor=0x81deff:x=32:y=17:text='El Colapso  /  Aro ampliado'[b];"
                  r"[a][b]hstack=inputs=2:shortest=1")
        subprocess.run([encoder, "-nostdin", "-v", "error", "-y", "-i", str(previous),
                        "-i", str(main_dir / "estudio.mp4"), "-filter_complex", layout,
                        "-an", "-c:v", "libx264", "-threads", "6", "-crf", "16",
                        "-preset", "veryfast", "-pix_fmt", "yuv420p", "-movflags", "+faststart",
                        str(OUT / "Antes-y-ahora.mp4")], check=True)
    print(OUT)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "ffmpeg")
