"""Three alternate arrangements of Último siseo. Run from root with NumPy and ffmpeg."""
import os, subprocess
from pathlib import Path
import numpy as np
from functools import lru_cache

rate = 44100
mix = np.zeros((120*rate, 2), np.float32)
rng = np.random.default_rng(62784)
tau = np.pi*2
out = Path('assets/musica/versiones')
out.mkdir(exist_ok=True)
def put(at, sig, vol, pan=0):
    a = round(at*beat*rate)
    b = min(a+len(sig), len(mix))
    if b<=a: return
    for ch,side in enumerate((-1,1)):
        mix[a:b,ch] += sig[:b-a]*(vol*np.sqrt(1+side*pan))

@lru_cache(220)
def sound(kind,midi,duration):
    t=np.arange(round((duration+dict(piano=2.6,air=1.1,bell=2,strings=.65).get(kind,.4))*rate))/rate
    f=440*2**((midi-69)/12)
    phase=tau*f*t
    def env(a,d):
        return -np.expm1(-t/a)*np.exp(-np.maximum(t-duration,0)/d)
    if kind=='piano':
        x=sum(a*np.sin(phase*h*(1+.00018*h*h))*np.exp(-t*(.47+.15*h*h)) for h,a in enumerate((0,1,.5,.28,.14,.1,.06,.02)) if h)
        x+=.35*np.sin(phase*1.002)*np.exp(-.93*t)
        x*=env(.003,.49)
    elif kind=='bell':
        x=sum(a*np.sin(phase*h)*np.exp(-t*d) for h,a,d in [(1,1,1.9),(2.002,.41,3),(3.99,.13,4),(5.2,.043,9)])
        x*=env(.008,.45)
    elif kind=='air':
        x=(np.sin(phase+.14*np.sin(tau*4*t))+.26*np.sin(2*phase)+.36*np.sin(phase*.997))*env(.12,.29)
    elif kind=='strings':
        x=np.zeros_like(t)
        for j in (-1,0,1):
            p=phase*(1+j*.004)+.19*np.sin(tau*(5+.3*j)*t)
            x+=sum(np.sin(h*p)/h**1.35 for h in range(1,8))/3
        x*=env(min(.12,duration*.3),.145)
    elif kind=='brass':
        x=np.tanh(1.9*np.sin(phase+.8*np.sin(phase)*env(.09,.12)))*env(.038,.066)
    elif kind=='bass':
        x=np.tanh(1.55*np.sin(phase)+.38*np.sin(phase*2))*env(.009,.043)
    elif kind=='synth':
        x=(.54*np.sin(phase*1.004)+.54*np.sin(phase*.996)+.28*np.sin(phase*2)+.14*np.sin(phase*3))*env(.016,.088)
    elif kind=='pluck':
        x=np.sin(phase+1.47*np.sin(phase*2)*np.exp(-t*18))*np.exp(-t*4)*env(.003,.07)
    else:
        n=rng.normal(size=len(t))
        if kind=='kick':
            x=np.sin(tau*(49*t+2.85*(1-np.exp(-t*48))))*np.exp(-t*8)+.15*n*np.exp(-300*t)
        if kind=='tom':
            x=(np.sin(phase+tau*2*(1-np.exp(-t*24)))+.3*np.sin(phase*1.48))*np.exp(-t*5)+.24*n*np.exp(-t*39)
        if kind=='snare':
            x=.62*n*np.exp(-t*15)+.9*np.sin(tau*193*t)*np.exp(-t*27)
        if kind=='hat': x=np.diff(n,prepend=0)*np.exp(-t*49)
        if kind=='hiss':
            x=(np.convolve(n,np.ones(6)/2.4,'same')-np.convolve(n,np.ones(21)/9,'same'))*np.exp(-t*5)
        x*=env(.016 if kind=='hiss' else .0006,.06)
    return x.astype(np.float32)

def play(kind,at,n,vol,d=.4,pan=0):
    put(at,sound(kind,n,round(d*beat,4)),vol*rng.uniform(.93,1.03),pan)

chords=[(38,[53,57,60,64]),(34,[53,57,62,65]),(41,[53,57,60,67]),(36,[52,55,62,64]),
        (31,[50,53,57,62]),(34,[50,53,57,60]),(38,[53,57,60,64]),(33,[52,55,61,64])]
theme=[[74,77,81,79,77],[74,72,69],[69,72,77,79],[76,74,72],
       [70,74,77,81],[82,81,77,74],[76,77,74],[69,73,76,73]]
def arrange(style,bpm,transpose,bars,beats,title):
    global beat
    beat=60/bpm
    mix.fill(0)
    sound.cache_clear()
    for bar in range(bars-1):
        at=bar*beats
        end=bar>=bars-4
        bridge=bars//2-2<=bar<bars//2+2
        loud=not bridge and 8<=bar<bars-4
        peak=bars-12<=bar<bars-4
        index=([5,7,0][bar-bars+4] if end else (bar-4)%8)
        root,ns=chords[index]
        root+=transpose
        ns=[n+transpose for n in ns]
        notes=[n+transpose for n in theme[index]]
        if end: notes=[[77,74,70],[76,73,69],[74]][bar-bars+4]
        if style==1:
            play('piano',at,root,.13,3.3,-.23)
            for j,k in enumerate([0,1,2,3,1,2,3,2]):
                if (bridge or end or bar<4) and j%2: continue
                play('piano',at+j*.5+.022*(j%2),ns[k],.076 if j%2 else .095,1.3,.24*(j%3-1))
            if loud:
                for i in [0,2]: play('air',at,ns[i],.043,3.6,(-1)**i*.55 if i==0 else -.55)
            if bar>=4:
                for j,n in enumerate(notes):
                    pos=at+[0,1.5,2,3.25,3.75][j]
                    if bridge and j%2: continue
                    play('piano',pos,n,.123,.84,.12)
                    if j==0 or peak and j==2:play('bell',pos+.02,n+12,.052,1.5,-.36)
            if bar%8==3:play('hiss',at+3,0,.022,.9,.35)
        elif style==2:
            for j,k in enumerate([0,2,1,3,2,3,1,2]):
                if not loud and j%2: continue
                play('pluck',at+j/2,ns[k]+(12 if j%3==0 else 0),.085,.37,(-1)**j*.47)
            if not end:
                for j in range(4 if loud else 1):
                    play('bass',at+j+(.42 if loud else 0),root,.18,.52 if loud else 2.8)
                if not bridge and bar>=4:
                    for b in range(4):
                        if loud or b%2==0:play('kick',at+b,0,.39,.66)
                        if b%2:play('snare',at+b+.01,0,.128,.58,.14)
                        play('hat',at+b+.5,0,.048,.22,-.27)
                        if peak: play('hat',at+b+.76,0,.025,.18,.38)
                    play('hiss',at+3.5,0,.053,.5,.32)
            for j,n in enumerate(ns):
                play('air',at,n,.032,3.45,(j-1.5)*.4)
            if bar>=8 or end:
                for j,n in enumerate(notes):
                    pos=at+[0,1.5,2,3,3.5][j]
                    play('synth' if loud else 'bell',pos,n,.117,1.12 if j==0 else .38)
                    if peak:play('synth',pos,n-12,.068,.37,-.43)
                    play('pluck',pos+.75,n,.038,.4,.57)
        else:
            # Eight eighth notes in other versions become two groups of three in this one.
            play('strings',at,root,.152,2.73,-.43)
            for j,k in enumerate([0,1,2,0,3,1]):
                if bridge and j%3:continue
                play('strings',at+.5*j,ns[k]-(12 if j%3==0 else 0),.118 if j%3==0 else .084,.29,.37)
            if loud:
                for b in ([0,1,1.5,2.5] if bar%4==3 else [0,1.5]):
                    play('tom',at+b,33 if not b else 38,.24 if not b else .156,.66,.17 if b else -.22)
                if bar%2==0:play('kick',at,0,.27,.74)
                if bar%4==3:play('hiss',at+2,0,.066,.7,-.4)
                if peak:
                    for j in range(6):play('snare',at+j/2,0,.055 if j%3==0 else .016,.26,.45)
            for j,n in enumerate(notes[:4]):
                pos=at+[0,1,1.5,2.5][j]
                if bar>=4 and not bridge:
                    play('brass' if peak or (loud and bar%16<8) else 'strings',pos,n-12,.137,.83 if j%2==0 else .34)
                if j%2==0:play('bell',pos,n,.08 if loud else .114,1.22,-.22)
    t=np.arange(rate*4)/rate
    for at in [0,(bars//2-2)*beats,(bars-12)*beats,(bars-3)*beats]:
        n=rng.normal(size=len(t))
        low=np.fft.irfft(np.fft.rfft(n)*np.exp(-((np.fft.rfftfreq(len(t),1/rate)-63)/36)**2))
        put(at,(low/low.std()*.064+n*.008)*np.exp(-t*.9)*(1-np.exp(-t*7)),[0,.52,.68,1.28][style],.13)
    dry=mix.copy()
    for side in (0,1):
        impulse=rng.normal(size=len(t))*np.exp(-t*[0,1.8,3.2,2.4][style])*(1-np.exp(-t*20))
        impulse=np.convolve(impulse,np.ones(7)/7,'same')
        impulse*=([0,.26,.135,.23][style]/np.linalg.norm(impulse))
        impulse[int(rate*beat*(.75+.25*side))]+=.13
        chunk=262144
        ir=np.fft.rfft(impulse,2*chunk)
        for k in range(0,len(mix),chunk):
            voice=np.fft.irfft(np.fft.rfft(dry[k:k+chunk,1-side],2*chunk)*ir)
            b=min(k+len(voice),len(mix))
            mix[k:b,side]+=voice[:b-k]
    mix[:1000]*=np.linspace(0,1,1000)[:,None]
    mix[-rate*3:]*=np.linspace(1,0,rate*3)[:,None]**2
    master=np.tanh(.18*mix/np.sqrt(np.mean(mix**2)))
    master*=.91/np.max(abs(master))
    ff=os.environ.get('FFMPEG','ffmpeg')
    for file,args in [(out/(title+'.mp3'),['-c:a','libmp3lame','-b:a','256k']),
                      (Path('release-local')/(title+'.wav'),['-ar','48000','-c:a','pcm_s24le'])]:
        file.parent.mkdir(exist_ok=True)
        subprocess.run([ff,'-loglevel','error','-y','-f','f32le','-ar',str(rate),'-ac','2','-i','-',
                        '-metadata','artist=Hardcore Creepers','-metadata','title='+title,*args,str(file)],
                        input=master.astype('<f4').tobytes(),check=True)
    print(title,round(float(np.sqrt(np.mean(master**2))),4),flush=True)

arrange(1,80,2,40,4,'01-Lluvia-de-cristal')
arrange(2,112,-2,56,4,'02-Pulso-de-redstone')
arrange(3,108,5,72,3,'03-La-ultima-tormenta')
