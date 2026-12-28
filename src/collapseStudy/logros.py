"""Review 5.8 from BookLab, DuskLab and SeismicLab captures. Run after all three pass."""
from shutil import copyfile
from islas import ROOT, run
from singularidad import filmed
from tempestad import clip
from vortice import label

book = ROOT/"build/phase-three-client"
dusk = ROOT/"build/collapse-dusk"
ground = ROOT/"build/collapse-seismic"
out = ROOT/"build/muestras/colapso-5.8"


def main():
    out.mkdir(parents=True, exist_ok=True)
    if (book/"book.result").read_text().strip() != "0":
        raise ValueError("Run -PbookSmoke first")
    for folder in (ground,dusk):
        filmed(folder)
    for name in ("event-goals","secrets","goal52","goal56","goal60"):
        copyfile(book/"screenshots"/(name+".png"),out/(name+".png"))
    copyfile(ground/"screenshots/onda2.png",out/"Suelos.png")
    clip(ground,8.45,12.2,"Suelos",out)
    clip(dusk,21.6,30.95,"Escape",out)
    clip(dusk,44,48,"Victoria",out)
    shots = ["event-goals","goal52","goal56","goal60"]
    run(*(v for name in shots for v in ("-i",out/(name+".png"))),
        "-filter_complex",";".join(f"[{i}:v]crop=800:466:240:127[g{i}]" for i in range(4))
        + ";[g0][g1][g2][g3]xstack=inputs=4:layout=0_0|808_0|0_474|808_474:fill=0x151724",
        "-frames:v","1",out/"Logros.png")
    cuts = [
        ("Escape", "60    /    A contratiempo", "Prueba de escape por distancia", "0xb99dff"),
        ("Victoria", "52    /    Todavía en pie", "Llegar con vida al amanecer", "0xffd38b"),
        ("Suelos", "56    /    Abran paso", "Una onda en cuatro superficies", "0x9fedff")]
    layers = []
    for i,(_,name,detail,color) in enumerate(cuts):
        layers.append(f"[{i}:v]drawbox=x=0:y=0:w=1920:h=94:color=0x0e1426@0.9:t=fill,"
                      + label(name,42,18,44,color)+","+label(detail,1320,29,30,"white")
                      + f",setpts=PTS-STARTPTS[v{i}]")
        layers.append(f"[{i}:a]asetpts=PTS-STARTPTS[a{i}]")
    # End each sequence on the real book entry from the isolated test inventory.
    cards = ["goal60","goal52","goal56"]
    for i in range(3):
        layers.append(f"[{i+3}:v]scale=1920:1080:flags=neighbor,setsar=1,format=yuv420p,trim=duration=3.5,setpts=PTS-STARTPTS[c{i}]")
        layers.append(f"anullsrc=r=48000:cl=stereo:d=3.5[s{i}]")
    layers.append("".join(f"[v{i}][a{i}][c{i}][s{i}]" for i in range(3))+"concat=n=6:v=1:a=1[v][a]")
    run(*(v for name,_,_,_ in cuts for v in ("-i",out/(name+".mp4"))),
        *(v for name in cards for v in ("-framerate","30","-loop","1","-t","3.5","-i",out/(name+".png"))),
        "-filter_complex",";".join(layers),"-map","[v]","-map","[a]","-c:v","libx264",
        "-crf","17","-preset","veryfast","-threads","4","-c:a","aac","-b:a","224k",
        "-movflags","+faststart",out/"El-colapso.mp4")


if __name__=="__main__":
    main()
