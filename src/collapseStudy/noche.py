"""Measure the real full-night capture against the packaged score and fracture."""
import csv
import subprocess
import sys
from statistics import median
from pathlib import Path
import numpy as np

root=Path(__file__).resolve().parents[2]
lab=root/'build/collapse-night'
out=root/'build/muestras/colapso-noche'
assets=root/'src/main/resources/assets/hc5core/sounds'
ff=sys.argv[1] if len(sys.argv)>1 else 'ffmpeg'
rate=8000


def read(path,live=False):
    raw=['-f','s16le','-ar','48000','-ac','2','-skip_initial_bytes','68'] if live else []
    return np.frombuffer(subprocess.check_output([ff,'-v','error','-xerror',*raw,'-i',path,'-af',f'aresample={rate},asetpts=N/SR/TB',
                                                 '-ac','1','-f','f32le','-']),'<f4')


def locate(captured, cue, start, search):
    base=round((start-search)*rate)
    data=captured[base:base+len(cue)+round(2*search*rate)]
    n=1<<(len(data)+len(cue)-1).bit_length()
    cross=np.fft.irfft(np.fft.rfft(data,n)*np.conj(np.fft.rfft(cue,n)),n)[:len(data)-len(cue)+1]
    power=np.r_[0,np.cumsum(data.astype('d')**2)]
    similarity=cross/np.sqrt(np.maximum(1e-20,(power[len(cue):]-power[:-len(cue)])*(cue@cue)))
    i=similarity.argmax()
    return (base+i)/rate, float(similarity[i])


def check(live=False,short=False,pulses=False):
    folder=root/'build/collapse-pulses' if pulses else root/'build/collapse-dusk' if short else lab
    dest=root/'build/muestras/colapso-pulsos' if pulses else out
    dest.mkdir(exist_ok=True,parents=True)
    track=read(assets/'music/collapse.ogg')
    disc=read(assets/'music/despues_del_trueno.ogg')
    rift=read(assets/'collapse/rift.ogg')
    assert len(track)==600*rate and len(disc)==160*rate
    game=read(folder/'game.wav',live)
    sync={}
    if not live:
        with (folder/'sync.csv').open() as f:
            sync={int(k)//30:int(v)/192000-int(k)/30 for k,v in csv.reader(f)}
        assert len(sync)==(94 if pulses else 48 if short else 604)
    reference=median(sync.values()) if sync else 11.3
    # A live WAV has no frame log yet. The provisional offset only seeds
    # the search and must not be used to report absolute video latency.
    count=int(len(game)/rate-reference-3)
    samples=[]
    times=[2,16,26,35,45,56,65,83] if pulses else [2,16,30,41] if short else [2,16]+list(range(30,600,15))+[592]
    for t in times:
        if t>count:break
        position,score=locate(game,track[t*rate:(t+3)*rate],reference+t,2)
        samples.append((t,position-t,round(1000*(position-t-sync.get(t,reference))),round(score,3)))
    if not samples:
        raise ValueError('Wait for at least five seconds of gameplay')
    if not live:
        print('Score first/last',samples[0],samples[-1])
        print('Lowest match',min(samples,key=lambda x:x[-1]),'range of delays (ms)',min(x[2] for x in samples),max(x[2] for x in samples))
    start=median(s[1] for s in samples)
    if live and len(game)/rate < start+4.4+len(rift)/rate:
        print('Waiting for complete rift sound')
        return
    position,score=locate(game,rift,start+3.4,1)
    print('Rift delay from score',round(position-start,4),'match',round(score,4))
    if live:return
    print('OpenAL offset',reference,'capture spread',max(sync.values())-min(sync.values()))
    filename='Apertura.csv' if short else 'Sincronia.csv'
    with (dest/filename).open('w',newline='') as f:
        w=csv.writer(f)
        w.writerow(['Segundo','Inicio de pista en captura (s)','Desfase observado (ms)','Correlacion'])
        w.writerows(samples)
    assert len(samples)==len(times) and min(s[-1] for s in samples)>.35
    assert max(abs(s[2]) for s in samples)<200
    assert np.ptp([s[1] for s in samples])<.05, 'Drift in music playback'
    error=position-reference-3.4
    print('Rift versus sky (ms)',round(1000*error))
    assert abs(error)<.1, 'Sky and rift audio apart by more than three frames'
    assert abs(position-start-3.4)<.16 and score>.06
    if pulses:
        pulse=read(assets/'collapse/pulse.ogg')
        lead=read(assets/'collapse/pulse_lead.ogg')
        original=read(assets/'horizon/pulse3.ogg')
        assert abs(len(lead)-2*rate)<rate//100
        assert abs(locate(original,pulse[:rate],2,.1)[0]-2)<.005
        for second in [30,60]:
            peak,match=locate(game,pulse,sync[second]+second,.5)
            wave_error=peak-sync[second]-second
            music_error=peak-start-second
            print('Pulse',second,'wave (ms)',round(1000*wave_error),'music (ms)',round(1000*music_error),'match',round(match,3))
            assert abs(wave_error)<.15 and abs(music_error)<.15 and match>.05
        subprocess.run([ff,'-v','error','-y','-i',folder/'estudio.mp4','-ss',str(reference),'-i',folder/'game.wav',
                        '-map','0:v','-map','1:a','-t','94','-c:v','copy','-c:a','aac','-b:a','224k',
                        '-movflags','+faststart',dest/'Pulsos.mp4'],check=True)
    return reference


if __name__=='__main__':
    check('--live' in sys.argv,'--short' in sys.argv,'--pulses' in sys.argv)
