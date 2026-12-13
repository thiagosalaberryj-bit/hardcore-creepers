"""Último siseo | Hardcore Creepers. Original 48-bar score, 96 BPM.
Run from project root with NumPy and ffmpeg (or set FFMPEG). No samples required.
"""
import math
import os
from pathlib import Path
import subprocess
import numpy as np

rate, beat = 44100, 60 / 96
length = 120 * rate
rng = np.random.default_rng(210612)
mix = np.zeros((length, 2), np.float32)
send = np.zeros_like(mix)
tau = 2 * np.pi


def put(at, y, gain, pan=0, room=.2):
    a = int(at * beat * rate)
    b = min(a + len(y), length)
    if a >= b:
        return
    x = y[:b-a] * gain
    for i, k in enumerate([1-pan, 1+pan]):
        mix[a:b, i] += x * math.sqrt(k)
        send[a:b, i] += x * math.sqrt(k) * room


def times(seconds):
    return np.arange(round(rate * seconds)) / rate


def tone(at, midi, kind, amp, pan=0, dur=1):
    f = 440 * 2 ** ((midi - 69) / 12)
    t = times(dur * beat + dict(pad=.8, bass=.12, bell=2.8, key=1.35, wood=.32, lead=.55)[kind])
    p = tau * f * t
    def env(attack, release):
        return (1-np.exp(-t/attack)) * np.exp(-np.maximum(0, t-dur*beat)/release)
    if kind == 'key':
        y = np.sin(p + .89*np.sin(2*p)*np.exp(-t*6)) + .24*np.sin(p*2.003)*np.exp(-t*2.8)
        y *= env(.007,.18)*np.exp(-t*1.45)
    elif kind == 'wood':
        y = np.sin(p)*np.exp(-t*19) + .55*np.sin(p*2.72)*np.exp(-t*62)
        y += .32*rng.normal(size=len(t))*np.exp(-t*390)
        y *= env(.0005,.035)
    elif kind == 'bell':
        y = sum(a*np.sin(p*n)*np.exp(-t*d) for a,n,d in
                [(1,1,1.5),(.31,2.006,2.3),(.16,2.995,3.8),(.13,4.21,7),(.07,6.33,13)])
        y *= env(.003,.58)
    elif kind == 'lead':
        v = .19*np.sin(tau*4.6*t)*np.minimum(1,t*3)
        y = (.74*np.sin(p+v)+.26*np.sin(p*1.003+v)+.18*np.sin(3*p+v)) * env(.024,.083)
        y *= .62+.38*np.exp(-t*4)
    elif kind == 'pad':
        y = (.56*np.sin(p*.997)+.52*np.sin(p*1.003)+.16*np.sin(p*2.001)+.06*np.sin(p*3.002))
        y *= env(.31,.16)*(.84+.16*np.sin(tau*.43*t))
    else:
        y = np.tanh(1.15*np.sin(p)+.33*np.sin(p*2)+.14*np.sin(p*3)*np.exp(-t*4))
        y *= env(.012,.025)*(.68+.32*np.exp(-t*3))
    put(at,y,amp*rng.uniform(.94,1.04),pan,dict(pad=.45,bass=.015,bell=.75,key=.48,wood=.31,lead=.48)[kind])


def drum(at, kind, amp, pan=0):
    t = times(.64)
    n = rng.normal(size=len(t))
    hi = np.diff(n,prepend=0)
    if kind == 'kick':
        y = np.sin(tau*(49*t+2.3*(1-np.exp(-t*60)))) * np.exp(-t*9)
        y += .18*hi*np.exp(-t*410)
    elif kind == 'rim':
        y = np.sin(tau*(180*t+.32*(1-np.exp(-t*150))))*np.exp(-t*22)
        y += n*.69*np.exp(-t*16)+.26*hi*np.exp(-np.maximum(0,t-.02)*30)*(t>.02)
    elif kind == 'hiss':
        y = np.convolve(n, np.ones(5)/2.3,'same') - np.convolve(n,np.ones(19)/8.5,'same')
        y *= (1-np.exp(-t*80))*np.exp(-t*8)
    else:
        y = hi*np.exp(-t*53)
    put(at, y*(1-np.exp(-t*1300)),amp,pan,.05 if kind=='kick' else .3)


# Bass note and upper voicing. The cadence changes on the second pass.
chords = [(38,[53,57,60,64]),(34,[53,57,62,65]),(41,[53,57,60,67]),(36,[52,55,62,64]),
          (31,[50,53,57,62]),(34,[50,53,57,60]),(38,[53,57,60,64]),(33,[52,55,61,64])]
melody = [
    [(0,74,1.2),(1.5,77,.38),(2,81,.8),(3.25,79,.38),(3.75,77,.2)],
    [(0,74,1.5),(2,72,.5),(2.75,69,1)],
    [(.5,69,.4),(1,72,.85),(2.25,77,.42),(3,79,.78)],
    [(0,76,1.65),(2,74,.7),(3,72,.45)],
    [(0,70,.9),(1,74,.4),(1.75,77,.65),(2.75,81,1)],
    [(.25,82,.4),(1,81,.6),(2,77,.8),(3.25,74,.42)],
    [(0,76,.46),(.75,77,.9),(2,74,1.4)],
    [(.25,69,.44),(1,73,.92),(2.5,76,.45),(3.25,73,.45)]]
for bar in range(48):
    at = bar*4
    idx = (bar if bar < 24 else bar-4)%8
    if 24 <= bar < 28:
        idx = [4,5,2,7][bar-24]
    if bar >= 44:
        idx = [5,7,0,0][bar-44]
    root, notes = chords[idx]
    if bar == 47:
        break
    quiet = bar<4 or 24<=bar<28 or bar>=44
    full = 12<=bar<24 or 28<=bar<44
    for j, m in enumerate(notes):
        if bar>=3 and bar<46:
            tone(at+.018*j,m,'pad',.042,[-.65,.3,-.2,.64][j],3.96)
        tone(at+.026*j,m,'key',.058 if full else .077,(j-1.5)*.33,2.7)
    if bar < 46:
        for j,n in enumerate([0,2,1,3,2,1]):
            if (bar+j)%7==2 or (quiet and j%2): continue
            b = [.5,1,1.54,2.5,3,3.54][j]
            tone(at+b,notes[n]+12,'key',.044 if full else .068,(-1)**j*.52,.53)
    if bar>=4:
        tone(at,root,'bass',.205 if full else .15,0,1.38 if full else 3.37)
    if full:
        for b,step,d in [(1.55,12,.33),(2.25,0,.65),(3.5,7,.32)]:
            tone(at+b,root+step,'bass',.128,0,d)
    if bar<46 and not bar in (24,25):
        for j,b in enumerate([0,.77,1.5,2.52,3.28]):
            if j==3 and bar%2: continue
            tone(at+b,[50,57,62,53,57][j],'wood',.09 if j%2==0 else .048,(j-2)*.25,.2)
    if not quiet:
        for b in ([0,1.5,2.25,3.5] if full and bar%2==0 else [0,1.75,2.5] if full else [0,2.5]):
            drum(at+b,'kick',.34 if b==0 else .24)
        for b in ([1,3] if full else [2]):
            drum(at+b+.018,'rim',.122 if full else .074,.08)
        for j in range(8):
            drum(at+.5*j+.033*(j%2),'hat',.022 if j%2 else .012,(-1)**j*.33)
        for b in ([.55,2.53,3.55] if bar%2 else [1.53,3.55]):
            drum(at+b,'hiss',.063,.36 if b>2 else -.36)
    if bar in (11,19,27,35,43):
        for j in range(6):
            tone(at+2.5+.25*j,50+j*2,'wood',.055+.014*j,-.55+j*.2,.15)
    if 4<=bar<44:
        for j,(b,m,d) in enumerate(melody[idx]):
            if quiet and j%2: continue
            if 20<=bar<24 or 36<=bar<44:
                tone(at+b,m-12,'lead',.135,0,d)
                if j%2==0: tone(at+b,m,'bell',.068,-.23,d)
                if j==0: tone(at+b+.53,m+12,'bell',.032,.5,d)
            else:
                tone(at+b,m,'bell',.115 if not quiet else .078,.14,d)
            if bar>=12 and j==0:
                tone(at+b+.75,m,'bell',.029,-.46,d)
    if bar>=44:
        for j,m in enumerate([[77,74,70],[76,73,69],[74,81,86]][bar-44]):
            tone(at+j*.75,m,'bell',.102-j*.018,j*.46-.46,1.66)

# Distant rolling thunder, band-limited, with a soft rain tail.
for at in (93, 172, 181.5):
    t=times(7)
    n=rng.normal(size=len(t))
    freqs=np.fft.rfftfreq(len(t),1/rate)
    y=np.fft.irfft(np.fft.rfft(n)*np.exp(-((freqs-69)/44)**2))
    env=(1-np.exp(-t*6))*np.exp(-t*.58)*(.72+.28*np.cos(6*t))
    put(at,env*y/np.std(y),.048 if at<170 else .126,.1,.66)
    put(at,n*env,.012,.55,.34)

# Stereo early reflections and diffuse tail, processed in overlapping blocks.
for side in (0,1):
    t=times(2.7)
    ir = rng.normal(size=len(t))*np.exp(-t*2.66)*np.minimum(1,t*14)
    ir = np.convolve(ir,np.ones(8)/8,'same')
    ir *= .40/np.sqrt(np.sum(ir*ir))
    ir[int(rate*beat*(.75+side*.25))]+=.22
    chunk = 131072
    spectrum = np.fft.rfft(ir,chunk*2)
    for i in range(0,length,chunk):
        z = np.fft.irfft(np.fft.rfft(send[i:i+chunk,1-side],chunk*2)*spectrum)
        end=min(length,i+len(z))
        mix[i:end,side]+=z[:end-i]
mix = np.tanh(mix*1.58)
mix *= .928 / np.max(np.abs(mix))
mix[-2*rate:]*=np.linspace(1,0,2*rate)[:,None]**2
enc = os.environ.get('FFMPEG','ffmpeg')
for target,args in [('assets/musica/Ultimo-siseo.mp3',['-c:a','libmp3lame','-b:a','224k']),
        ('src/main/resources/assets/hc5core/sounds/music/ultimo_siseo.ogg',['-af','pan=mono|c0=0.42*c0+0.42*c1','-c:a','libvorbis','-q:a','6'])]:
    Path(target).parent.mkdir(parents=True,exist_ok=True)
    subprocess.run([enc,'-loglevel','error','-y','-f','f32le','-ar',str(rate),'-ac','2','-i','-',
                    '-metadata','title=Último siseo','-metadata','artist=Hardcore Creepers',
                    '-metadata','album=The Bestiary Update',*args,target],input=mix.astype('<f4').tobytes(),check=True)
