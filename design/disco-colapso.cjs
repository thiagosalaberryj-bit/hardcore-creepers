// Port of disk() in collapse_sky.fsh. Input is a single 144 × 96 blockDisk
// frame from horizonte.cjs, where every nonzero RGB texel has alpha 1.
const {abs, atan2, cos, exp, floor, hypot, max, min, round, sin, sqrt} = Math
const blues = [
  [.010,.035,.135], [.018,.080,.295], [.037,.135,.46], [.039,.209,.65],
  [.048,.309,.84], [.073,.427,.96], [.116,.565,1], [.215,.704,1],
  [.385,.82,1], [.581,.914,1], [.785,.977,1], [.953,1,1]
].map(([r,g,b]) => (round(255*r)<<16) | (round(255*g)<<8) | round(255*b))

function smoothstep(lo, hi, x) {
  const f = min(1, max(0, (x-lo)/(hi-lo)))
  return f*f*(3-2*f)
}

module.exports = function collapse(canvas, frame) {
  if (canvas.w !== 144 || canvas.h !== 96) throw Error('Expected a 144 × 96 horizon frame')
  const phase = (frame % 160)*.039269908
  const tilt = .19+.033*sin(phase)
  const c = cos(tilt), s = sin(tilt)
  const reach = 35.3
  for (let j=0; j<96; j++) for (let i=0; i<144; i++) {
    const px = (i-72)*.5, py = (j-48)*.5
    if (abs(py)>19) {
      canvas.put(i,j,0)
      continue
    }
    const ink = abs(px)<36 ? canvas.buf.readUIntBE((j*144+i)*3,3) : 0
    const source = (ink>>16)/255
    if (ink && source<.03) {
      canvas.put(i,j,0x000103)
      continue
    }
    const x = c*px-s*py, y = s*px+c*py, u = abs(x)
    const bend = 8.96/(1+(u/10.62)**3.95)
    const nearEdge = .8*exp(-x*x/289)
    const mid = (nearEdge-bend)*.5
    const height = .177+.014*sin(phase+.7)
        -.036*(1-smoothstep(3,12,u))*(1-smoothstep(-8,-4,y))
    const spread = .5*(bend+nearEdge)
    const span = height*sqrt(max(0,reach*reach-x*x))
    const edge = span+spread-abs(y-mid)
    const original = source*10.15
    let shade = original, alpha = ink ? 1 : 0
    if (edge>-.45 && u<reach) {
      const radial = hypot(px,py)
      const v = (y-mid)/max(.1,span+spread)
      const orbit = hypot(x,v*span/height)
      const winding = atan2(v*span/height,x)-phase
      const knot = sin(3*winding+.34*orbit)+.58*cos(5*winding-.47*orbit)
      const layer = orbit+.40*knot
      const strands = exp(-abs(layer-28.6)*.72)+.74*exp(-abs(layer-22.1)*.81)
          +.63*exp(-abs(layer-15.2)*.75)
      let light = 2.30+.78*knot+4.65*strands+.85*cos(1.76*layer+2*winding)
      const shoulder = smoothstep(8.5,12,u)*(1-smoothstep(21,27,u))
      const trail = exp(-abs(layer-18.4-.95*sin(winding*3))*1.32)
      light += shoulder*(.52+trail*(3.65+1.7*cos(winding*4)))
      light += 1.3*smoothstep(10,24,orbit)
      const belt = max(0,light+2.7*exp(-abs(layer-27.6)*.54))
      const extension = smoothstep(8.8,16,radial)
      shade = (1-extension)*max(original,belt)+extension*(.73*belt+.27*original)
      shade = max(shade,source>=.91 ? original : 0)
      shade += .68*exp(-abs(radial-9.4)*1.4)
      const outer = smoothstep(-.45,1.2,edge+.27*knot)*(1-smoothstep(34,reach,u))
      alpha = max(alpha,outer)
    }
    // The cutout has no background sky to blend into. Drop faint edge pixels.
    canvas.put(i,j,alpha>=.5 ? blues[min(11,max(0,floor(shade+.5)))] : 0)
  }
  return canvas
}
