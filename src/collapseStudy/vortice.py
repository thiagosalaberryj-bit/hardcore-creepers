"""Synchronized split screens from the isolated VortexLab client, with game audio."""
import csv
import math
from islas import ROOT, run
from tempestad import clip
from singularidad import filmed

LAB = ROOT / "build/collapse-vortex"
OUT = ROOT / "build/muestras/colapso-5.5"


def label(text, x, y, size, color):
    return (rf"drawtext=fontfile='C\:/Windows/Fonts/segoeuib.ttf':text='{text}'"
            f":fontsize={size}:fontcolor={color}:x={x}:y={y}")


def rotation(data, scene):
    last=math.pi/2
    total=0
    for row in data:
        if row[:2]!=["path",str(scene)]:
            continue
        x,z=map(float,row[3:])
        angle=math.atan2(z,x)
        if math.hypot(x,z)>1:
            total+=math.remainder(angle-last,math.tau)
        last=angle
    return round(math.degrees(total))


def side_by_side(name, reference, event, left, right, when, zoom=False):
    crop=400 if zoom else 1080
    view=f"crop={crop}:{crop},scale=960:960:flags=lanczos"
    layers = [
        f"[0:v]{view}[a]",
        f"[1:v]{view}[b]",
        "[a][b]hstack,pad=1920:1080:0:120:0x0b1222,"
        "drawbox=x=958:y=0:w=4:h=1080:color=0x0b1222:t=fill,"
        + ",".join([label(event,40,18,39,"0xddd6ff"),label(left,40,72,26,"white"),
                    label("El Colapso",1000,18,39,"0x75d9ff"),label(right,1000,72,26,"white")])+"[v]",
        "[0:a]pan=mono|c0=0.5*c0+0.5*c1[l]",
        "[1:a]pan=mono|c0=0.5*c0+0.5*c1[r]",
        "[l][r]join=inputs=2:channel_layout=stereo:map=0.0-FL|1.0-FR[s]"
    ]
    target=OUT/(name+".mp4")
    source="Singularidad" if zoom else name
    run("-i",LAB/(reference+".mp4"),"-i",LAB/(source+".mp4"),"-filter_complex",";".join(layers),
        "-map","[v]","-map","[s]","-c:v","libx264","-preset","veryfast","-threads","4",
        "-crf","16","-pix_fmt","yuv420p","-c:a","aac","-b:a","224k","-movflags","+faststart",target)
    run("-ss",str(when),"-i",target,"-frames:v","1",OUT/(name+".png"))


if __name__=="__main__":
    filmed(LAB)
    with (LAB/"vortex.csv").open() as f:
        data=list(csv.reader(f))
    if [float(r[3]) for r in data if r[0]=="blast"]!=[7,10.5,11,12.5,12.5,24]:
        raise ValueError("Unexpected powers")
    OUT.mkdir(parents=True,exist_ok=True)
    for start,end,name in [(0,9.6,"Horizonte"),(9.6,19.2,"Singularidad"),
                           (19.2,29.2,"Tormenta"),(29.2,39.2,"Tempestad")]:
        clip(LAB,start,end,name,LAB)
    clip(LAB,39.2,48,"Combinacion",OUT)
    side_by_side("Singularidad","Horizonte","La noche del horizonte",
                 "Pulso de 16 a 24 bloques   /   Potencia 7",
                 "Pulso de 16 a 32 bloques   /   Potencia 10,5",7.7)
    side_by_side("Remolino","Horizonte","La noche del horizonte",
                 f"Giro desde 8 bloques   /   {rotation(data,0)}°",
                 f"Giro desde 8 bloques   /   {rotation(data,1)}°",3.1,True)
    side_by_side("Tempestad","Tormenta","La tormenta eterna",
                 "Potencia 11   /   Sin sobrecarga",
                 "Potencia 12,5   /   Tres rayos tras la explosión",7.55)
