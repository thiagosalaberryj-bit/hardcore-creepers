"""Generate the three positional cues from scratch. Requires numpy and ffmpeg."""
import os
import subprocess
from pathlib import Path
import numpy as np

rate = 48000
rng = np.random.default_rng(4321)
root = Path('src/main/resources/assets/hc5core/sounds/singularity')
root.mkdir(exist_ok=True, parents=True)

def noise(t, low, high):
    freq = np.fft.rfftfreq(len(t), 1/rate)
    shape = (1-np.exp(-(freq/low)**2)) * np.exp(-(freq/high)**2)
    x = np.fft.irfft(np.fft.rfft(rng.normal(size=len(t))) * shape, n=len(t))
    return x/x.std()

def tone(freq):
    return np.sin(np.cumsum(freq)*2*np.pi/rate)

def export(name, t, signal, peak):
    signal *= np.minimum(1,t*500)*np.clip((t[-1]-t)*12,0,1)
    wave = np.tanh(signal)
    wave *= peak / np.max(np.abs(wave))
    subprocess.run([os.environ.get('FFMPEG','ffmpeg'),'-v','error','-y','-f','f32le',
        '-ar',str(rate),'-ac','1','-i','-','-c:a','libvorbis','-q:a','6',str(root/(name+'.ogg'))],
        input=wave.astype('<f4').tobytes(),check=True)

t = np.arange(int(.79*rate))/rate
freq = 82+128*np.exp(-24*t)+13*t
beat = (tone(freq)+.36*tone(2*freq)+.18*tone(3*freq))*np.exp(-6*t)
air = noise(t,440,2100)*.12*np.exp(-((t-.16)/.14)**2)
bell = (.23*tone(3.01*freq)+.12*tone(4.49*freq))*np.exp(-3*t)
export('pulse', t, beat+air+bell, .56)

# Follow the 13/20/5 tick opening, hold and compression. Keep the original final sweep.
duration = 38/20
t = np.arange(int(duration*rate))/rate
u = np.interp(t, [0, .65, 1.65, duration], [0, .45, .95/1.2, 1])
ramp = np.clip((duration-.05-t)*22,0,1)*np.minimum(t*9,1)
freq = 49+28*u+360*u**6
vortex = sum(tone(freq*h)/h for h in (1,2.01,3,4.02,6))*.47
vortex += .19*tone(150*(1-u)+41)+.11*tone(391+820*u**5)
vortex += (.06+.41*u**3)*noise(t,210,3500)*(.75+.25*tone(6+19*u**3))
export('collapse',t,(.38+.72*u)*vortex*ramp, .81)

t = np.arange(int(3.65*rate))/rate
sub = 39+98*np.exp(-14*t)+19*np.exp(-2*t)
boom = (tone(sub)+.46*tone(sub*2.013)+.23*tone(sub*3))*np.exp(-2.9*t)
crack = noise(t,800,7500)*.51*np.exp(-30*t)+noise(t,95,960)*.59*np.exp(-5*t)
tail = noise(t,36,164)*(.22+.13*tone(5+2*t))*np.exp(-1.52*t)
halo = sum(tone(h+1.8*np.sin(6*t)) for h in (146.83,220,293.66,440.7))*.095
tail += (halo+.06*noise(t,650,2400))*(1-np.exp(-6*t))*np.exp(-1.07*t)
for d in (.105,.182,.335,.56,.88):
    n = int(rate*d)
    tail[n:] += crack[:-n]*.34*np.exp(-3*d)
export('impact',t,boom+crack+tail,.9)
