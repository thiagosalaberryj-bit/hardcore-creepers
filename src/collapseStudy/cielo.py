"""Export real-time cuts and a four-way comparison from the isolated sky study."""
from pathlib import Path
import subprocess
import sys

root = Path(__file__).resolve().parents[2]
study = root / 'build/collapse-cycle'
dest = root / 'build/muestras/cielo-colapso'
dest.mkdir(parents=True, exist_ok=True)
assert (study / 'study.result').read_text().startswith('ok shots=13')
video = study / 'estudio.mp4'
font = Path('C:/Windows/Fonts/segoeuib.ttf')
fontarg = "fontfile='C\\:/Windows/Fonts/segoeuib.ttf'" if font.exists() else 'font=Sans'
parts = ['Presagio', 'Fractura', 'Gravedad', 'Tormenta eléctrica', 'Tormenta eléctrica   /   Vista lateral',
         'Colapso final', 'Contracción', 'Amanecer']
starts = [0, 82, 223, 378, 391, 519, 570, 592]
cuts = [0, 18, 24, 30, 36, 42, 48, 54, 60]

def label(i, size):
    m, s = divmod(starts[i], 60)
    return (f"drawtext={fontarg}:text='{m}m {s:02d}s     /     {parts[i]}':fontcolor=white:fontsize={size}"
            f":box=1:boxcolor=0x060f21@0.83:boxborderw={size//2}:x={size}:y=h-{size*2}")

def render(args, name):
    subprocess.run([sys.argv[1], '-nostdin', '-v', 'error', '-y', *args, '-an',
                    '-c:v', 'libx264', '-preset', 'veryfast', '-threads', '4', '-crf', '17',
                    '-pix_fmt', 'yuv420p', '-movflags', '+faststart', dest / name], check=True)

labels = ','.join(label(i, 30) + f":enable='gte(n,{30*cuts[i]})*lt(n,{30*cuts[i+1]})'" for i in range(8))
render(['-i', video, '-vf', labels], 'Evolucion.mp4')
args, chains = [], []
for j, i in enumerate([1, 2, 3, 5]):
    args.extend(['-ss', str(cuts[i]), '-t', '6', '-i', video])
    chains.append(f'[{j}:v]scale=960:540:flags=lanczos,{label(i, 22)}[v{j}]')
chains.append('[v0][v1][v2][v3]xstack=inputs=4:layout=0_0|960_0|0_540|960_540[out]')
render(args + ['-filter_complex', ';'.join(chains), '-map', '[out]'], 'Cuatro-fases.mp4')
