#version 150
#moj_import <hc5core:horizon_rift.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler1; // periodic cloud column density, shadow and grain
uniform vec3 Eye;
uniform vec3 Weather; // gravity, storm and final collapse, blended at the HUD cues
in vec3 ray;
out vec4 fragColor;
uniform vec2 Flow;
uniform float PulseAge;
uniform vec4 Clock;  // seconds, storm cover, radius in the tangent plane, convergence
uniform vec4 Strike; // origin of the lit cloud, light, release
uniform vec4 Peak;   // dawn, horizon RGB

const vec3 pole=vec3(0.,.56464247,.82533561);
const vec3 up=vec3(0.,.82533561,-.56464247);
mat2 turn(float a) {
    float c=cos(a),s=sin(a);
    return mat2(c,s,-s,c);
}
float hash(vec2 p) {
    vec3 q=fract(p.xyx*vec3(.1013,.1031,.0973));
    q+=dot(q,q.yzx+33.33);
    return fract((q.x+q.y)*q.z);
}
float value(vec2 p) {
    vec2 i=floor(p),f=fract(p);
    f=f*f*(3.-2.*f);
    return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),
               mix(hash(i+vec2(0,1)),hash(i+1.),f.x),f.y);
}

vec3 tint(vec3 a,vec3 b,vec3 c,vec3 d) {
    return mix(mix(mix(a,b,Weather.x),c,Weather.y),d,Weather.z);
}

// Intersect the horizontal slab, then visit the voxel columns crossed by the ray.
// The first occupied interval has either a bottom face or a vertical wall.
vec3 bank(vec3 base,vec3 d,vec2 p,vec2 wind,float height,float depth,float density,
          float near,float lamp,float opacity) {
    float radius=Clock.z;
    vec2 tile=floor(p*64.)/64.;
    float rim=max(abs(tile.x)*.78,abs(tile.y))-max(.145,radius*(1.09-.31*near));
    float pull=(.35*smoothstep(3.,9.,Clock.x)+.65*smoothstep(11.,19.,Clock.x))*(1.-Peak.x);
    float gap=1.-smoothstep(-.126,.115,rim);
    float threshold=density+.12*(1.-Clock.y)+.29*Peak.x+.52*gap*pull;
    if(threshold>=.98) return base;

    vec2 slope=d.xz/d.y;
    vec2 start=Eye.xz+wind+(height-Eye.y)*slope;
    vec2 cell=floor(start);
    vec2 stride=sign(slope);
    vec2 delta=1./max(abs(slope),vec2(.00001));
    vec2 next=mix(fract(start),1.-fract(start),step(vec2(0.),slope))*delta;
    float entry=0.,wall=0.;
    for(int i=0;i<8;i++) {
        vec3 data=texelFetch(Sampler1,ivec2(mod(cell,256.)),0).rgb;
        float mass=data.r-threshold;
        float exitHeight=min(next.x,next.y);
        float bottom=depth*(1.-ceil(clamp(mass*3.8,0.,1.)*6.)/6.);
        if(mass>0. && bottom<exitHeight) {
            float side=entry>bottom+.0001 ? wall : 0.;
            float edge=1.-smoothstep(0.,.155,mass);
            float hot=exp(-abs(rim)*4.)*pull;
            float shade=floor(clamp(.34+edge*.43+side+.14*data.b-.27*data.g,0.,1.)*8.)/8.;
            vec3 under=tint(vec3(.036,.067,.154),vec3(.082,.049,.19),
                            vec3(.018,.061,.126),vec3(.044,.021,.114));
            vec3 rimColor=tint(vec3(.16,.42,.97),vec3(.52,.31,1.),
                               vec3(.12,.79,1.),vec3(.32,.47,1.));
            vec3 cold=under*(1.22-.68*near)+rimColor*shade*(.37+.22*(1.-near));
            cold+=vec3(.21,.61,1.)*hot*(.09+.48*edge+.26*side);
            vec3 warm=mix(vec3(.32,.145,.245),vec3(.97,.52,.27),shade);
            vec3 color=mix(warm,cold,Clock.y*(1.-Peak.x));
            color+=vec3(.48,.77,1.)*lamp*(.25+.76*edge+.35*side);
            float haze=smoothstep(.06,.32,d.y);
            color=mix(Peak.yzw,color,.43+.57*haze);
            float alpha=(.83+.16*near)*smoothstep(0.,.029,mass)*opacity;
            return mix(base,color,alpha);
        }
        if(exitHeight>=depth) break;
        entry=exitHeight;
        if(next.x<next.y) {
            cell.x+=stride.x;
            next.x+=delta.x;
            wall=.32;
        } else {
            cell.y+=stride.y;
            next.y+=delta.y;
            wall=.15;
        }
    }
    return base;
}

vec3 clouds(vec3 base,vec3 d,vec2 p,float lamp) {
    if(d.y<=.055) return base;
    // A growing tear never punches holes in the foreground. Optical depth depends
    // only on the intersected cloud columns, not on the contour of the rift.
    float opacity=smoothstep(.055,.245,d.y)*(1.-Peak.x*.51);
    if(opacity<.001) return base;
    float t=Flow.x;
    // Thin high clouds, a luminous middle bank and heavy, darker foreground.
    // Their wind directions differ. Only clouds have positional parallax.
    float cover=.025*Weather.x-.102*Weather.y+.123*Weather.z;
    vec3 sky=bank(base,d,p,vec2(153.,87.)+vec2(-.34,.09)*t,49.,1.25,.569+cover,
                  .0,lamp,opacity*.94);
    sky=bank(sky,d,p,vec2(42.,111.)+vec2(.57,.21)*t,30.,2.25,.561+cover,
             .53,lamp,opacity);
    return bank(sky,d,p,vec2(91.,13.)+vec2(.94,-.30)*t,17.,2.8,.603+cover,
                1.,lamp,opacity);
}

// Tangent-space movement accelerates close to the southern focus. A second
// grid with fewer, larger stars stays visible between the clouds.
vec3 starfield(vec2 p) {
    float t=Flow.x;
    float r=length(p);
    vec2 q=turn(-t*.012-Clock.w*.34/(.24+r))*p*(1.+Clock.w*.32/(r+.28));
    vec2 cell=floor(q*27.);
    vec2 f=fract(q*27.)-.14-.72*vec2(hash(cell+12.),hash(cell-17.));
    float seed=hash(cell);
    float flicker=.78+.22*sin(t*(.9+seed)+seed*91.);
    float size=.028+.042*seed*seed;
    float star=1.-smoothstep(size*.56,size,max(abs(f.x),abs(f.y)));
    float spike=step(.956,seed)*(1.-smoothstep(.028,.05,min(abs(f.x),abs(f.y))))
                *(1.-smoothstep(.08,.19,max(abs(f.x),abs(f.y))));
    vec3 stars=mix(vec3(.43,.65,1.),vec3(1.),seed)*flicker
               *(star*step(.43,seed)+.7*spike);
    vec2 dust=floor(p*480.)/480.;
    float grain=hash(dust*480.);
    float mist=value(dust*13.)*.63+value(dust*37.)*.37;
    float bend=.064*sin(6.*dust.x+t*.15)+.026*sin(14.*dust.x-t*.08);
    float belt=abs(dust.y-(.26-.52*Weather.x+.65*Weather.z)*dust.x-.16+bend+.10*(mist-.5));
    float density=exp(-6.*belt)*(.21+.79*mist)+exp(-33.*belt)*.48;
    vec3 nebula=tint(vec3(.035,.25,.52),vec3(.45,.18,.81),vec3(.025,.49,.66),vec3(.35,.23,.91));
    vec3 gas=mix(vec3(.126,.056,.32),nebula,mist);
    float surge=Weather.z*(1.-Peak.x);
    float streak=pow(value(vec2(atan(dust.y,dust.x+.00001)*76.,r*2.8+t*.4)),6.);
    float shafts=surge*streak*smoothstep(.26,.51,r)*(1.-smoothstep(.65,1.7,r));
    return stars*(1.+.55*Weather.x-.87*Weather.y+1.02*surge)
        +gas*density*(.32+.68*grain)*(1.+.8*Weather.x-.72*Weather.y+.8*surge)
        +vec3(.37,.61,1.)*(step(.995,grain)*density+.38*shafts);
}

// Build on the same 144 x 96 animated frames as Horizonte. Keep the shadow
// and the tilt locked to the original pixel grid while extending the orbits.
vec3 blues(float shade) {
    const vec3 palette[12]=vec3[12](
        vec3(.010,.035,.135),vec3(.018,.080,.295),vec3(.037,.135,.46),
        vec3(.039,.209,.65),vec3(.048,.309,.84),vec3(.073,.427,.96),
        vec3(.116,.565,1.),vec3(.215,.704,1.),vec3(.385,.82,1.),
        vec3(.581,.914,1.),vec3(.785,.977,1.),vec3(.953,1.,1.));
    return palette[int(clamp(floor(shade+.5),0.,11.))];
}

vec3 disk(vec3 sky,vec2 plane,float radius,float t) {
    vec2 p=floor(plane*vec2(1.,-1.)*(17.4/radius))*.5;
    if(abs(p.x)>37. || abs(p.y)>19.) return sky;
    int frame=int(mod((t-8.3)*46.+Clock.w*54.,160.));
    ivec2 tile=ivec2(frame%16,frame/16);
    ivec2 pixel=ivec2(p*2.)+ivec2(72,48);
    vec4 ink=vec4(0.);
    if(abs(p.x)<36.) ink=texelFetch(Sampler0,tile*ivec2(144,96)+pixel,0);
    if(ink.a>.5 && ink.r<.03) return vec3(0.,1.,3.)/255.;

    // The same inclination and lensed rear edge as blockDisk(). Widen the
    // outer orbits independently of the shadow and the circular light rim.
    float phase=float(frame)*.039269908;
    vec2 local=turn(.19+.033*sin(phase))*p;
    float x=local.x,y=local.y;
    float u=abs(x);
    float bend=8.96/(1.+pow(u/10.62,3.95));
    float nearEdge=.8*exp(-x*x/289.);
    float mid=(nearEdge-bend)*.5;
    float height=.177+.014*sin(phase+.7);
    height-=.036*(1.-smoothstep(3.,12.,u))*(1.-smoothstep(-8.,-4.,y));
    float spread=.5*(bend+nearEdge);
    float reach=35.3;
    float span=height*sqrt(max(0.,reach*reach-x*x));
    float side=abs(y-mid);
    float edge=span+spread-side;
    float radial=length(p);
    float source=ink.r*ink.a;
    float original=source*10.15;
    float body=ink.a;

    if(edge>-.45 && u<reach) {
        // Flow on nested, bent ellipses. The narrow inner streams run
        // through both curved shoulders and meet again at each outer tip.
        float v=(y-mid)/max(.1,span+spread);
        float orbit=length(vec2(x,v*span/height));
        float a=atan(v*span/height,x);
        float winding=a-phase;
        float knot=sin(3.*winding+.34*orbit)+.58*cos(5.*winding-.47*orbit);
        float layer=orbit+.40*knot;
        float strands=exp(-abs(layer-28.6)*.72)+.74*exp(-abs(layer-22.1)*.81)
                     +.63*exp(-abs(layer-15.2)*.75);
        float light=2.30+.78*knot+4.65*strands+.85*cos(1.76*layer+2.*winding);
        // Short arcs follow the inner lanes, including the turn at either end.
        float shoulder=smoothstep(8.5,12.,u)*(1.-smoothstep(21.,27.,u));
        float trail=exp(-abs(layer-18.4-.95*sin(winding*3.))*1.32);
        light+=shoulder*(.52+trail*(3.65+1.7*cos(winding*4.)));
        light+=1.3*smoothstep(10.,24.,orbit);
        float belt=max(.0,light+2.7*exp(-abs(layer-27.6)*.54));
        float extension=smoothstep(8.8,16.,radial);
        float shade=mix(max(original,belt),.73*belt+.27*original,extension);
        shade=max(shade,original*step(.91,source));
        shade+=.68*exp(-abs(radial-9.4)*1.4);
        float outer=smoothstep(-.45,1.2,edge+.27*knot)*(1.-smoothstep(34.,reach,u));
        return mix(sky,blues(shade),max(body,outer));
    }
    return mix(sky,blues(original),body);
}

void main() {
    vec3 d=normalize(ray);
    float z=clamp(dot(d,pole),-1.,1.);
    vec2 xy=vec2(-d.x,dot(d,up));
    float r=acos(z);
    vec2 p=xy*(r/max(length(xy),.0001));
    float t=Clock.x;
    float radius=Clock.z;
    float horizon=exp(-max(d.y,0.)*4.8);
    vec3 high=mix(vec3(.115,.13,.285),vec3(.006,.014,.057),Clock.y);
    high=mix(high,vec3(.21,.445,.79),Peak.x);
    float lamp=Strike.z*exp(-2.9*length(p-Strike.xy*.83));
    lamp+=Strike.z*Clock.w*.62*exp(-3.*length(p+Strike.xy*.71));
    vec3 ordinary=mix(high,Peak.yzw,horizon)+vec3(.19,.39,.83)*lamp;

    // The fracture and the space revealed behind it share the distant sky.
    float dist=tear(d);
    float open=smoothstep(4.4,4.78,Rift.x);
    float inside=coverage(dist)*open;
    float edge=open*(1.-smoothstep(15.,16.,Rift.x))*(1.-Peak.x);
    // Bend the distant star field around the rim, behind the near cloud bank.
    float lens=radius*radius/(r*r+.018);
    vec2 distant=p*(1.-min(.58,.43*lens));
    vec3 space=tint(vec3(.003,.006,.027),vec3(.029,.008,.09),vec3(.004,.044,.105),vec3(.009,.003,.04));
    space+=starfield(distant)+vec3(.08,.19,.43)*lamp;
    space+=Peak.yzw*(1.-smoothstep(.0,.37,d.y))*.67;
    float corona=exp(-abs(r-atan(radius))*7.)*smoothstep(.0,.10,radius);
    space+=vec3(.012,.13,.43)*corona*(1.+Weather.z*.88);
    space+=vec3(.01,.065,.17)*smoothstep(.02,.23,radius)
          *exp(-abs(p.y-.18*p.x)*6.)*exp(-max(0.,r-.76)*12.);
    vec3 sky=mix(ordinary,space,inside);
    float seam=1.-smoothstep(.0008,.004,abs(dist));
    vec3 fissureLight=vec3(.055,.32,1.)*exp(-abs(dist)*39.)+vec3(.67,.95,1.)*seam;
    sky=mix(sky,min(vec3(1.),sky+fissureLight),edge);
    if(radius>.0001 && z>0.) sky=disk(sky,xy/z,radius,Flow.x);
    // Only a broad wash lights the cloud faces. The thin core is attenuated
    // once per bank, just like the stars and the accretion disk.
    float scattered=edge*.38*exp(-abs(dist)*12.);
    sky=clouds(sky,d,p,lamp+scattered);
    if(PulseAge>=0. && PulseAge<2.) {
        float front=abs(r-radius-PulseAge*1.32);
        sky+=vec3(.29,.65,1.)*exp(-front*19.)*Strike.w;
    }
    float wave=abs(r-max(0.,t-(t<20.?11.56:t<35.?21.06:42.37))*1.43);
    if(PulseAge>=2.) sky+=Strike.w*vec3(.28,.58,.89)*(.31+exp(-wave*12.));
    sky=mix(Peak.yzw,sky,smoothstep(-.10,.09,d.y));
    fragColor=vec4(sky,Flow.y);
}
