#version 150
uniform sampler2D Sampler0; // column mass, shadow, grain
uniform sampler2D Sampler1; // original supercell artwork
uniform vec3 Eye;
uniform vec3 CloudTint;
uniform vec3 FogTint;
uniform vec3 BaseTint;
uniform vec3 TopTint;
uniform vec4 Front; // wind, phase strength, opacity, flash
in vec3 ray;
out vec4 fragColor;

// March from the underside of each slab through its stepped columns.
vec3 layer(vec3 sky, vec3 tone, vec2 slope, vec2 offset, float height, float depth,
           float threshold, float proximity) {
    vec2 origin = Eye.xz + offset + slope * height;
    vec2 cell = floor(origin);
    vec2 stride = sign(slope);
    vec2 delta = 1. / max(abs(slope), vec2(.00001));
    vec2 next = mix(fract(origin), 1.-fract(origin), step(vec2(0.),slope)) * delta;
    float entry = 0., wall = 0., previousMass = -1.;
    for(int i=0; i<8; i++) {
        vec3 data = texelFetch(Sampler0,ivec2(mod(cell,256.)),0).rgb;
        float mass = data.r - threshold;
        float exitHeight = min(next.x,next.y);
        float bottom = depth*(1.-ceil(clamp(mass*3.8,0.,1.)*6.)/6.);
        if(mass>0. && bottom<exitHeight) {
            float face = entry>bottom+.0001 ? wall : 0.;
            // Shade interior steps instead of tracing a bright grid between columns.
            float exposed = face*(1.-smoothstep(-.04,.12,previousMass));
            float edge = max(exposed,1.-smoothstep(.015,.17,mass));
            float shade = floor(clamp(.35+face*.09+.20*data.b-.30*data.g,0.,1.)*8.)/8.;
            vec3 body = tone*(.77+.93*shade-.39*proximity);
            // The old sprite colors exposed edges only. No screen-aligned overlay.
            vec3 art = texture(Sampler1,fract((cell+.5)/64.)).rgb;
            vec3 silver = (.04+art*.86)*CloudTint;
            body += silver*edge*edge*(.68-.24*proximity);
            body += vec3(.64,.85,1.)*Front.w*(.012+.23*edge*edge);
            return mix(sky,body,.88+.1*proximity);
        }
        if(exitHeight>=depth) break;
        previousMass=mass;
        entry=exitHeight;
        if(next.x<next.y) {
            cell.x+=stride.x; next.x+=delta.x; wall=.83;
        } else {
            cell.y+=stride.y; next.y+=delta.y; wall=.55;
        }
    }
    return sky;
}

void main() {
    vec3 d = normalize(ray);
    vec2 slope = d.xz/max(.045,d.y);
    float h=Eye.y;
    float wind = -Front.x/8.;
    // Same phase gradient and optical weights as the legacy supercell banks.
    float t=Front.y;
    float light=(1.-(.33+.60*t))*(1.-(.13+.78*t))*(1.-.64*t*t);
    vec3 gradient=mix(BaseTint,TopTint,smoothstep(.23,1.,d.y));
    // Early phases pick up diffuse daylight. As the banks overlap the
    // dark blue of the supercell takes over, even directly overhead.
    vec3 tone=mix(CloudTint*vec3(.068,.142,.224),gradient,light);
    tone=mix(tone,BaseTint,.41*light);
    // Even the sparsest texels have a moving upper deck. At shallow angles
    // sample its underside directly rather than exhausting the traversal.
    vec2 high=vec2(153.,87.)+wind*vec2(3.3,.36);
    vec2 cell=floor(Eye.xz+high+slope*(h+7.));
    vec3 data=texelFetch(Sampler0,ivec2(mod(cell,256.)),0).rgb;
    float relief=floor((.76*data.r+.24*data.b)*10.)*.1;
    vec3 sky=tone*(1.30-.60*relief-.18*data.g);
    sky+=CloudTint*(1.-smoothstep(.18,.46,relief))*.055;
    sky=layer(sky,tone,slope,high,h+7.,1.4,.43,.0);
    sky=layer(sky,tone,slope,vec2(42.,111.)+wind*vec2(5.3,1.6),h,2.2,.515,.48);
    sky=layer(sky,tone,slope,vec2(91.,13.)+wind*vec2(7.6,1.05),h*.64,2.8,.61-.045*t,1.);
    fragColor=vec4(mix(FogTint,sky,smoothstep(.025,.31,d.y)),Front.z);
}
