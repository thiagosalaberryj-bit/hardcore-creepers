"""Separate camera cuts of the same calendar session, including the client sound."""
from islas import ROOT, run
from singularidad import filmed
from tempestad import clip
from vortice import label

LAB=ROOT/"build/collapse-dusk"
OUT=ROOT/"build/muestras/colapso-5.6"


def main():
    filmed(LAB)
    OUT.mkdir(exist_ok=True,parents=True)
    clip(LAB,0,15.7,"Apertura",OUT)
    clip(LAB,15.8,22.1,"Pozos",OUT)
    clip(LAB,22.15,30.95,"Azul",LAB)
    clip(LAB,31.9,40.7,"Electrica",LAB)
    clip(LAB,40.45,48,"Cierre",OUT)
    compare(OUT)


def compare(out, left_color="0x63aaff"):
    layers=[
        "[0:v]crop=1080:1080,scale=960:960[a]",
        "[1:v]crop=1080:1080,scale=960:960[b]",
        "[a][b]hstack,pad=1920:1080:0:120:0x071226,"
        "drawbox=x=958:y=0:w=4:h=1080:color=0x071226:t=fill,"
        + ",".join([label("Singularidad",40,17,40,left_color),
                    label("Sin carga   /   Potencia 10,5",40,71,26,"white"),
                    label("Singularidad + Tempestad",1000,17,40,"0x5cfcff"),
                    label("Carga eléctrica   /   Potencia 24",1000,71,26,"white")])+"[v]",
        "[0:a]pan=mono|c0=0.5*c0+0.5*c1[l]","[1:a]pan=mono|c0=0.5*c0+0.5*c1[r]",
        "[l][r]join=inputs=2:channel_layout=stereo:map=0.0-FL|1.0-FR[s]"]
    target=out/"Singularidad.mp4"
    run("-i",LAB/"Azul.mp4","-i",LAB/"Electrica.mp4","-filter_complex",";".join(layers),
        "-map","[v]","-map","[s]","-c:v","libx264","-preset","veryfast","-threads","4",
        "-crf","16","-pix_fmt","yuv420p","-c:a","aac","-b:a","224k","-movflags","+faststart",target)
    for at,name in [(6.35,"Nucleos"),(7.21,"Explosion")]:
        run("-ss",str(at),"-i",target,"-frames:v","1",out/(name+".png"))


if __name__=="__main__":
    main()
