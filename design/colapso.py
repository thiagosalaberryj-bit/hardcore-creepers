"""Archived synth sketches for El Colapso and Después del trueno. NumPy + ffmpeg.
From repo root: python design/colapso.py [event|disc] [first phrase] [number of phrases].
The event uses eight bars plus a two-bar answer at 160 BPM. The disc uses eight bars at 96 BPM. Timing is in sixteenths, pitches are MIDI numbers.
"""
from functools import lru_cache
from pathlib import Path
import os, subprocess, sys
import numpy as np

R=44100
TAU=np.pi*2
ff=os.getenv("FFMPEG","ffmpeg")
out=Path("build/borradores/colapso")
out.mkdir(exist_ok=True,parents=True)
assets=out
sin=np.sin
exp=np.exp
def axis(seconds):
    return np.arange(round(seconds*R),dtype=np.float32)/R

def noise(t,lo,hi):
    f=np.fft.rfftfreq(len(t),1/R)
    n=np.fft.irfft(np.fft.rfft(rng.normal(size=len(t)))*np.exp(-(f/hi)**4)*(1-np.exp(-(f/lo)**4)),n=len(t))
    return (n/(n.std()+1e-9)).astype('f')

def env(t,a,d,r):
    return np.minimum(1,t/a)*exp(-np.maximum(0,t-a-d)/r)*np.minimum(1,(t[-1]-t)*70)

@lru_cache(80)
def kit(name,v):
    t=axis(2.6 if name in ('crash','doom','splash') else .75)
    if name=='kick':
        f=52 if disc else 46
        h=TAU*(f*t+2.1*(1-exp(-42*t))+.45*(1-exp(-290*t)))
        k=sin(h)*exp(-t*(11 if disc else 8.8))+.22*noise(t,900,6200)*exp(-260*t)
        k=np.tanh(k*1.7)*exp(-t*2)
    elif name in ('snare','rim','clap'):
        f=[182,210,190,184][v]+(49 if disc else 0)
        h=TAU*(f*t+.6*(1-exp(-119*t)))
        k=(sin(h)+.39*sin(h*1.56))*exp(-t*(28 if disc else 21))
        if name=='rim': k=.63*(sin(h*1.95)+sin(h*3.17))*exp(-t*67)
        if name=='clap':k*=.18
        k+=.48*noise(t,1000,8800)*exp(-t*19)
        for u in [0,.007,.016,.024]:
            k+=.41*noise(t,680,3600)*exp(-np.maximum(t-u,0)*(28 if u>.02 else 280))*(t>=u)
        k=np.tanh(k*1.18)
    elif name=='tom':
        h=TAU*((77+21*v)*t+1.2*(1-exp(-45*t)))
        k=(sin(h)+.25*sin(h*1.54)+.16*noise(t,700,5900)*exp(-t*42))*exp(-t*10)
    elif name=='doom':
        k=np.tanh(1.5*sin(TAU*(43*t+3*(1-exp(-12*t))))+.9*noise(t,43,170))*exp(-t*2.8)
        k+=.15*noise(t,260,3400)*exp(-t*2.15)
    elif name=='wood':
        k=(sin(TAU*t*(495+v*55))+.63*sin(TAU*t*(1179+v*79))+.25*noise(t,1100,3600))*exp(-76*t)
    else:
        speed={'hat':69,'open':12,'shaker':29,'crash':2.3,'splash':4.8}[name]
        k=(noise(t,5700-200*v,14500)+.32*noise(t,2300,6600))*exp(-speed*t)
        if name=='shaker':k*=np.minimum(1,t*86)
        if name=='crash':k+=.45*noise(t,680,3800)*exp(-4*t)
    return k*env(t,.00045,t[-1],1)

@lru_cache(500)
def tone(key,n,steps,slide=0,shade=0):
    f=440*2**((n-69)/12)
    length=steps*S
    tail={'pad':2,'bell':1.9,'felt':1.3,'ep':1.25,'string':.82,'glass':1.55}.get(key,.3)
    t=axis(length+tail)
    phase=f*t
    if slide: phase+=f*(2**(slide/12)-1)*.04*(1-exp(-t/.04))
    h=TAU*phase
    if key in ('sub','growl','pluckbass','reese'):
        if key=='pluckbass':
            y=sin(h+.9*exp(-10*t)*sin(2*h))+.34*sin(2*h+.8*exp(-17*t)*sin(h))+.15*sin(3*h)
            return np.tanh(y*1.22)*exp(-1.15*t)*env(t,.003,length-.025,.042)
        a=sin(h)+.23*sin(h*2)
        if key=='sub':return np.tanh(1.5*a)*env(t,.004,length-.025,.032)
        wob=.5+.5*sin(TAU*t/(S*(4 if shade else 8))-1.3)
        bright=.9*exp(-t*15)+.72*wob+.1
        if key=='reese':
            synth=sin(h*2+.99*bright*sin(3*h))+sin(h*2.015+.65*bright*sin(2*h))
            grit=.52*np.tanh(synth*1.8)+.14*sin(h*4.02)
        else:
            form=h*2+bright*(2.2*sin(h*2)+1.56*sin(h*3))
            grit=np.tanh(2*sin(form)+.59*sin(h*5+sin(h*2)))*.83
        return (.83*np.tanh(a*1.43)+(.28+.24*shade)*grit)*env(t,.004,length-.022,.032)
    if key in ('ep','bell','glass','felt','string'):
        if key=='ep':
            y=sin(h+(1.4+.3*shade)*exp(-4.9*t)*sin(h*2.005))
            y+=.21*sin(h*1.003)+.24*sin(h*2.003)*exp(-t*2.4)+.08*sin(h*6.98)*exp(-t*13)
            return np.tanh(y*1.06)*exp(-1.42*t)*env(t,.004,length,.19)
        if key=='felt':
            y=.57*sin(h)+.32*sin(h*1.002)+.38*sin(h*2.001)*exp(-1.3*t)+.18*sin(h*3.005)*exp(-2.7*t)
            y+=.13*sin(h*4.011)*exp(-5*t)+.032*noise(t,350,1900)*exp(-28*t)
            return y*exp(-1.22*t)*env(t,.009,length,.18)
        if key=='string':
            y=sum(sin(h*i*(1+.00008*i*i))*(sin(1.03*i)/i)*exp(-t*(1.7+1.44*i)) for i in range(1,9))
            y+=.09*noise(t,760,4400)*exp(-110*t)
            return np.tanh(1.7*y)*env(t,.002,length,.084)
        y=sin(h+(.66 if key=='glass' else 1.62)*exp(-8*t)*sin(h*3.007))
        y+=.19*sin(h*2.008)*exp(-2*t)+.14*sin(h*4.22)*exp(-6*t)+.09*sin(h*6.89)*exp(-9*t)
        return y*exp(-t*(2.8 if key=='glass' else 1.63))*env(t,.004,length,.35)
    if key=='pad':
        y=0
        for i,detune in enumerate((-.005,0,.004)):
            x=h*(1+detune)+.32*sin(t*(2.3+i)+n+i)
            y+=sin(x)+.35*sin(x*2)+.21*sin(x*3)+.12*sin(x*5)
        return y*.38*env(t,.24,length-.28,.45)
    if key=='stab':
        # Steel short brass
        y=sin(h+1.6*sin(h)*exp(-t*7))+.52*sin(h*2.005+.8*sin(h*3)*exp(-t*11))
        return np.tanh(y*2.25)*env(t,.016,length-.03,.055)*exp(-t*2)
    if key=='aurora':
        # Two detuned pulse waves swept through a narrow, moving resonant band.
        # The upper partials spread apart as the pitch bends into the note.
        y=0
        v=h+.19*sin(t*34)
        peak=2.1+4.9*exp(-12*t)+.92*sin(TAU*t*.96)
        for i in range(1,10):
            level=.51/i+.43*exp(-.6*(peak-i)**2)
            y+=level*(sin(i*v*1.007)+sin(i*v*.992+i*.6))
        return np.tanh(y*1.25)*env(t,.006,length-.02,.036)
    if key=='coil':
        # Resonant electric pluck with a short downward chirp and a detuned tail.
        k=h+.74*(1-exp(-t*95))
        mod=sin(2*k+.41*sin(k*3))*exp(-t*14)
        y=sin(k+2.6*mod)+.44*sin(2.01*k+mod)+.22*sin(k*3.995)
        return np.tanh(1.45*y)*exp(-5*t)*env(t,.0016,length,.036)
    if key=='flux':
        # Gated mid bass. The sweep reverses on the second half of a response.
        a=.5+.5*sin(TAU*t/(S*4)-1.38+shade*3.14)
        phase=h*2+(.5+a*2.6)*sin(2*h+.81*sin(3*h))
        x=sin(phase)+.59*sin(phase*1.011)+.29*sin(5*h)
        return np.tanh(1.44*x)*(.55+.45*a)*env(t,.005,length-.022,.026)
    if key=='ion':
        w=h+.21*sin(31*t)*np.minimum(1,t*6)
        z=sin(w+.74*sin(w*2))+.42*sin(2.01*w)+.34*sin(3.99*w)
        return np.tanh(1.44*z)*env(t,.005,length-.022,.045)
    if key=='arp':
        return sin(h+2.2*exp(-t*17)*sin(h*2))*(.66+.34*exp(-12*t))*exp(-5*t)*env(t,.003,length,.06)
    # Breath, delayed vibrato and five independent oscillators on the hook.
    h=h+.26*sin(34*t)*np.minimum(1,t*3.8)
    if key=='reed':
        y=sin(h+.42*sin(h*2))+.33*sin(2.005*h)+.21*sin(3*h+.72*exp(-34*t))+.11*sin(h*4)
        return np.tanh(y*1.4)*env(t,.043,length-.04,.086)
    y=0
    for i,d in enumerate((-.009,-.003,0,.004,.008)):
        u=h*(1+d)+i*.37
        y+=sin(u)+.45*sin(2*u)+.33*sin(3*u)+.23*sin(4*u)+.15*sin(5*u)+.1*sin(7*u)
    return (np.tanh(y*.36)+.34*sin(h))*env(t,.013,length-.026,.062)
# Bass and four-note upper structures. The last chord in each cadence changes its pull.
voicings={
 'f':(29,[53,60,63,68]),'F':(29,[56,60,65,72]),'9':(29,[60,63,67,68]),
 'd':(37,[53,56,60,63]),'D':(37,[56,60,65,68]),'e':(39,[55,58,63,65]),
 'E':(39,[55,62,67,70]),'c':(36,[55,58,60,63]),'C':(36,[52,58,60,67]),
 'a':(32,[51,55,60,63]),'A':(32,[55,60,63,70]),'b':(34,[53,56,61,65]),
 'B':(34,[56,61,65,72]),'g':(30,[54,58,61,65]),'G':(31,[53,58,61,65]),
 's':(36,[53,58,60,67]),'p':(39,[56,60,63,67]),'h':(32,[56,60,65,70])
}
# Four-bar call and response. Each tuple holds onset, pitch and gate length.
themes=[
 [(0,65,4),(6,72,2),(9,68,6),(16,67,3),(20,65,2),(23,63,3),(27,60,5),
  (34,65,3),(38,72,2),(41,68,4),(46,75,4),(52,72,3),(56,70,2),(59,67,4)],
 [(0,77,5),(6,75,2),(9,72,4),(14,68,3),(19,70,4),(25,67,3),(30,68,5),
  (36,72,2),(39,75,5),(46,77,3),(51,75,3),(55,72,3),(60,70,4)],
 [(2,72,3),(6,68,2),(8,65,4),(15,72,2),(18,68,2),(22,65,3),(26,63,2),(28,60,4),
  (32,61,6),(40,65,3),(44,68,3),(48,67,6),(57,60,2),(60,63,3)],
 [(0,68,7),(10,72,3),(14,77,8),(24,75,3),(28,72,3),(32,70,3),(38,68,2),
  (41,65,6),(48,63,5),(54,60,3),(58,61,2),(60,63,4)],
 [(0,65,3),(6,72,2),(9,68,9),(22,67,3),(26,63,5),(36,60,4),(42,65,8),(55,63,6)],
 [(0,72,2),(3,77,3),(8,80,3),(12,79,2),(14,75,6),(22,72,3),(27,70,5),
  (34,68,3),(37,72,3),(42,77,3),(46,75,4),(53,70,3),(57,72,6)]
]
# 40 phrases x 15 s. Groove / harmony / melodic voice / phrase / intensity
event=[
 ('void','ffffddsc','bell',4,1), ('break','ffddaaee','ion',0,3),
 ('run','ffddaaee','ion',0,3),('break','fdecfdbe','stab',2,3),
 ('run','ffddaaee','arp',0,3),('build','bbddssCC','bell',4,3),
 ('drive','FdaeFdae','saw',0,4),('drive','FdaeFbde','saw',1,4),
 ('break','ffegffec','ion',2,4),('half','ffddbbsc','reed',2,3),
 ('pulse','ddffaacc','glass',3,2),('run','dfeafdec','ion',0,3),
 ('break','ffddaaee','stab',0,4),('build','bbddggCC','arp',1,4),
 ('heavy','ffegffec','ion',5,5),('heavy','ffddaaee','saw',2,5),
 ('drive','FdaeFdae','saw',1,5),('half','ffddbbsc','bell',4,2),
 ('air','DDAAbbcc','felt',3,1),('void','99ddaaee','glass',4,1),
 ('pulse','ddffaacc','felt',3,2),('half','ffddaaee','reed',0,3),
 ('break','fdecfdbe','arp',2,3),('run','ffddbbcc','ion',1,4),
 ('drive','FdaeFdae','saw',3,4),('drive','FdaeFbde','saw',5,5),
 ('heavy','ddbbffeg','reed',2,5),('break','ffddaaee','stab',1,4),
 ('air','bb99ddcc','felt',2,2),('build','bbddssCC','bell',4,3),
 ('run','ffdfgecc','none',1,4),('heavy','ffegffec','stab',0,5),
 ('break','ffddaaee','saw',2,4),('build','bbddggCC','arp',3,5),
 ('drive','dA9edA9e','saw',0,5),('drive','FdaeFbde','saw',5,5),
 ('heavy','ffddaaee','saw',1,5),('run','ddaaFFee','saw',3,5),
 ('half','ffddbbsc','bell',0,3),('air','ddpp99FF','felt',4,1)]
album=[
 ('air','99ddAAee','ep',4,1),('swing','9DAe9Bcs','string',0,2),
 ('soul','dA9edABc','reed',3,3),('soul','9Dae9Bcs','glass',2,3),
 ('air','B9dABGsc','felt',1,1),('swing','dA9edABc','reed',0,3),
 ('soul','D9AeDhBe','reed',5,4),('tail','dA9ebpAA','string',4,1)]

def put(bus,q,s,v,pan=0,late=0):
    swing=.135 if disc and q%2==1 else 0
    a=round(((q+swing)*S+late)*R)
    b=min(N,a+len(s))
    if a>=b:return
    bus[a:b,0]+=v*np.sqrt(1-pan)*s[:b-a]
    bus[a:b,1]+=v*np.sqrt(1+pan)*s[:b-a]

def hit(k,q,v,p=0):
    put(drums,q,kit(k,int(rng.integers(4))),v,p,float(rng.uniform(0,.004)))
    if k=='kick':
        start=round(q*S*R)
        duck[start:start+len(pump)]=np.minimum(duck[start:start+len(pump)],pump)

def play(k,n,q,d,v,p=0,slide=0,shade=0,late=0):
    s=tone(k,n,d,slide,shade)
    bus=low if k in ('sub','growl','pluckbass','reese') else keys if k in ('pad','stab','ep') else lead
    put(bus,q,s,v,p,late)

def wash(q,d,up,vol):
    t=axis(d*S)
    a=t/t[-1] if up else 1-t/t[-1]
    for p in [-.8,.8]:
        x=noise(t,320,1600)+a**3*noise(t,2200,10500)
        if up:x+=sin(TAU*104*d*S*(2**(2*t/(d*S))-1))*a**3*.55
        put(keys,q,x*a**2*env(t,.02,t[-1],1),vol,p)

def rhythm(mode,m,q,part,lvl,last):
    # Stops and pickups before the next section.
    if mode in ('air','void','tail'):
        if mode=='void' and m>3:hit('kick',q,.35)
        if mode=='tail' and m<4:hit('rim',q+8,.23)
        return
    kicks={
      'drive':[[0,4,8,12],[0,4,8,12,15]],'pulse':[[0,10],[0,7,10]],
      'run':[[0,3,6,10,14],[0,3,7,10,13]],'heavy':[[0,3,6,11],[0,6,10,14]],
      'break':[[0,6,10],[0,3,7,10]],'half':[[0,6,11],[0,3,6,10,14]],
      'build':[[0,4,8,12],[0,6,10,12]],'soul':[[0,6,10,15],[0,3,7,10,14]],
      'swing':[[0,7,10],[0,3,6,11]]}[mode][int(m%4==3 or (m+part)%5==2)]
    stop=16
    if m==7 and (last or mode=='build'):stop=10 if mode=='build' else 13
    if mode=='build' and m==7: kicks=[0]
    for i in kicks:
        if i<stop:hit('kick',q+i,(.69 if disc else .84)*(.73 if i%4==3 else 1))
    back=[8] if mode in ('heavy','half','pulse') else [4,12]
    for i in back:
        if i>=stop:continue
        hit('rim' if mode in ('swing','pulse') else 'snare',q+i,.39 if disc else .63)
        if lvl>=3:hit('clap',q+i+.08,.22,-.25)
    if mode=='build':
        for i in range(0,stop,4 if m<3 else 2 if m<6 else 1):
            hit('snare',q+i,.09+.32*(m*16+i)/128,.21*sin(i))
    if m%2==1:hit('snare',q+2.95,.09,.26)
    if m%4==2:hit('rim',q+9,.14,-.27)
    for i in range(stop):
        if i%2==0 or (lvl>=3 and (i%4==3 or mode=='run')) or disc:
            openhat=i%4==2 and (mode=='drive' or (i+2*m)%8==0 and lvl>=3)
            v=.12 if openhat else .075 if i%4==2 else .046 if not i%2 else .026
            hit('open' if openhat else 'shaker' if disc or i%2 else 'hat',q+i,v*rng.uniform(.7,1.2),rng.uniform(-.6,.6))
    if disc or mode=='break' and part%2:
        for i in ([3,7,13] if m%2==0 else [2,11,14]):
            hit('wood',q+i,.078,(i%2-.5)*1.14)
    if m in (3,7) and mode not in ('build','pulse'):
        for i in ([13,14,15.5] if m==3 else [11,12.5,13,14,15]):
            if i<stop:hit('rim' if disc else 'tom' if i%2 else 'snare',q+i,.16 if disc else .23,.36*sin(i))
    if m==0 and lvl>2:hit('crash',q,.098,-.27)

def bass(mode,q,n,next_n,m,part,lvl):
    if mode in ('air','void','tail'):
        if mode=='tail' and m>5:return
        if m%2==0 or disc:play('pluckbass' if disc else 'sub',n,q,13,.29 if disc else .21)
        return
    if mode in ('swing','soul'):
        for i,k,d in [(0,n,5),(6,n+12,1),(7,n+7,2),(10,n,3),(14,next_n-1,2)]:
            if i==7 and m%2:continue
            play('pluckbass',k,q+i,d,.48 if i==0 else .37,slide=-2 if i==10 else 0)
        return
    if mode=='build' and m>=6:return
    if mode=='drive':
        pattern=[(0,0,3),(3,12,1),(5,0,2),(7,0,1),(8,0,3),(11,7,1),(13,0,3)]
    elif mode=='heavy':
        pattern=[(0,0,5),(6,0,2),(9,12,1),(10,0,3),(14,0,2)] if m%2==0 else [(0,0,2),(3,0,4),(9,0,2),(11,12,2),(14,0,1)]
    elif mode=='run':
        pattern=[(i,12 if i in (7,11) else 0,1.8 if i%4!=2 else .95) for i in [0,2,3,5,7,9,11,13,15]]
    else:
        pattern=[(0,0,5),(6,0,2),(10,0,4)] if m%2==0 else [(0,0,3),(3,7,2),(6,0,5),(13,12,2)]
    for i,k,d in pattern:
        if m==7 and i>11:continue
        voice='growl' if mode=='heavy' or mode=='break' and i==6 else 'sub' if mode in ('pulse','half') else 'reese'
        if mode=="drive" and part in (7,25,35) and i==11:k=12
        play(voice,n+k,q+i,d,.466 if not k else .32,slide=7 if i==0 and m%4==0 else 0,shade=int(lvl>3))
def harmony(mode,m,q,notes,lvl,part):
    if mode in ('void','air','tail','half','build','drive','pulse','soul'):
        for i,n in enumerate(notes):
            if mode=='void' and m%2:continue
            play('pad',n-12 if part==0 else n,q,28 if mode=='void' else 16,
                 .066 if disc else .093 if lvl<3 else .068,(-.71,.39,-.23,.72)[i])
    if disc:
        when=[(0,6),(7,2),(11,3)] if mode in ('soul','swing') else [(0,12)]
        for start,d in when:
            for i,n in enumerate(notes):
                play('ep',n,q+start,d,.151 if start==0 else .089,(-.42,.32,-.14,.46)[i],shade=m%2,late=.011*i)
        if mode in ('swing','soul'):
            for j in [2,5,9,14]:
                for n in notes[1:]:play('string',n,q+j,1,.046,-.48,late=rng.uniform(.003,.018))
    elif mode in ('drive','run','break','heavy'):
        for j in ([2,6,10,14] if mode=='drive' else [3,6,11] if m%2==0 else [2,7,13]):
            if j>10 and m==7:continue
            for i,n in enumerate(notes[:3]):
                play('stab',n-12 if mode=='heavy' else n,q+j,1.36,.114 if mode=='drive' else .082,(i-1)*.49)
    if mode in ('void','air','tail','pulse','build','run','soul','break','drive'):
        order=[0,1,2,3,1,2,3,2] if m%4<2 else [3,2,0,1,2,1,3,1]
        interval=1 if mode in ('run','build') and m>=4 else 4 if mode in ('void','air','tail') else 2
        for i in range(0,16,interval):
            if (m==7 and i>9) or (part==0 and m<2) or mode=='tail' and m>=6:continue
            n=notes[order[(i//interval+part)%8]]
            play('string' if disc else 'arp',n+12,q+i,2,.064 if disc else .048 if mode=='drive' else .063,.58*sin(i+part))
    if not disc and mode in ('void','heavy','half') and m%2==0:
        for n in (notes[0]-12,notes[1]-12):
            play('stab',n,q,5,.16,slide=-5)
    if mode=='heavy' and m%2:
        for i in (1,4,12):
            play('stab',notes[0]-12,q+i,.85,.2,.38,slide=-2)

def melody(voice,theme,part,prog,mode):
    if voice=='none':return
    for half in range(2):
        alt=theme
        if half:
            alt=[1,3,0,4,2,1][theme] if part%3!=1 else theme
        prev=None
        for j,(start,n,d) in enumerate(themes[alt]):
            q=start+half*64
            if part==0 and not disc and (q<64 or q>103):continue
            if mode in ('build','heavy') and q>111:continue
            if disc and part==7 and q>=96:continue
            if not disc and part==39 and q>=100:continue
            if half and q>=116:n=65 if theme!=1 else 72
            if prog[int(q/16)] in 'Cg' and n%12 in (3,8,7):n=64 if n<70 else 76
            if not disc and (voice in ('bell','arp','glass') or mode=='heavy'):n-=12
            if voice=='stab':n-=12
            if disc and part in (0,3,6) and n>=77:n-=12
            gain={'bell':.23,'string':.33,'reed':.256,'glass':.228,'ep':.26,'felt':.285,
                  'arp':.25,'ion':.225,'saw':.314,'stab':.215}[voice]
            v=gain*rng.uniform(.87,1.06)
            slide=prev-n if prev and j%4==1 and voice in ('saw','reed') else 0
            play(voice,n,q,d,v,.03,slide=slide)
            if voice=='saw' and mode in ('drive','heavy','run'):
                play('aurora',n,q,d,.195 if part>=24 else .149,-.31,slide=slide or (5 if j==0 else 0))
                if half or part>=34:
                    play('aurora',n+12 if n<72 else n,q,d,.101,.52,late=.017)
            if voice in ('saw','ion') and j in (0,2,5,8,11):
                play('ion',n+12 if n<68 else n,q,d*.75,.097,.48,late=.013)
            if voice=='saw':
                play('saw',n-12,q,d,.117,-.24,slide=slide,late=.008)
                if half and part>=24:
                    chord=voicings[prog[q//16]][1]
                    k=min([a+12*b for a in chord for b in (0,1,2)],key=lambda a:abs(a-(n+4)))
                    play('reed',k,q,d,.11,.48,late=.019)
            if voice in ('bell','felt','ep') or disc and j%3==0:
                play('glass',n+12,q,2,.071,-.53,late=.022)
            if half and j%4==1 and mode not in ('build','void','heavy'):
                play('glass' if disc else 'arp',n-12,q+3,1.5,.105,.59)
            prev=n
    if (disc and part==7) or (not disc and part==39):
        for i,n in enumerate([65,72,68,65]):
            q=(100 if disc else 132)+i*4
            play('felt',n,q,6,.26,i*.22-.28)
            play('glass',n+12,q,4,.088,-.21)

def reverb(x,ir):
    # Two short diffuse rooms, preserving spill into the following phrase.
    y=np.empty_like(x)
    size=1<<int(len(x)+len(ir)).bit_length()
    for c in range(2):
        y[:,c]=np.fft.irfft(np.fft.rfft(x[:,c],size)*np.fft.rfft(ir[:,c],size),size)[:len(x)]
    return y

def gravity(part,mode,lvl,prog):
    # Low brass swells built out of detuned, filtered harmonics. Each phrase
    # has its own filter contour and release, keeping the telegraphs exposed.
    for m in range(0,8,2):
        root,notes=voicings[prog[m]]
        length=16 if prog[m]!=prog[m+1] else 32
        if mode=='air' or part==39:continue
        t=axis(S*length+.64)
        gain=.072 if mode in ('void','pulse') else .103 if mode in ('drive','half') else .135
        if m%4==2 and mode=='break':gain*=.38
        for s in (-1,1):
            f=440*2**((root+12-69+s*.095)/12)
            bend=.012 if part%3 else .025
            x=TAU*f*(t+bend*(1-exp(-t*16)))
            bright=.22+.78*exp(-3*t)+.23*sin(t*TAU/(S*length)+part)
            wave=sin(x)+.61*sin(2*x)+.39*sin(3*x)+.19*sin(4*x)
            wave+=bright*(sin(5*x)*.41+.25*sin(7*x)+.15*sin(9.003*x))
            wave=np.tanh(wave*2)*env(t,.065,length*S-.2,.115)
            put(keys,m*16,wave,gain,.68*s)
    # Breath of the rift, glass shrapnel and a reversed transient.
    if part%2==0 and mode!='air':
        t=axis(8*S)
        for j in range(7):
            v=noise(t,1800+j*70,4500+j*550)*exp(-t*14)
            put(keys,120+j,v[::-1]*(.015+.004*j),1,.8*sin(part+j))
    if mode in ('heavy','drive','run','break','build'):
        for j in range(8):
            if mode=='build' and j>5:break
            q=j*16
            if (part+j)%3: hit('open',q+2,.071,-.39)
            if part>22 and j%2==0:
                for a in (6,10,13,14.5):
                    hit('hat',q+a,.077,.47)
            if mode=='heavy' and j%2:
                for a in (3,4,6,10.5,11,12):
                    hit('rim',q+a,.16 if a%2 else .08,.35)
            if mode in ('drive','heavy') and part>=24:
                # Answer the lead, allowing the final four bars to open up.
                chord=voicings[prog[j]][1]
                for i in (0,3,6,8,11,14):
                    n=chord[(i+j*2)%4]
                    play('arp',n+12,q+i,1.4,.088,.7*sin(i+part))
            if mode=='heavy' and part in (26,36):
                hit('kick',q+4,.61)
                hit('snare',q+12,.4)
    if mode=='void' or part==19:
        # One distant call before the downbeat.
        t=axis(6.9)
        for p in (-.8,.8):
            w=TAU*(65.4*t*(1+p*.01)+.19*sin(1.71*t))
            z=sin(w+.9*sin(2*w))+.29*noise(t,65,310)
            put(keys,0,z*env(t,1,3,.85),.114,p)

def current(part,mode,prog,lvl):
    # A short answer at the end of each eight-bar theme. Keep the thunder
    # downbeats on the server's 30 s grid even at the faster tempo.
    answer=('sC','df','ec','bc','aC')[part%5]
    if mode=='build':answer='sC'
    if part==39:answer='FF'
    for m,chord in enumerate(prog+answer):
        q=m*16
        root,notes=voicings[chord]
        last=m==9
        if part==39 and m>=8:break
        quiet=mode in ('air','void')
        if quiet and part==0 and m<2:continue
        if quiet or m>=8:
            groove='pulse' if quiet and m<5 else 'break' if quiet else 'run' if mode=='build' else mode
            rhythm(groove,m,q,part,max(3,lvl),False)
            bass(groove,q,root,voicings[(prog+answer+'f')[m+1]][0],m,part,3)
        if m>=8:
            for i,n in enumerate(notes):
                play('pad',n,q,16,.075,(i-1.5)*.38)
            # The turnaround climbs into the next combat phrase.
            for j,i in enumerate((0,3,6,10,12,14)):
                k=notes[(j+part+m)%4]
                if last and i>11:break
                color=('saw','coil','ion','bell','stab')[part%5]
                if color=='stab' and j%2:continue
                play(color,k+(0 if color in ('bell','stab') else 12),q+i,2.7 if i<7 else 1.6,.209,.33*sin(j))
            if mode=='build':
                for i in range(12 if last else 16):
                    hit('snare',q+i,.18+.28*i/16,.35*sin(i*2))
        # Syncopated 16ths sweep across the stereo field in counterpoint.
        accent=(part+m)%4
        pattern=[0,3,6,10,12,15] if accent<2 else [1,4,6,8,11,14]
        if mode in ('pulse','heavy','run','half') and m%2:pattern=[0,2,3,5,6,8,10,11,13,15]
        if quiet and m<4:pattern=[0,3,7,10,14]
        for j,i in enumerate(pattern):
            if last and i>11:continue
            n=notes[(j+accent+(i//4))%4]
            octave=12 if (i+j)%3 or quiet else 0
            v=.119 if quiet or mode in ('break','half','heavy') else .083
            play('coil',n+octave,q+i,1.33,v,.68*sin((q+i)*.37+part))
        # Short answers below the lead, with an octave jump into the backbeat.
        if mode not in ('air','build') or m>=5:
            for i,d in ([(2,3.8),(10,3.5)] if m%2 else [(3,2.7),(7,1.4),(11,4.5)]):
                if last and i>=10:continue
                play('flux',root+(12 if i==7 else 0),q+i,d,.177 if lvl>2 else .134,
                     .24*sin(i+part),slide=5 if i==11 else 0,shade=accent%2)
        # High, moving electronic percussion and ghost snares.
        for i in (2,5,7,10,13,15):
            if last and i>=12:break
            hit('open' if i==10 and m%2 else 'hat',q+i,.102 if i in (2,10) else .063,.52*sin(i+m))
        if mode in ('heavy','half','pulse') and m%2:
            hit('snare',q+12,.46)
        if m%2:
            for i in (3.5,6,14.5):
                hit('snare',q+i,.13 if i==6 else .09,.41)
        if m==9 or m==3 and part%2 or m==7 and part%3==1:
            # A pitch-diving plasma snap with two reflected, quieter echoes.
            t=axis(.45)
            h=TAU*(.5*440*2**((root+24-69)/12)*t+19*(1-exp(-t*41)))
            z=sin(h+.6*sin(2*h))*env(t,.003,.04,.068)
            for i,g in enumerate((.136,.07,.038)):
                put(keys,q+12+1.5*i,z,g,(-.62,.65,-.48)[i])
    if mode in ('drive','heavy','run','build'):
        # A stereo surge before the cut. Pitch falls in the distance while
        # an ascending, accelerating filter takes over in the foreground.
        t=axis(8*S)
        for p in (-1,1):
            w=TAU*(52*t*(1+.016*p)+67*(1-exp(-t*8)))
            z=sin(w+.82*sin(1.99*w))+.55*sin(2.003*w)
            put(keys,0,z*env(t,.002,.025,.19),.112,p*.82)
        for i in (3,7):
            if mode=='build':continue
            t=axis(5*S)
            w=TAU*(93*t+12*exp(-23*t))
            crack=np.tanh(1.5*sin(w+2.8*sin(w*3.01))+.35*noise(t,1450,7100))
            put(keys,16*i+10,crack*env(t,.001,.025,.079),.124,.52 if i==3 else -.52)
    if mode=='build' or part in (0,3,9,19,23,26,31,35):
        wash(126 if mode=='build' else 143,33 if mode=='build' else 16,True,.105)

def phrase(part,plan,ir):
    global drums,low,keys,lead,duck
    mode,prog,voice,theme,lvl=plan[part]
    drums,low,keys,lead=[np.zeros((N,2),'f') for _ in range(4)]
    duck=np.ones(N,'f')
    for m,chord in enumerate(prog):
        n,notes=voicings[chord]
        q=m*16
        rhythm(mode,m,q,part,lvl,part==len(plan)-1 or plan[part+1][0]!=mode)
        bass(mode,q,n,voicings[prog[(m+1)%8]][0],m,part,lvl)
        harmony(mode,m,q,notes,lvl,part)
    melody(voice,theme,part,prog,mode)
    if not disc:
        gravity(part,mode,lvl,prog)
        current(part,mode,prog,lvl)
    if not disc:
        if part==1 or (part>0 and part%2==0):
            hit('doom',0,.54)
            wash(0,19,False,.046)
        if mode=='heavy':
            hit('doom',64,.47)
            wash(56,7,True,.062)
    elif part in (1,2,5,6):
        hit('splash',0,.095,.38)
        wash(120,8,True,.04)
    if part==len(plan)-1:
        drums[round((96 if disc else 124)*S*R):]*=.22
        low[round(112*S*R):]*=np.linspace(1,0,N-round(112*S*R))[:,None]
    for delay,amt in [(3,.228),(6,.102),(9,.058)]:
        a=round(delay*S*R)
        keys[a:]+=lead[:-a,::-1]*amt
    space=reverb(lead+.50*keys+(.115 if disc else .205)*drums,ir)
    if not disc:
        softer=mode in ('void','air','pulse')
        drums*=.87 if softer else 1.2
        low*=.8 if softer else 1.07
        if softer:
            keys*=.9
            lead*=.89
        if mode=='build':
            # Leave a fraction of a beat for the downbeat, preserving the tail.
            cut=round(S*158.5*R)
            for bus in (low,keys,lead,drums):
                bus[cut:]*=np.maximum(.19,1-np.arange(len(bus)-cut)*17/R)[:,None]
    mix=(drums+low*duck[:,None]+(keys+lead)*(.34+.66*duck[:,None])+(.285 if disc else .36)*space)
    return mix

def write(path,data,args):
    subprocess.run([ff,'-y','-v','error','-f','f32le','-ar',str(R),'-ac','2','-i','-',*args,str(path)],
                   input=np.asarray(data,'<f4').tobytes(),check=True)

def render(album_mode,start=0,count=None):
    global N,S,pump,rng,disc
    disc=album_mode
    plan=album if disc else event
    title='Después del trueno' if disc else 'El Colapso'
    name='Despues-del-trueno' if disc else 'El-Colapso'
    filename='despues_del_trueno' if disc else 'collapse'
    seconds=20 if disc else 15
    S=seconds/(128 if disc else 160)
    length=R*seconds
    N=length+4*R
    rng=np.random.default_rng(2745+int(disc))
    kit.cache_clear()
    tone.cache_clear()
    pump=1-(.39 if disc else .72)*exp(-np.maximum(0,axis(.48)-.038)*15)
    t=axis(1.7)
    impulse=np.stack([noise(t,300,7800)*exp(-4.7*t)*(t>.023) for _ in range(2)],axis=1)
    impulse/=np.linalg.norm(impulse[:,0])
    count=min(count or len(plan),len(plan)-start)
    full=count==len(plan)
    master=np.zeros((count*length+4*R,2),'f')
    for i in range(count):
        x=phrase(start+i,plan,impulse)
        master[i*length:i*length+N]+=x
        print(name,start+i,plan[start+i][0],round(float(np.sqrt((x*x).mean())),3),flush=True)
    master=master[:count*length]
    master[:500]*=np.linspace(0,1,500)[:,None]
    master[-R*2:]*=np.linspace(1,0,R*2)[:,None]**1.5
    # Keep some crest factor for the in-game mix.
    for i in range(count):
        clip=master[i*length:(i+1)*length]
        clip[:]=np.tanh(clip*(1.03 if disc else .735))*.87
    dest=out/(name+('' if full else f'-{start}')+'.mp3')
    tags=['-metadata','title='+title,'-metadata','artist=Hardcore Creepers']
    write(dest,master,[*tags,'-c:a','libmp3lame','-b:a','256k'])
    if full:
        fmt=['-af','pan=mono|c0=0.47*c0+0.47*c1'] if disc else []
        write(assets/(filename+'.ogg'),master,[*tags,*fmt,'-c:a','libvorbis','-q:a','5'])
        write(out/(name+'.wav'),master,['-c:a','pcm_s24le'])

if __name__=='__main__':
    for choice in (sys.argv[1:2] or ['disc','event']):
        if choice not in ("disc","event"):raise ValueError(choice)
        render(choice=='disc',*map(int,sys.argv[2:]))
