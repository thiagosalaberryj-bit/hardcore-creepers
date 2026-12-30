"""Mix the four original Sound movements and the independent instrumental record.
Pass the source directory and either --disc (disc-2.2.wav, 160 s, 48 kHz)
or --event (act1..act4.wav, 153 s each). Never overwrite the other master.
"""
from pathlib import Path
import os, subprocess, sys, wave

source=Path(sys.argv[1] if len(sys.argv)>1 else "build/colapso-ost")
dest=Path("build/muestras/colapso-noche")
assets=Path("src/main/resources/assets/hc5core/sounds/music")
dest.mkdir(parents=True,exist_ok=True)

def ff(*args):
    subprocess.run([os.getenv("FFMPEG","ffmpeg"),"-v","error","-nostdin","-y",*args],check=True)

def export(name,title,resource,seconds,mono=False):
    wav=dest/(name+".wav")
    meta=["-metadata","title="+title,"-metadata","artist=Hardcore Creepers"]
    ff("-i",wav,*meta,"-c:a","libmp3lame","-q:a","1",dest/(name+".mp3"))
    # Average channels explicitly. Equal-power downmix can overload correlated
    # centre notes even when the stereo master is below the limiter ceiling.
    fold=["-af","pan=mono|c0=0.5*c0+0.5*c1"] if mono else []
    ff("-i",wav,*meta,*fold,"-c:a","libvorbis","-q:a","6",assets/(resource+".ogg"))
    print(name,seconds)

def event():
    # 612 s minus 8, 1.5 and 2.5 s of overlap. Let the first suspended tail
    # ring into the bass swell. Cut the last two movements on their impacts.
    args=[item for i in range(1,5) for item in ("-i",source/f"act{i}.wav")]
    ff(*args,"-filter_complex",
       "[1:a]volume=-1.1dB[b];[0:a][b]acrossfade=d=8:c1=qsin:c2=qsin[ab];"
       "[ab][2:a]acrossfade=d=1.5:c1=qsin:c2=qsin[abc];"
       "[abc][3:a]acrossfade=d=2.5:c1=tri:c2=qsin,highpass=f=25,volume=1dB,"
       "alimiter=limit=0.84:attack=5:release=100:level=0:latency=1,"
       "afade=in:d=0.06,afade=out:st=598:d=2","-c:a","pcm_s24le",dest/"El-Colapso.wav")
    export("El-Colapso","El Colapso","collapse",600)

def record():
    wav=source/"disc-2.2.wav"
    with wave.open(str(wav)) as w:
        if (w.getframerate(),w.getnchannels(),w.getnframes()) != (48000,2,7680000):
            raise ValueError("Expected a 160 second stereo 48 kHz source")
    fx=assets.parent/"collapse"
    layers=[
        "[0:a]afade=in:st=0.21:d=0.24,highpass=f=30,bass=f=105:g=1.7,"
        "equalizer=f=1800:t=q:w=.72:g=-2.5,treble=f=8400:g=-1.1[theme]"
    ]
    names=["[theme]"]
    # Each placement follows the 156 BPM beat of the original take. The miniature
    # bell replies are an octave down, sampled from this same take.
    def cues(track,chain,beats):
        keys=[f"[cue{len(names)+i}]" for i in range(len(beats))]
        layers.append(f"[{track}:a]{chain},asplit={len(keys)}"+''.join(keys))
        for key,beat in zip(keys,beats):
            tag=f"[mix{len(names)}]"
            delay=round(48000*beat*60/156)
            layers.append(f"{key}adelay={delay}S:all=1"+tag)
            names.append(tag)
    cues(0,"atrim=start=3.783:end=6.55,asetpts=PTS-STARTPTS,asetrate=24000,aresample=48000,"
           "highpass=f=320,afade=out:st=3.8:d=1.72,volume=-8.8dB",[49.8,81.8,113.8,265.8,329.8,393.8])
    cues(1,"highpass=f=45,volume=-6dB",[0,39.9,165.9,241.9,391.9])
    cues(2,"volume=7dB",[4.8,34.8,160.8,236.8])
    # Use the split-second attack of the sky fracture like a wooden snare.
    cues(3,"atrim=start=0.29:end=0.69,asetpts=PTS-STARTPTS,highpass=f=165,lowpass=f=5900,"
           "afade=out:st=0.21:d=0.18,volume=-13dB",
           [5.94,8.44,21.94,24.44,37.94,38.69,55.44,71.44,103.44,135.44,
            169.94,177.94,185.94,193.94,201.94,209.94,217.94,225.94,233.94,239.44,240.44,241.44])
    layers.append(''.join(names)+f"amix=inputs={len(names)}:duration=first:normalize=0,"
                  "volume=3.4dB,alimiter=limit=0.86:attack=5:release=100:level=0:latency=1,"
                  "afade=out:st=157:d=2.96,apad,atrim=end_sample=7680000")
    ff("-i",wav,"-i",fx/"pulse.ogg","-i",fx/"pulse_lead.ogg","-i",fx/"rift.ogg",
       "-filter_complex",";".join(layers),"-c:a","pcm_s24le",dest/"Despues-del-trueno.wav")
    export("Despues-del-trueno","Después del trueno","despues_del_trueno",160,True)

if __name__=="__main__":
    if sys.argv[2:]==["--disc"]:
        record()
    elif sys.argv[2:]==["--event"]:
        event()
    else:
        raise SystemExit("Usage: mezcla_colapso.py SOURCE_DIRECTORY (--disc | --event)")
