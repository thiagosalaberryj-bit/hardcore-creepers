#version 150
#moj_import <hc5core:horizon_rift.glsl>

uniform float Starlight;
uniform vec3 Evolution;
in vec3 ray;
out vec4 fragColor;

float grain(vec3 p) {
    p = fract(p*.1031);
    p += dot(p,p.yzx+33.33);
    return fract((p.x+p.y)*p.z);
}

// A continuous, broken band of light across the celestial sphere.
vec3 dust(vec3 dir) {
    float time = Evolution.x, force = Evolution.y, pulse = Evolution.z;
    float drift = time*.036;
    float bend = .074*sin(5.0*dir.x+time*.16)+.049*cos(7.0*dir.z-time*.23);
    float altitude = dot(dir,vec3(.26,.91,-.17))-.36;
    float fold = altitude + bend + .06*sin(6.0*dir.z+3.0*dir.x+drift)
        + .022*sin(18.0*dir.x-14.0*dir.z+2.0*drift);
    float brightness = .75+.20*sin(11.0*dir.x+7.0*dir.z+drift)+.15*sin(19.0*dir.z-9.0*dir.y);
    float fine = grain(floor(480.0*dir));
    float cloud = .55*grain(floor(32.0*dir))+.45*grain(floor(87.0*dir));
    float band = exp(-9.0*abs(fold))*(.25+.48*cloud+.27*fine);
    float stream = exp(-46.0*abs(fold+.038*sin(11.0*dir.x+drift)))*fine;
    vec3 violet = mix(vec3(.065,.071,.19),vec3(.17,.072,.26),force);
    vec3 dustLight = brightness*(band*violet+stream*vec3(.11,.065,.19));
    // A second luminous front separates in expansion and winds around the focus in contraction.
    vec3 pole = vec3(0.0,.564642,.825336);
    float r = acos(clamp(dot(dir,pole),-1.0,1.0));
    float turn = 3.8*force*r - time*.092;
    float twist = dir.x*cos(turn)+dot(dir,vec3(0.0,.825336,-.564642))*sin(turn);
    float arc = fold+.2*twist+.21*sin(2.0*r+drift)+.16;
    float strands = exp(-35.0*abs(arc+.016*sin(37.0*twist+drift)));
    dustLight += smoothstep(.16,.75,force)*(.35+fine)*vec3(.115,.06,.24)*
        (strands+.44*exp(-9.0*abs(arc))+.26*exp(-56.0*abs(arc+.081)));
    float shell = exp(-22.0*abs(r-3.2*(1.0-pulse)));
    return dustLight*(1.0+.6*force+.55*pulse) + pulse*shell*vec3(.19,.12,.32);
}

void main() {
    vec3 dir = normalize(ray);
    float dist = tear(dir);
    if (dist > .075) discard;
    float inside = coverage(dist);
    float rim = Rift.y*smoothstep(4.4,4.58,Rift.x)*(1.0-smoothstep(15.45,16.0,Rift.x));
    float glow = rim*exp(-abs(dist)*67.0);
    float edge = rim*(1.0-smoothstep(.0006,.0035,abs(dist)));
    vec3 base = vec3(.004,.004,.016)+Starlight*dust(dir);
    vec3 light = mix(base,vec3(.42,.18,.94),glow);
    fragColor = vec4(mix(light,vec3(.95,.88,1.0),edge),max(inside,max(edge,glow*.85)));
}
