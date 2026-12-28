"""Export the two 5.3 gameplay sequences with the actual client soundtrack."""
import csv
import sys
from statistics import median
from islas import ROOT, run, gallery

LAB = ROOT / "build/collapse-tempest"
OUT = ROOT / "build/muestras/colapso-5.3"


def videos():
    with (LAB / "tempest.csv").open() as f:
        events = list(csv.reader(f))
    blast = int(events[0][1])
    if [int(row[1])-blast for row in events if row[0]=="bolt"] != [40,60,80]:
        raise ValueError("Unexpected strike timing")
    if sum(row[0]=="impact" for row in events)!=6:
        raise ValueError("Incomplete landing")
    clip(LAB, 5.1, 20.3, "Tempestad")
    clip(LAB, 20.3, 48, "Isla-primera-persona")


def clip(source, start, end, name, out=OUT):
    # OpenAL Soft records the study client alone, stereo signed 16-bit at 48 kHz.
    # Use the median write offset for this shot to keep pitch and timing intact.
    with (source/"sync.csv").open() as f:
        sync = [(int(n)/30, int(size)/192000) for n, size in csv.reader(f)]
    offsets = [t-frame for frame, t in sync if start<=frame<end]
    if not offsets or min(offsets)<0 or max(offsets)-min(offsets)>.25:
        raise ValueError(f"Check OpenAL synchronization for {name}: {offsets}")
    offset = median(offsets)
    print(f"{name}: sound offset {offset:.3f} s, spread {max(offsets)-min(offsets):.3f} s")
    run("-ss",str(start),"-i",source/"estudio.mp4","-ss",str(start+offset),"-i",source/"game.wav",
        "-t",f"{end-start:.3f}","-map","0:v","-map","1:a","-c:v","libx264","-crf","16","-threads","4",
        "-preset","veryfast","-c:a","aac","-b:a","224k","-movflags","+faststart",out/(name+".mp4"))


if __name__ == "__main__":
    report = (LAB/"study.result").read_text()
    if not report.startswith("ok shots=22 ") or "film=true" not in report:
        raise ValueError(report)
    OUT.mkdir(parents=True,exist_ok=True)
    videos()
    if "--wide" in sys.argv:
        wide=ROOT/"build/collapse-islands"
        clip(wide,10,40,"Islas")
        (OUT/"Islas.png").write_bytes((wide/"screenshots/conjunto.png").read_bytes())
    gallery(LAB, OUT, "TempestLab", "5.3", "Tempestad e islas", [
        "Tempestad", "Salto", "Persecución", "Inicio de la mecha", "Carga",
        "Mecha", "Explosión", "Zonas de descarga", "Primer rayo", "Segundo rayo", "Tercer rayo",
        "Campo residual", "Últimas descargas", "Sobre el terreno", "Ascenso", "En suspensión",
        "Salto", "En altura", "Panorama", "Antes del descenso", "Caída", "De vuelta en tierra"])
    for name in ["zonas","rayo1","panorama"]:
        (OUT/(name+".png")).write_bytes((LAB/"screenshots"/(name+".png")).read_bytes())
