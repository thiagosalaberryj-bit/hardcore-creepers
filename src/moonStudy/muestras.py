"""Package unmodified in-game frames and caption the vertical client capture."""
import base64
import json
from pathlib import Path
import re
import subprocess
import sys

root = Path('build/moon-study')
out = Path('build/muestras/luna-5.1')
out.mkdir(parents=True, exist_ok=True)
if (root/'study.result').read_text() != 'ok':
    raise ValueError('Run the study client first')

# Each lunar half-texel must belong to exactly one connected component.
shader = Path('src/moonStudy/resources/assets/hc5core/shaders/core/lunar_study.fsh')
rows = [a+b for a,b in re.findall(r'ivec2\(0x([1-5]{8}),0x([1-5]{8})\)', shader.read_text())]
assert len(rows)==16
for n in '12345':
    cells = {(x,y) for y,row in enumerate(rows) for x,id in enumerate(row) if id==n}
    todo = [cells.pop()]
    while todo:
        x,y = todo.pop()
        adjacent = cells.intersection({(x-1,y),(x+1,y),(x,y-1),(x,y+1)})
        todo.extend(adjacent)
        cells.difference_update(adjacent)
    assert not cells, 'Detached cells in region '+n

names = ['detalle','fractura','naranja','azul','blanco']
names += [f'serie-{i}-{j}' for i in range(2,6) for j in range(1,4)]
png = [(root/'screenshots'/(name+'.png')).read_bytes() for name in names]
assert len(set(png))==17 and all(frame.startswith(b'\x89PNG') for frame in png)
data = ['data:image/png;base64,'+base64.b64encode(frame).decode() for frame in png]
html = Path('src/moonStudy/galeria.html').read_text(encoding='utf8')
(out/'La-Luna-Rota.html').write_text(html.replace('__SHOTS__',json.dumps(data)),encoding='utf8')
print('5 connected solids, 17 views')

if len(sys.argv)==1:
    sys.exit(0)
subs="""[Script Info]
ScriptType: v4.00+
PlayResX: 720
PlayResY: 1280
WrapStyle: 2
[V4+ Styles]
Format: Name,Fontname,Fontsize,PrimaryColour,SecondaryColour,OutlineColour,BackColour,Bold,Italic,Underline,StrikeOut,ScaleX,ScaleY,Spacing,Angle,BorderStyle,Outline,Shadow,Alignment,MarginL,MarginR,MarginV,Encoding
Style: Heading,Segoe UI,47,&H00FAF7F2,&H00FFFFFF,&H95060002,&H99060606,-1,0,0,0,100,100,0,0,1,1.5,2,8,20,20,131,1
Style: Section,Segoe UI,25,&H00FFC8A9,&H00FFFFFF,&HC6060002,&H99060606,-1,0,0,0,100,100,3,0,1,1,1,8,20,20,84,1
Style: Text,Segoe UI,38,&H00FAF7F2,&H00FFFFFF,&H99060002,&H99060606,0,0,0,0,100,100,0,0,1,1.3,1.5,2,20,20,187,1
[Events]
Format: Layer,Start,End,Style,Name,MarginL,MarginR,MarginV,Effect,Text
"""
def cue(start,end,style,caption):
    subs_line=f'Dialogue: 0,0:00:{start:05.2f},0:00:{end:05.2f},{style},,0,0,0,,{{\\fad(240,240)}}{caption}\n'
    return subs_line

subs+=cue(0,4,'Section','HARDCORE CREEPERS    /    5.1')
subs+=cue(0,4,'Heading','La luna rota')
subs+=cue(0,3,'Text','Luna llena · 2,8 veces su tamaño')
subs+=cue(4.5,10.9,'Section','VISTA DE CERCA')
subs+=cue(6,10.9,'Heading','Una sola fractura')
subs+=cue(8.1,10.9,'Text','Cinco fragmentos en reposo')
colors=[r'{\c&H5AABFF&}Kamikaze',r'{\c&HFFBC63&}Tempestad',r'{\c&HFFF8F2&}Fantasma']
for k in range(3):
    start=11+k*4
    stop=min(22.6,start+4)
    subs+=cue(start,stop,'Section',f'CIELO ARDIENTE    /    0{k+1}')
    subs+=cue(start,stop,'Heading',('Primer encendido','Dos fragmentos','Tres fragmentos')[k])
    subs+=cue(start,stop,'Text',r'{\c&HDFD4CE&}   +   '.join(colors[:k+1]))
subs+=cue(23.5,27,'Section','CIELO ARDIENTE')
subs+=cue(24,27,'Text','Vista de juego  ·  70°')
ass=root/'rotulos.ass'
ass.write_text(subs,encoding='utf8')
subprocess.run([sys.argv[1],'-v','error','-y','-i',str(root/'estudio.mp4'),'-vf','ass='+ass.as_posix(),
    '-an','-c:v','libx264','-threads','5','-pix_fmt','yuv420p','-preset','fast','-crf','17',
    '-movflags','+faststart',str(out/'La-Luna-Rota.mp4')],check=True)

# A second MP4 works in phone viewers that restrict scripts in downloaded HTML.
chapters=subs.split('Dialogue:')[0]
titles=['Cielo ardiente','Noche de cacería','Tormenta tóxica','Persecución','Eclipse carmesí']
orders=[[0,1,2],[4,2,3],[1,3,0],[2,0,4],[3,4,1]]
colors.extend([r'{\c&HFF95C9&}Corruptor',r'{\c&H8B80FF&}Cazador'])
for i,title in enumerate(titles):
    t=6*i
    chapters+=cue(t,t+6,'Section',f'LA LUNA ROTA    /    0{i+1} DE 05')
    chapters+=cue(t,t+6,'Heading',title)
    for k in range(3):
        names=r'{\c&HDFD4CE&}  +  '.join(colors[idx] for idx in orders[i][:k+1])
        chapters+=cue(t+2*k,t+2*k+2,'Text',names)
ass=root/'series.ass'
ass.write_text(chapters,encoding='utf8')
subprocess.run([sys.argv[1],'-v','error','-y','-f','image2pipe','-framerate','1/2','-c:v','png','-i','pipe:0',
    '-vf','fps=30,crop=trunc(ih*9/32)*2:ih,scale=720:1280:flags=lanczos,setsar=1,ass='+ass.as_posix(),
    '-an','-c:v','libx264','-threads','5','-pix_fmt','yuv420p','-preset','fast','-crf','17',
    '-movflags','+faststart',str(out/'Cinco-secuencias.mp4')],input=b''.join(png[2:]),check=True)
