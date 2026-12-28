"""Mix the four original Sound movements and the independent instrumental record.
Pass the directory containing act1..act4.wav (153 s each) and disc.wav (160 s).
Only the resulting Ogg files are needed by the game.
"""
from pathlib import Path
import os, subprocess, sys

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

if __name__=="__main__":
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
    # The last seconds of the acoustic take are room tone. Let its final
    # cadence arrive at the end of the disc, preserving pitch and dynamics.
    ff("-i",source/"disc.wav","-af",
       "atrim=end=153,atempo=0.955,apad,atrim=end=160,highpass=f=42,volume=6dB,"
       "alimiter=limit=0.83:attack=5:release=140:level=0:latency=1,"
       "afade=in:d=0.04,afade=out:st=157:d=3","-c:a","pcm_s24le",dest/"Despues-del-trueno.wav")
    export("Despues-del-trueno","Después del trueno","despues_del_trueno",160,True)
