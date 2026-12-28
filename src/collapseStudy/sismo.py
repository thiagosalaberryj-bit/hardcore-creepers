"""Gameplay recorded by the 5.7 client. Keep the raw recordings out of the mod."""
import sys
from PIL import Image
from islas import ROOT, run
from singularidad import filmed
from tempestad import clip
from vortice import label
from anochecer import LAB as DUSK, compare

LAB=ROOT/"build/collapse-seismic"
OUT=ROOT/"build/muestras/colapso-5.7-revision"


def check_palette():
    # Read original camera pixels below the sky, before encoding, cropping or adding titles.
    for name,charged in (("azul",False),("estallido",False),("disco",True),("descarga",True)):
        violet=cyan=0
        with Image.open(DUSK/"screenshots"/(name+".png")) as shot:
            if shot.size!=(1920,1080):
                raise ValueError(shot.size)
            pixels=shot.load()
            for y in range(496,831):
                for x in range(530,1390):
                    r,g,b=pixels[x,y][:3]
                    if b<=160 or b<=r+13:
                        continue
                    cyan+=b>=g and g>r+28
                    violet+=r>g+22
        print(f"{name} violet={violet} cyan={cyan}")
        expected,wrong=(cyan,violet) if charged else (violet,cyan)
        if expected<500 or wrong>expected*.01:
            raise ValueError(f"Mixed Singularity palettes in {name}")


def singularity():
    filmed(DUSK)
    check_palette()
    clip(DUSK,22.15,30.95,"Azul",DUSK)
    clip(DUSK,31.9,40.7,"Electrica",DUSK)
    compare(OUT,"0xd4a4ff")
    clip(DUSK,31.9,40.7,"Transicion",OUT)


def seismic():
    filmed(LAB)
    clip(LAB,1.45,5.2,"Uno",LAB)
    clip(LAB,8.45,12.2,"Dos",LAB)
    filters=[]
    for index,title,color in [(0,"Impacto sísmico I    /    4 bloques","0xd4a4ff"),
                              (1,"Impacto sísmico II    /    6 bloques","0x91efff")]:
        filters.append(f"[{index}:v]drawbox=x=0:y=0:w=1920:h=96:color=0x091429@0.85:t=fill,"
                       +label(title,45,20,43,color)+","+label("Caída de 19 bloques",1440,30,31,"white")
                       +f"[v{index}]")
    filters.append("[v0][0:a][v1][1:a]concat=n=2:v=1:a=1[v][s]")
    target=OUT/"Impacto.mp4"
    run("-i",LAB/"Uno.mp4","-i",LAB/"Dos.mp4","-filter_complex",";".join(filters),
        "-map","[v]","-map","[s]","-c:v","libx264","-preset","veryfast","-threads","4",
        "-crf","16","-pix_fmt","yuv420p","-c:a","aac","-b:a","224k","-movflags","+faststart",target)
    clip(LAB,36.65,59.95,"Reliquias",LAB)
    names=[("Núcleo de tormenta",0,5.95),("Singularidad contenida",5.95,12.15),
           ("Núcleo del colapso",12.15,18.35),("Reliquias",18.35,23.3)]
    titles=[label(text,50,38,36,"white")+f":box=1:boxcolor=0x090f23@0.80:boxborderw=16:enable='gte(t,{a})*lt(t,{b})'"
            for text,a,b in names]
    run("-i",LAB/"Reliquias.mp4","-vf",",".join(titles),"-c:v","libx264","-preset","veryfast",
        "-threads","4","-crf","16","-c:a","copy","-movflags","+faststart",OUT/"Reliquias.mp4")
    clip(LAB,25.35,28.65,"Mazo",OUT)
    clip(LAB,17.9,21.75,"Recarga",LAB)
    # The live progress marks are only two UI pixels high. Show the same frames enlarged.
    meter=("[0:v]split[scene][hud];[hud]crop=60:48:1190:1032,scale=240:192:flags=neighbor[zoom];"
           "[scene][zoom]overlay=56:52,drawbox=x=296:y=52:w=478:h=192:color=0x091429@0.9:t=fill,"+label("Recarga por golpes",320,108,40,"white")+","+
           label("Tres ataques completos",320,167,30,"0xe3baff")+"[v]")
    run("-i",LAB/"Recarga.mp4","-filter_complex",meter,"-map","[v]","-map","0:a",
        "-c:v","libx264","-preset","veryfast","-threads","4","-crf","16","-c:a","copy",
        "-movflags","+faststart",OUT/"Recarga.mp4")
    for at,name in [(2.24,"Impacto-I"),(5.91,"Impacto-II")]:
        run("-ss",str(at),"-i",target,"-frames:v","1",OUT/(name+".png"))
    for at,name in [(2,"Tormenta"),(9,"Horizonte"),(13.68,"Colapso"),(21,"Reliquias")]:
        run("-ss",str(at),"-i",OUT/"Reliquias.mp4","-frames:v","1",OUT/(name+".png"))


def trophies():
    # Keep one uninterrupted five-second cycle from each of the three close-ups.
    rows=["[0:v]split=3[a][b][c]"]
    for i,(track,start) in enumerate(zip("abc",(36.95,43.25,49.4))):
        rows.append(f"[{track}]trim=start={start}:duration=5,setpts=PTS-STARTPTS,"
                    f"crop=760:994:580:70,scale=640:836[v{i}]")
    names=[("Núcleo de tormenta","0x95efff"),("Singularidad contenida","0xd7abff"),("Núcleo del colapso","0x76caff")]
    title=",".join(label(text,f"{i*640}+320-text_w/2",33,37,tint) for i,(text,tint) in enumerate(names))
    rows.append("[v0][v1][v2]hstack=inputs=3,pad=1920:948:0:112:0x091124,"
                "drawbox=x=638:y=0:w=4:h=948:color=0x091124:t=fill,"
                "drawbox=x=1278:y=0:w=4:h=948:color=0x091124:t=fill,"+title+"[v]")
    run("-i",LAB/"estudio.mp4","-filter_complex",";".join(rows),"-map","[v]","-an",
        "-pix_fmt","yuv420p","-c:v","libx264","-crf","15","-preset","veryfast","-threads","4",
        "-movflags","+faststart",OUT/"Trio.mp4")
    run("-ss","0.68","-i",OUT/"Trio.mp4","-frames:v","1",OUT/"Trio.png")


def reel():
    inputs=[]
    graphs=[]
    joins=[]
    for i,(file,heading) in enumerate([("Impacto",""),("Mazo","Golpe descendente con mazo"),("Reliquias",""),("Singularidad","")]):
        inputs.extend(["-i",OUT/(file+".mp4")])
        video=(f"[{i}:v]setsar=1")
        if heading:
            video+=",drawbox=x=0:y=0:w=1920:h=90:color=0x091429@0.85:t=fill,"+label(heading,45,17,43,"0x91efff")
        graphs.append(video+f"[v{i}]")
        joins.append(f"[v{i}][{i}:a]")
    graphs.append("".join(joins)+"concat=n=4:v=1:a=1[v][a]")
    run(*inputs,"-filter_complex",";".join(graphs),"-map","[v]","-map","[a]",
        "-c:v","libx264","-preset","veryfast","-threads","4","-crf","17",
        "-pix_fmt","yuv420p","-c:a","aac","-b:a","224k","-movflags","+faststart",OUT/"Revision-5.7.mp4")


if __name__=="__main__":
    OUT.mkdir(parents=True,exist_ok=True)
    if "--boots" not in sys.argv:
        singularity()
    if "--sky" not in sys.argv:
        seismic()
        trophies()
        if (OUT/"Singularidad.mp4").exists():
            reel()
