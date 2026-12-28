"""Export the 5.4 inspection shots with the recorded client sound."""
import csv
from islas import ROOT, gallery
from tempestad import clip

LAB = ROOT / "build/collapse-singularity"
WIDE = ROOT / "build/collapse-islands"
RIDE = ROOT / "build/collapse-tempest"
OUT = ROOT / "build/muestras/colapso-5.4"


def filmed(source):
    result = (source/"study.result").read_text()
    if not result.startswith("ok shots=") or "film=true" not in result:
        raise ValueError(result)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for source in (LAB, WIDE, RIDE):
        filmed(source)
    with (LAB/"singularity.csv").open() as f:
        records = list(csv.reader(f))
    if len(records)!=7 or float(records[0][2])>5 or any(float(r[2])<2*float(records[3][2])+4.5 for r in records[4:]):
        raise ValueError(records)
    clip(LAB, 0, 12.5, "Singularidad", OUT)
    clip(LAB, 13.5, 22, "Pulso", OUT)
    clip(LAB, 26.5, 37.5, "Rayos", OUT)
    clip(WIDE, 10, 40, "Islas", OUT)
    clip(RIDE, 20.3, 48, "Viaje", OUT)
    gallery(LAB,OUT,"SingularityLab","5.4","Singularidad y rayos",[
        "Aproximación", "Persecución", "Activación a cinco bloques", "Carga", "Crecimiento", "Núcleo",
        "Luces a 16, 24 y 32 bloques", "Inicio del pulso", "Primer cuarto", "Mitad del pulso",
        "Último cuarto", "Alcance máximo", "Colapso", "Tempestad", "Explosión", "Zonas exteriores",
        "Primer rayo", "Segundo rayo", "Tercer rayo", "Suelo electrificado", "Últimas descargas", "Fin del campo"])
    for source, name in [(LAB,"radio32"),(LAB,"rayo2"),(WIDE,"conjunto")]:
        (OUT/(name+".png")).write_bytes((source/"screenshots"/(name+".png")).read_bytes())


if __name__ == "__main__":
    main()
