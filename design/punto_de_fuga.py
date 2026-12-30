"""Punto de fuga · original score and synthesizer for Hardcore Creepers.
113 BPM, F# minor. Run from the repository root. NumPy + ffmpeg, no samples.
"""
import numpy as np
from pathlib import Path
import subprocess, os
from functools import lru_cache

R = 44100
B = 60 / 113
N = round((76*4*B + 1.75)*R)
tau = np.pi*2
rng = np.random.default_rng(510260)
drums, low, keys, line, fx = [np.zeros((N,2),np.float32) for _ in range(5)]
duck=np.ones(N,dtype=np.float32)
def time(d):
    return np.arange(round(d*R))/R

def clock(q):
    # Loose even sixteenths, straight eighths.
    return q/4 + (.029 if q%2==1 else 0)

def put(bus,q,sound,vol,pan=0,late=0):
    a=round((clock(q)*B+late)*R)
    b=min(N,a+len(sound))
    if b<=a: return
    bus[a:b,0]+=sound[:b-a]*(vol*np.sqrt(1-pan))
    bus[a:b,1]+=sound[:b-a]*(vol*np.sqrt(1+pan))

def noise(t,lo,hi):
    n=rng.normal(size=len(t))
    f=np.fft.rfftfreq(len(t),1/R)
    s=np.fft.irfft(np.fft.rfft(n)*(1-np.exp(-(f/lo)**4))*np.exp(-(f/hi)**4),len(t))
    return s/max(1e-5,s.std())

t=time(.62)
kick=(np.sin(tau*(49*t + 2.3*(1-np.exp(-50*t)) + .4*(1-np.exp(-380*t))))*
      np.exp(-t*8.9)+.26*noise(t,1700,9200)*np.exp(-390*t))
kick=np.tanh(kick*1.43)*np.minimum(1,t*2500)
def hit(q,vol=1):
    put(drums,q,kick,vol*.82)
    a=round(clock(q)*B*R)
    v=1-.67*np.exp(-np.maximum(t-.033,0)*14)
    duck[a:a+len(t)]=np.minimum(duck[a:a+len(t)],v)

@lru_cache(64)
def kit(name,i):
    t=time(.55)
    if name=='snap':
        z=.68*np.sin(tau*(184*t+.53*(1-np.exp(-100*t))))*np.exp(-t*22)
        z+=.36*noise(t,850,9500)*np.exp(-t*18)
        for d in [0,.009,.018,.024]:
            z+=.205*noise(t,600,3400)*np.exp(-np.maximum(0,t-d)*(25 if d>.02 else 250))*(t>d)
    if name=='rim':
        z=(np.sin(tau*618*t)+.76*np.sin(tau*1390*t))*np.exp(-t*61)+.26*noise(t,900,8000)*np.exp(-t*66)
    if name in ('hat','open','shake'):
        z=noise(t,5800+i*60,14800)*np.exp(-t*dict(hat=67,open=14,shake=31)[name])
        if name=='shake':z*=np.minimum(t*95,1)
    if name=='wood':
        z=(np.sin(tau*350*t)+np.sin(tau*674*t)*.55)*np.exp(-t*31)+.17*noise(t,300,3700)*np.exp(-t*55)
    if name=='hiss':
        z=noise(t,1600,6400)*np.exp(-t*7)*np.minimum(t*28,1)
    return z*np.minimum(t*1800,1)
def tap(k,q,v,p=0,delay=0):
    put(drums,q,kit(k,int(rng.integers(5))),v,p,delay+float(rng.uniform(-.0018,.0018)))

@lru_cache(480)
def note(k,n,len16,glide):
    d=len16*B/4
    t=time(d+dict(pad=1.14,glass=1.7,echo=.8).get(k,.28))
    f=440*2**((n-69)/12)
    p=tau*f*(t+glide*.042*(1-np.exp(-t/.042)))
    def env(a,r):return -np.expm1(-t/a)*np.exp(-np.maximum(t-d,0)/r)
    if k=='low':
        # A short reed transient over a clean, centered sub.
        y=.7*np.sin(p)+.32*np.sin(2*p+.95*np.exp(-t*16)*np.sin(2*p))
        y+=.21*np.sin(3*p)*np.exp(-t*7)
        y=np.tanh(1.43*y)*env(.003,.023)
    elif k=='growl':
        y=np.sin(p+(1.1+.97*np.cos(tau*2.2*t))*np.sin(2*p))+.56*np.sin(2*p)
        y=np.tanh(1.3*y)*env(.008,.035)
    elif k=='pluck':
        y=(np.sin(p+1.2*np.exp(-9*t)*np.sin(2*p))+.31*np.sin(2.002*p)+.12*np.sin(3*p))
        y*=env(.002,.083)*np.exp(-t*3.8)
    elif k=='piano':
        # Paired strings with a soft hammer and a short damper release.
        y=.63*np.sin(p)+.37*np.sin(1.0017*p)
        y+=.39*np.sin(2.001*p)*np.exp(-3*t)+.18*np.sin(3.006*p)*np.exp(-5*t)
        y+=.09*np.sin(5.024*p)*np.exp(-15*t)
        y*=env(.004,.105)*(.68*np.exp(-1.95*t)+.32*np.exp(-7*t))
    elif k=='flute':
        breath=np.minimum(t*4,1)
        phase=p+.22*breath*np.sin(tau*5.15*t)
        y=np.sin(phase)+.21*np.sin(2*phase+.3)+.085*np.sin(3*phase)
        y*=env(.026,.053)*(.92+.08*np.sin(tau*4.9*t))*np.exp(-.32*t)
    elif k=='brass':
        p+=.14*np.sin(tau*5.1*t)*np.minimum(t*6,1)
        y=.58*np.sin(p)+.48*np.sin(p*1.004)+.4*np.sin(2*p)*np.exp(-t*4)+.23*np.sin(3*p)
        y+=.14*np.sin(5*p)*np.exp(-t*6)
        y=np.tanh(y*1.54)*env(.01,.052)*(.66+.34*np.exp(-t*4))
    elif k=='pad':
        y=(np.sin(p*.996)+np.sin(p*1.005)+.56*np.sin(p*2.001)+.36*np.sin(3*p))*.52*env(.18,.24)
    elif k=='glass':
        y=sum(a*np.sin(m*p)*np.exp(-t*b) for a,m,b in ((1,1,1.66),(.51,2.002,3),(.19,3.001,4.2),(.16,4.19,5),(.13,7.8,12)))
        y*=env(.002,.38)
    elif k=='echo':
        y=(np.sin(p+.16*np.sin(tau*4*t))+.4*np.sin(2*p)+.12*np.sin(3.006*p))*env(.058,.15)
    elif k=='chop':
        # Short resonant vowel answer.
        y=np.sin(p+.8*np.sin(p*2))+np.sin(p*3)*.27+np.sin(5*p)*.27
        y*=env(.011,.05)*np.exp(-t*3)
    return y.astype(np.float32)

def play(k,q,n,d,v,pan=0,glide=0,bus=keys):
    put(bus,q,note(k,n,d,glide),v,pan)

roots=[30,30,38,37,30,33,35,37]
chords=[[57,61,64,68],[57,61,64,66],[54,57,61,64],[53,56,59,61],
        [57,61,64,68],[56,61,64,69],[54,57,61,62],[53,56,59,65]]
hook=[
    [(0,73,2.6),(3,76,.75),(5,78,2.3),(9,73,1),(11,69,1.4),(14,71,1)],
    [(0,73,1.4),(3,69,1),(6,66,3.6),(12,64,.8),(14,66,.8)],
    [(0,69,2.7),(4,73,.7),(5,76,1.1),(8,73,1.5),(11,69,2.2),(14,68,1)],
    [(1,68,1.5),(4,65,1.35),(7,61,3.7),(13,68,.65),(14,69,.66),(15,71,.7)],
    [(0,73,2.3),(3,76,.8),(5,78,2.5),(9,81,1.6),(12,80,1.1),(14,78,.82)],
    [(1,76,2.1),(4,73,1.55),(7,69,4.3),(13,73,1.35)],
    [(0,71,1.3),(3,69,1),(5,66,1.4),(8,62,1.43),(11,66,.87),(13,69,1.3)],
    [(0,68,2.3),(4,65,1),(6,68,1),(8,73,2.33),(12,71,.93),(14,68,1)]
]
# A melody below the fast glass arpeggios. Leave space at the end of
# each two-bar phrase for a piano answer, then pass the hook back up.
bridge=[
    [(0,61,5),(6,64,2.5),(9,66,6)],
    [(0,64,3.5),(4,61,6)],
    [(0,62,4),(5,64,1.8),(7,66,3),(11,69,4)],
    [(0,68,5),(6,65,4)],
    [(0,66,5),(6,69,2.5),(9,73,6)],
    [(0,71,3),(3,69,4),(8,68,2.8)],
    [(0,66,5),(6,62,2.2),(9,66,3),(12,69,3)],
    [(0,68,5),(6,65,4)]
]
answers={1:[(11,69),(13,68),(15,66)],3:[(11,61),(13,65),(15,68)],
         5:[(11,64),(13,61),(15,64)],7:[(10,68),(12,71),(14,73)]}

# First the falling glass figure, then the reply on the low reed.
for bar in range(76):
    q=bar*16
    i=(bar-4)%8
    if bar<4:i=[0,2,6,7][bar]
    if bar>=72:i=[0,2,3,0][bar-72]
    sub=roots[i]
    ns=chords[i]
    drop=12<=bar<28 or 52<=bar<68
    verse=4<=bar<12 or 28<=bar<36 or 44<=bar<52 or 68<=bar<72
    quiet=not drop and not verse
    stop=bar in (11,27,51,67,71)
    if bar in (0,4,12,28,36,44,52,68,72):
        t=time(3.1)
        put(fx,q,noise(t,3600,13800)*np.exp(-t*3.55)*np.minimum(t*900,1),.054)
        put(fx,q,noise(t,39,86)*np.exp(-t*2.1)*np.minimum(t*12,1),.069)
    if bar in (11,27,43,51,67,71):
        t=time(2.65*B)
        put(fx,q+2,noise(t,1700,6500)*(t/t[-1])**2,.076,.2)
        for x in [0,3,6,8,9,10]:
            tap('rim',q+x,.074+x*.008,.3-x*.07)
    if not stop:
        if quiet or bar%2==0 or bar>=44:
            for j,n in enumerate(ns):play('pad',q,n,13 if bar!=75 else 16,.057 if quiet else .032,(j-1.5)*.47)
        if verse or drop:
            for x in ([2,7,10,15] if i%2==0 else [2,6,11]):
                for j,n in enumerate(ns):
                    play('pluck',q+x,n,.9,.06,(j-1.5)*.48)
    if quiet:
        play('echo',q,sub+12,12,.17,0,bus=low)
        if 36<=bar<44:
            for j,k in enumerate([0,2,1,3,2,0,3,1]):
                play('glass',q+2*j,ns[k]+12,1.8,.064,(-1)**j*.48)
            for pos,n,d in bridge[i]:
                play('flute',q+pos,n,d,.163,.015,-.014,bus=line)
                if pos==0:play('piano',q,n-12,5,.096,-.2)
            for pos,n in answers.get(i,[]):
                play('piano',q+pos,n,1.8,.16,-.11,bus=line)
            if bar>=40:hit(q,.81);tap('snap',q+8,.23)
        elif bar==75:
            play('glass',q,78,9,.17)
            play('glass',q+3,85,8,.086,-.45)
            play('pluck',q,42,11,.22)
        else:
            for j,(pos,n,d) in enumerate(hook[i]):
                if j<3 or i==0:
                    play('glass',q+pos,n,d+1,.088,.28*(-1)**j,bus=line)
                if j<3 or bar<4 or bar==72:
                    play('piano',q+pos,n,d+.45,.153 if j<3 else .132,-.04,bus=line)
            if bar<4:
                for pos,n,d in bridge[i]:
                    play('flute',q+pos,n,d,.093,.08,-.012,bus=line)
            elif bar==74:
                play('piano',q+11,68,1.7,.117,bus=line)
                play('piano',q+13,73,2.4,.139,bus=line)
        if bar==3 or bar==43:tap('hiss',q+12,.094)
        continue

    # Two-bar swung break. Stops punctuate the end of each section.
    ks=([0,6,9,14],[0,3,7,10],[0,6,8,11],[0,3,9,14])[bar%4]
    if not drop:ks=[0,6,10] if bar%2==0 else [0,7,10,15]
    if stop:ks=[0,6]
    for x in ks:hit(q+x,1 if x==0 else .84)
    for x in ([4] if stop else [4,12]):
        tap('snap',q+x,.39 if drop else .32,0,.009)
        tap('rim',q+x,.084,.35,.019)
    for x in range(11 if stop else 16):
        if x%2==0:tap('open' if drop and x in (6,14) else 'hat',q+x,.055 if x%4 else .031,.2*(-1)**(x//2))
        elif (bar+x)%3==0 or bar>=52:tap('shake',q+x,.034,-.32)
    if not stop:
        if i%2:tap('snap',q+10,.069,-.38)
        else:tap('wood',q+3,.124,-.46);tap('wood',q+13,.082,.38)
        tap('hiss',q+7,.042,.26)
        if bar%4==3:
            for x in (13,14,15):tap('snap',q+x,.074+(x-13)*.071,.42-(x-13)*.32)
    # Separate bass arrangement, winding up into a short octave pop.
    for x,interval,d in ([(0,0,3.3),(5,0,1.3),(7,12,.68),(9,0,2.2),(13,7,1.5)]
                         if bar%2==0 else [(0,0,2.3),(3,12,1.46),(6,0,2.7),(10,7,1.44),(13,0,2.3)]):
        if stop and x>=9:break
        play('low',q+x,sub+interval,d,.48,0,.24 if x==0 else 0,bus=low)
        if bar>=52 and x in (0,9,13):
            play('growl',q+x,sub+12,d,.092,.09,bus=low)
    if stop:
        tap('hiss',q+12,.09,-.19)
        play('glass',q+14,80,1.25,.123,.37,bus=line)
        play('glass',q+15,81,.7,.096,-.37,bus=line)
    if drop:
        for j,(pos,n,d) in enumerate(hook[i]):
            if stop and pos>=9:continue
            if 20<=bar<28 and j%2:
                play('glass',q+pos,n+12,d,.064,.32,bus=line)
                play('flute',q+pos,n,d+.32,.12,.04,bus=line)
                play('chop',q+pos,n-12,d,.154,-.28,bus=line)
            else:
                play('brass',q+pos,n,d,.224,.03,-.117 if j==0 else .04,bus=line)
                if j%2==0:play('pluck',q+pos,n-12,d,.113,-.19,bus=line)
            if bar>=60 and j in (0,2,4):
                play('echo',q+pos,n+12,d,.075,.45,bus=line)
        if bar>=52 and not stop and i%2:
            for x,j in [(9,0),(11,2),(14,1)]:
                play('glass',q+x,ns[j]+12,1,.081,-.48,bus=line)
    elif 28<=bar<36 or bar>=68:
        for j,x in enumerate(([0,2,5,8,10,13,14] if not stop else [0,3,6])):
            n=ns[[1,0,2,3,1,2,3][j]]
            play('chop',q+x,n+12,1.25,.154,.12*(-1)**j,-.13,bus=line)
            if j in (0,2,4):play('piano',q+x,n,2.4,.127,-.04,bus=line)
            if j%3==0:play('glass',q+x,n+24,1.6,.056,-.35)
    else:
        for j,(pos,n,d) in enumerate(hook[i]):
            if stop and pos>=7:break
            accent=j%2==0 or i==0
            if bar<12:
                play('piano',q+pos,n,d+.42,.186 if accent else .162,-.035,bus=line)
                if accent:play('pluck',q+pos,n,d+.25,.086,.15,bus=line)
                if d>2:play('flute',q+pos,n-12,d+.4,.107,.05,-.012,bus=line)
            else:
                play('flute',q+pos,n,d+.33,.193 if accent else .155,.02,-.017,bus=line)
                play('piano',q+pos,n-12,d+.48,.14 if accent else .104,-.16,bus=line)
                if bar>=48 and accent:play('glass',q+pos,n+12,d,.045,-.38,bus=line)

# Alternating cross delays and a short, filtered stereo room.
for j,gain in [(1,.218),(2,.116),(3,.054)]:
    samples=round(j*.75*B*R)
    fx[samples:]+=line[:-samples,::-1 if j%2 else 1]*gain
room=line*.34+keys*.31+drums*.09
for ch in (0,1):
    t=time(1.72)
    ir=noise(t,290,5700)*np.exp(-t*3.3)*np.minimum(1,t*17)
    ir*=.59/np.linalg.norm(ir)
    k=131072
    spec=np.fft.rfft(ir,k*2)
    for a in range(0,N,k):
        result=np.fft.irfft(np.fft.rfft(room[a:a+k,1-ch],k*2)*spec)
        b=min(a+2*k,N)
        fx[a:b,ch]+=result[:b-a]
del room
low*=duck[:,None]
keys*=.44+.56*duck[:,None]
fx*=.65+.35*duck[:,None]
mix=drums+low+keys+line+fx
master=np.tanh(mix*1.1)
master*=.806/np.max(np.abs(master))
master[:120]*=np.linspace(0,1,120)[:,None]
master[-R*3:]*=np.linspace(1,0,R*3)[:,None]**2
ff=os.environ.get('FFMPEG','ffmpeg')
def render(sig,path,mp3=False):
    path=Path(path)
    path.parent.mkdir(exist_ok=True,parents=True)
    fmt=['-c:a','libmp3lame','-b:a','256k'] if mp3 else ['-c:a','pcm_s24le','-ar','48000']
    subprocess.run([ff,'-v','error','-y','-f','f32le','-ar',str(R),'-ac','2','-i','-',
                    '-metadata','title=Punto de fuga','-metadata','artist=Hardcore Creepers',*fmt,str(path)],
                   input=sig.astype('<f4').tobytes(),check=True)
render(master,'build/muestras/Punto-de-fuga.mp3',True)
render(master,'release-local/Punto-de-fuga.wav')
for name,sig in [('01-Bateria',drums),('02-Bajo',low),('03-Armonia',keys),('04-Melodia',line),('05-Efectos',fx)]:
    render(sig*.42,'release-local/Punto-de-fuga-pistas/'+name+'.wav')
print(N/R, np.max(abs(master)),np.sqrt(np.mean(master**2)))
