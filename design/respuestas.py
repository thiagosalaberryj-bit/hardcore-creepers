"""Build single repeats and the final jukebox master for Punto de fuga at 113 BPM, plus a 30 fps Resolve edit."""
from pathlib import Path
import os, subprocess
import numpy as np

base=Path('release-local')
out=base/'Respuestas'
out.mkdir(exist_ok=True, parents=True)
ff=os.environ.get('FFMPEG','ffmpeg')
rate=48000
frame=rate//30

def read(path):
    return np.frombuffer(subprocess.check_output([ff,'-v','error','-i',str(path),
        '-f','f32le','-ac','2','-ar',str(rate),'-']),dtype='<f4').reshape(-1,2)

def render(path,a,fmt):
    subprocess.run([ff,'-v','error','-y','-f','f32le','-ac','2','-ar',str(rate),
        '-i','-',*fmt,str(path)],input=a.astype('<f4').tobytes(),check=True)

def sample(bar,step):
    return round(rate*60/113*(4*bar+step/4+(.029 if step%2 else 0)))

paths=sorted((base/'Punto-de-fuga-pistas').glob('0*.wav'))
assert len(paths)==5
line=read(paths[3])
mix=line.copy()
for path in paths:
    if path!=paths[3]: mix+=read(path)
# A single answer per phrase. Keep the last two pickup notes clear.
phrases=[(2,5,11,4,.44),(5,6,11,4,.53),(9,7,12,3,.47),
         (11,6,10,3,.74),(27,4,9,4,.62),(45,6,11,4,.54),
         (49,7,12,3,.52),(51,6,10,3,.75),(67,4,9,4,.63),(71,6,10,3,.6)]
events=[]
for i,(bar,source,dest,length,gain) in enumerate(phrases,1):
    t=sample(bar,dest)
    n=sample(bar,dest+length)-t
    a=sample(bar,source)
    repeat=line[a:a+n,::-1]*gain
    repeat[:180]*=np.linspace(0,1,180)[:,None]
    repeat[-3200:]*=np.linspace(1,0,3200)[:,None]**2
    mix[t:t+n]+=repeat
    name=f'Eco-{i:02d}-compas-{bar+1}.wav'
    print(name,round(t/rate,3),round(abs(repeat).max(),3))
    pad=t%frame
    padded=np.pad(repeat,((pad,(-n-pad)%frame),(0,0)))
    render(out/name,padded,['-c:a','pcm_s24le'])
    events.append("  {'"+name+"',"+str(t//frame)+"}")
(out/'eventos.lua').write_text('return {\n'+',\n'.join(events)+'\n}\n')
master=np.tanh(mix*(1.1/.42))
master*=.806/np.max(np.abs(master))
master[-rate*3:]*=np.linspace(1,0,rate*3)[:,None]**2
preview = Path('build/muestras')
preview.mkdir(parents=True, exist_ok=True)
render(preview/'Punto-de-fuga-respuestas.mp3',master,['-c:a','libmp3lame','-b:a','256k'])

# The jukebox cues the local Minecraft sound event over this quiet tail.
# No game audio is embedded in either file.
final = np.zeros((round(164.5*rate),2),dtype=np.float32)
final[:len(master)] = master
meta = ['-metadata','title=Punto de fuga','-metadata','artist=Hardcore Creepers','-metadata','album=The Bestiary Update']
render('assets/musica/Punto-de-fuga-final.mp3',final,[*meta,'-c:a','libmp3lame','-b:a','256k'])
render('src/main/resources/assets/hc5core/sounds/music/ultimo_siseo.ogg',final,
       [*meta,'-af','pan=mono|c0=0.42*c0+0.42*c1','-c:a','libvorbis','-q:a','6'])
