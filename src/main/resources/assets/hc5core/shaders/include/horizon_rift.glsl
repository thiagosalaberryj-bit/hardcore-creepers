// Seconds since the title, atmosphere opacity. Negative distances are inside the void.
uniform vec2 Rift;

float saw(float x) {
    return 4.0 * abs(fract(x+.25)-.5) - 1.0;
}

float fissure(float x) {
    return .068*saw(1.83*x) + .033*saw(4.3*x) + .018*saw(10.5*x)
         + .009*saw(24.1*x) + .004*saw(49.0*x);
}

float fork(vec2 p, float origin, vec2 tangent, float lengthLimit) {
    p -= vec2(origin, fissure(origin));
    float u = dot(p,tangent);
    float v = dot(p,vec2(-tangent.y,tangent.x));
    float cut = abs(v - .34*fissure(u*2.1)) - .0035*clamp(1.0-u/max(.01,lengthLimit),0.0,1.0);
    return max(cut,max(-u,u-lengthLimit));
}

float tear(vec3 direction) {
    float t = Rift.x;
    if (t >= 16.0) return -4.0;
    // Angular coordinates around the southern focus. The first four breaks follow the recorded cracks.
    vec3 local = vec3(direction.x, dot(direction.yz, vec2(.825336,-.564642)),
                      dot(direction.yz, vec2(.564642,.825336)));
    float angle = acos(clamp(local.z,-1.0,1.0));
    vec2 p = mat2(.982,-.189,.189,.982) * local.xy * (angle/max(.00001,length(local.xy)));
    float a = smoothstep(4.4,4.78,t);
    float b = smoothstep(5.6,6.1,t);
    float c = smoothstep(7.1,8.45,t);
    float d = smoothstep(9.6,12.87,t);
    float extent = .095*a + .18*b + .31*c + .66*d;
    float spread = .002*a + .003*b + .019*c + .095*d;
    float taper = clamp(1.0-abs(p.x)/max(.001,extent),0.0,1.0);
    float mid = fissure(p.x);
    float burst = clamp((t-12.94)/3.06,0.0,1.0);
    float edge = 3.2*pow(burst,.78);
    // Split the primary wound from the middle. The thinner branches keep their sharp tips.
    float seam = abs(p.y-mid) - (spread+.54*edge)*taper*(1.0+2.9*fissure(p.x*3.0));
    seam = max(seam,abs(p.x)-extent);
    if (b>0.0) seam = min(seam,fork(p,-.067,vec2(-.6,.8),.14*b+.19*d));
    if (c>0.0) {
        seam = min(seam,fork(p,.18,vec2(.8,-.6),.2*c+.36*d));
        seam = min(seam,fork(p,-.22,vec2(-.8,-.6),.11*c+.24*d));
    }
    if (d>0.0) {
        seam = min(seam,fork(p,.076,vec2(.28,.96),.54*d));
        seam = min(seam,fork(p,.41,vec2(.6,.8),.21*d));
        seam = min(seam,fork(p,-.44,vec2(-.96,.28),.4*d));
    }
    // The rupture spreads outwards from the wound, wrapping past the zenith and behind the viewer.
    float rough = (fissure(p.x*1.7)+fissure(p.y*1.4))*.47*sin(angle);
    return min(max(seam,angle-1.5),angle-edge+rough);
}

float coverage(float dist) {
    return Rift.y * (1.0-smoothstep(-.0008,.0008,dist));
}
