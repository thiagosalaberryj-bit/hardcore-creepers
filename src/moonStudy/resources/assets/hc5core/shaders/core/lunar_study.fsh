#version 150
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform vec4 Scene;  // opening, study time, camera distance in lunar pixels, red
uniform vec4 Lights; // orange, blue, pearl, violet
in vec2 uv;
out vec4 fragColor;

// Each digit owns one half-texel of the original 8 x 8 face, from left to right.
// Intersect five extruded solids in the local space of Minecraft's full moon.
const ivec2 rows[16]=ivec2[16](
    ivec2(0x11111112,0x22222222),
    ivec2(0x11111111,0x22222222),
    ivec2(0x11111112,0x22222222),
    ivec2(0x11111112,0x22222222),
    ivec2(0x11111111,0x12222222),
    ivec2(0x11111111,0x22222222),
    ivec2(0x41111111,0x33222225),
    ivec2(0x44411133,0x33322555),
    ivec2(0x44441133,0x33335555),
    ivec2(0x44444333,0x33355555),
    ivec2(0x44444333,0x33555555),
    ivec2(0x44444433,0x33355555),
    ivec2(0x44444333,0x33355555),
    ivec2(0x44433333,0x33555555),
    ivec2(0x44433333,0x33335555),
    ivec2(0x44333333,0x33335555)
);
const vec2 pivot[5]=vec2[5](vec2(-1.99,-2.04),vec2(1.93,-2.30),vec2(-.12,1.93),vec2(-2.93,1.53),vec2(2.81,1.75));
const vec3 pigments[5]=vec3[5](vec3(1.,.36,.041),vec3(.085,.42,1.),vec3(.83,.95,1.),vec3(.59,.19,1.),vec3(1.,.085,.145));
const vec3 offset[5]=vec3[5](vec3(-.22,-.21,.38),vec3(.22,-.25,-.33),vec3(-.025,.18,.51),vec3(-.31,.12,-.52),vec3(.34,.16,.04));
const vec2 incline[5]=vec2[5](vec2(.16,-.085),vec2(-.09,.15),vec2(-.14,.055),vec2(-.10,-.15),vec2(.08,.19));

int owner(ivec2 cell) {
    if (any(lessThan(cell,ivec2(0))) || any(greaterThanEqual(cell,ivec2(16)))) return -1;
    int bits=cell.x<8 ? rows[cell.y].x : rows[cell.y].y;
    return ((bits >> (4*(7-(cell.x%8)))) & 15)-1;
}
vec3 rock(vec2 p) {
    return texture(Sampler0,(.5+p*vec2(-1.,1.)/32.)/vec2(4.,2.)).rgb;
}
mat3 tilt(vec2 a) {
    vec2 c=cos(a),s=sin(a);
    return mat3(1,0,0,0,c.x,s.x,0,-s.x,c.x)*mat3(c.y,0,-s.y,0,1,0,s.y,0,c.y);
}
float activeLight(int id) {
    return id==4 ? Scene.w : Lights[id];
}

// Trace the ray from the front plane to the first occupied half-texel.
// A step across X/Y is an exposed side wall, with its own surface normal.
void trace(int id,vec2 screen,float open,inout float nearest,inout vec3 color) {
    vec2 center=pivot[id];
    float drift=sin(Scene.y*.62+float(id)*1.71);
    vec3 shift=offset[id]*open*vec3(.89,.92,1.1);
    shift.z+=drift*.075*open;
    mat3 basis=tilt(open*(1.24*incline[id]+.025*vec2(drift,cos(Scene.y*.39+float(id)))));
    vec3 cam=vec3(-center,Scene.z)-shift;
    vec3 eye=cam*basis;
    vec3 ray=vec3(screen/Scene.z,-1.)*basis;
    float t=-eye.z/ray.z;
    float back=t-1.38/ray.z;
    vec2 pos=(eye.xy+t*ray.xy+center+4.)*2.;
    vec2 stepRay=ray.xy*2.;
    ivec2 cell=ivec2(floor(pos));
    ivec2 dir=ivec2(sign(stepRay));
    vec2 stride=1./max(abs(stepRay),vec2(.00001));
    vec2 crossAt=t+stride*mix(fract(pos),1.-fract(pos),step(vec2(0.),stepRay));
    vec3 normal=vec3(0,0,1);
    for (int j=0;j<6;j++) {
        if (t>back || t>=nearest) return;
        if (owner(cell)==id) {
            nearest=t;
            vec3 hit=eye+ray*t;
            vec2 q=(vec2(cell)+.5)*.5-4.;
            vec3 stone=rock(q);
            float lum=dot(stone,vec3(.28,.57,.15));
            vec3 tint=pigments[id];
            float lit=activeLight(id);
            vec2 grain=floor((hit.xy+center)*3.);
            float mineral=fract(52.982*fract(dot(grain,vec2(.06711,.00584))));
            float slope=clamp(.5+dot(hit.xy,vec2(.095,-.13)),0.,1.);
            float relief=.855+.17*slope+.063*mineral;
            vec3 surface=mix(stone,lum*(.69+.266*tint)*relief,open);
            vec3 fire=tint*(.42+.78*lum)*relief+vec3(.24)*pow(lum,3.);
            if (id==2) fire=mix(vec3(.38,.60,.81),vec3(1.,1.,.99),lum)*relief+.026;
            surface=mix(surface,fire,lit);
            float facing=dot(basis*normal,normalize(vec3(-.44,-.62,.68)));
            if (normal.z==0.) {
                float depth=clamp(-hit.z/1.38,0.,1.);
                float layer=floor(depth*5.)/5.;
                color=surface*(.38+.25*facing)*(.98-.68*layer);
                color+=tint*(.06+.29*lit)*exp(-depth*4.);
                return;
            }
            vec2 sub=clamp((hit.xy+center+4.)*2.-vec2(cell),0.,1.);
            float edge=1., cut=1., slopeLight=0.;
            for (int k=0;k<4;k++) {
                ivec2 axis=k==0?ivec2(1,0):k==1?ivec2(-1,0):k==2?ivec2(0,1):ivec2(0,-1);
                int other=owner(cell+axis);
                if (other==id) continue;
                float d=.5-dot(sub-.5,vec2(axis));
                if(d<edge) slopeLight=dot(vec2(axis),vec2(-.46,-.72));
                edge=min(edge,d);
                if (other>=0) cut=min(cut,d);
            }
            float bevel=1.-smoothstep(.01,.15,edge);
            float seam=exp(-cut*3.5);
            color=surface*(1.+open*(.26*(facing-.68)-.32*seam));
            color+=open*bevel*(.16+.36*slopeLight)*mix(vec3(.76,.84,1.),tint,lit);
            color+=open*lit*(tint*.37+.16)*seam;
            return;
        }
        if (crossAt.x<crossAt.y) {
            t=crossAt.x; crossAt.x+=stride.x; cell.x+=dir.x;
            normal=vec3(-dir.x,0,0);
        } else {
            t=crossAt.y; crossAt.y+=stride.y; cell.y+=dir.y;
            normal=vec3(0,-dir.y,0);
        }
    }
}

void main() {
    vec4 original=texture(Sampler0,uv);
    vec2 p=(uv*vec2(4.,2.)-.5)*vec2(-32.,32.);
    float box=max(abs(p.x),abs(p.y));
    float open=Scene.x;
    vec3 shade=original.rgb;
    if (open>0.) {
        vec3 sky=original.rgb*(1.-.71*open);
        shade=sky;
        if (box<5.5) {
            float distance=1000.;
            for (int i=0;i<5;i++) trace(i,p,open,distance,shade);
            if (distance>500.) {
                // The first light comes through the inner seams. Leave the pack's
                // halo intact outside the stone and taper it into the opening.
                float inside=1.-smoothstep(3.35,4.45,box);
                vec3 light=vec3(.024,.047,.093)+vec3(.31,.47,.69)*4.*open*(1.-open);
                shade=mix(box>4. ? sky : vec3(.035,.05,.085),light,inside);
            }
        }
        float halo=.27+.73*smoothstep(3.7,4.85,box);
        shade+=vec3(.066,.108,.19)*open*halo*exp(-max(0.,length(p)-4.)*.6);
        for(int i=0;i<5;i++) {
            vec2 v=p-pivot[i]*1.24;
            shade+=activeLight(i)*pigments[i]*.27*exp(-dot(v,v)*.097)*smoothstep(3.65,4.8,box);
        }
        shade=mix(original.rgb,shade,smoothstep(0.,.08,open));
    }
    fragColor=vec4(shade,original.a)*ColorModulator;
}
