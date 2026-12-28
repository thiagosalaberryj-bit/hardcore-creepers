"""Export the recorded opening and a trophy montage. Run after dusk -Pscore and seismic."""
import csv
from statistics import median
from pathlib import Path
from islas import ROOT, run
from tempestad import clip

OUT = ROOT / "build/muestras/colapso-noche"
DUSK = ROOT / "build/collapse-dusk"
NIGHT = ROOT / "build/collapse-night"
SEISMIC = ROOT / "build/collapse-seismic"

def sprites(names, size, side, name):
    args = ["-f","lavfi","-i",f"color=0x302d39:size={side*len(names)}x{side}"]
    filters = []
    for i, item in enumerate(names, 1):
        args.extend(["-i",ROOT/f"src/main/resources/assets/hc5core/textures/item/{item}.png"])
        filters.append(f"[{i}:v]scale={size}:{size}:flags=neighbor[p{i}]")
    origin = (side-size)//2
    stream = "[0:v]"
    for i in range(1, len(names)+1):
        output = f"[v{i}]" if i<len(names) else ""
        filters.append(f"{stream}[p{i}]overlay={origin+(i-1)*side}:{origin}{output}")
        stream = output
    run(*args, "-filter_complex",";".join(filters),"-frames:v","1",OUT/name)


def gallery():
    sprites(["contained_singularity","collapse_core","storm_core"],288,320,"Reliquias.png")
    sprites(["ultimo_siseo","goals/60"],224,288,"Discos.png")
    parts = [(0,8),(14,10),(99,9),(196,8),(365,10),(525,15)]
    filters = [f"[0:a]atrim=start={t}:duration={d},asetpts=PTS-STARTPTS,"
               f"afade=in:d=0.008,afade=out:st={d-.05}:d=0.05[a{i}]" for i,(t,d) in enumerate(parts)]
    filters.append("".join(f"[a{i}]" for i in range(len(parts)))+f"concat=n={len(parts)}:v=0:a=1")
    run("-i",OUT/"El-Colapso.wav","-filter_complex",";".join(filters),
        "-c:a","libmp3lame","-b:a","256k",OUT/"Resumen.mp3")
    page = Path(__file__).with_suffix(".html").read_text(encoding="utf8")
    (OUT/"index.html").write_text(page, encoding="utf8")


def night():
    with (NIGHT/"sync.csv").open() as f:
        offset=median(int(size)/192000-int(frame)/30 for frame,size in csv.reader(f))
    run("-i",NIGHT/"estudio.mp4","-ss",str(offset),"-i",NIGHT/"game.wav","-map","0:v","-map","1:a",
        "-t","604","-c:v","copy","-c:a","aac","-b:a","224k","-movflags","+faststart",OUT/"Noche-completa.mp4")


def opening():
    clip(DUSK, 0, 48, "Partida", OUT)
    run("-ss","23","-i",OUT/"Partida.mp4","-frames:v","1","-q:v","2",OUT/"Apertura.jpg")


def trophies():
    run("-ss","36.60","-i",SEISMIC/"estudio.mp4","-ss","38","-i",OUT/"Despues-del-trueno.wav",
        "-t","23.4","-map","0:v","-map","1:a","-af","afade=t=in:st=0:d=1,afade=t=out:st=21.4:d=1.9",
        "-c:v","libx264","-crf","16","-preset","veryfast","-threads","4","-c:a","aac","-b:a","256k",
        "-movflags","+faststart",OUT/"Trofeos.mp4")
    run("-i",SEISMIC/"screenshots/horizonte.png","-i",SEISMIC/"screenshots/nube.png",
        "-i",SEISMIC/"screenshots/tormenta.png","-filter_complex",
        "[0:v]crop=1050:1050,scale=550:550[a];[1:v]crop=1050:1050,scale=550:550[b];"
        "[2:v]crop=1050:1050,scale=550:550[c];[a][b][c]hstack=inputs=3",
        "-frames:v","1",OUT/"Detalle.png")
    run("-i",SEISMIC/"screenshots/reliquias.png","-frames:v","1",OUT/"En-juego.png")


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    night()
    opening()
    trophies()
    gallery()
