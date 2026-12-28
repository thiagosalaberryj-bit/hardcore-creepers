"""Build an offline damage dial directly from the range lab's 147 hits."""
import csv
from pathlib import Path
import json

root = Path(__file__).resolve().parents[2]
out = root / "build/muestras/colapso-pulsos"
source = root / "build/collapse-range/damage.csv"
data = {}
with source.open(encoding="utf8") as f:
    rows = csv.reader(f)
    next(rows)
    for name, power, blocks, raw, lost, hearts in rows:
        series = data.setdefault(name, [])
        assert int(blocks) == len(series) + 1
        series.append(float(hearts))
assert len(data) == 3 and all(len(series)==49 for series in data.values())
for name, series in data.items():
    print(name, "lethal through", max(i+1 for i,x in enumerate(series) if x>=30),
          "last hit", max(i+1 for i,x in enumerate(series) if x>0))
out.mkdir(parents=True,exist_ok=True)
(out/"Dano.csv").write_bytes(source.read_bytes())
(out/"index.html").write_text("""<!doctype html>
<html lang="es"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>El Colapso · Daño por distancia</title>
<style>
body{margin:auto;max-width:960px;background:#080e1a;color:#f3f6fe;font:17px/1.5 system-ui;padding:5vw}
h1{letter-spacing:-.04em;font-size:clamp(30px,4vw,48px);margin:0}p{color:#b5c3da}small,a{color:#8fe5ff}output{display:block;font-size:24px;font-weight:650}input{width:100%;accent-color:#87ddff;padding:10px 0}
label{display:block;margin-top:32px}div{margin:22px 0}strong{float:right}i{display:block;background:#212c44;height:12px;margin-top:9px}
b{display:block;height:100%}video{width:100%;background:#030813}hr{border:0;border-bottom:1px solid #28354c;margin:35px 0}
</style><main>
<small>DÍA 50　 /　 HARDCORE　 ·　 DIFÍCIL</small>
<h1>El Colapso</h1>
<p>Corazones que quita una explosión directa en campo abierto con netherita, Protección IV e Irrompibilidad III. La barra completa equivale a tus 30 corazones.</p>
<label for="d">Distancia al centro</label><output id="n"></output>
<input id="d" type="range" min="1" max="49" value="30" step="1">
<section id="hits" aria-live="polite"></section>
<p>Se usó vida adicional para medir golpes letales. La cobertura puede reducir el daño. Los rayos, las caídas y las descargas posteriores se cuentan aparte.</p>
<a href="Dano.csv" download>Descargar las 147 mediciones</a>
<hr><h2>Presagio, pulsos y cierre</h2>
<video src="Pulsos.mp4" poster="islas.png" controls preload="metadata"></video>
<p>Ensayo abreviado de 94 segundos con resistencia. Los pulsos llegan en 0:30 y 1:00.</p>
</main><script>
const data=DATA, d=document.getElementById("d"), colors=["#ca9bff","#7de9ff","#ffc861"];
function display(){
 document.getElementById("n").textContent=d.value+(d.value==="1"?" bloque":" bloques");
 document.getElementById("hits").innerHTML=Object.entries(data).map(([name,values],i)=>{
 const h=values[d.value-1];
 return '<div><strong>'+h.toFixed(1).replace(".",",")+' ♥'+(h>=30?" · Letal":"")+'</strong>'+name+'<i><b style="width:'+Math.min(100,100*h/30)+'%;background:'+colors[i]+'"></b></i></div>';
 }).join("");
}
d.oninput=display;display();
</script></html>""".replace("DATA",json.dumps(data)),encoding="utf8")
