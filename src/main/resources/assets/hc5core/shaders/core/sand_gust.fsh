#version 150
uniform vec4 Gust; // seconds, opacity, aspect ratio, particle density
in vec2 uv;
out vec4 fragColor;

float hash(vec2 p) {
    vec3 q = fract(p.xyx * vec3(.1031,.1030,.0973));
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}

float noise2d(vec2 p) {
    vec2 a = floor(p), f = fract(p);
    f = f*f*(3.0-2.0*f);
    return mix(mix(hash(a), hash(a+vec2(1,0)), f.x),
               mix(hash(a+vec2(0,1)), hash(a+vec2(1,1)), f.x), f.y);
}

// Pixel runs share a row speed so their square tips and broken tails travel together.
float gustLine(vec2 pixel, float time, float spacing, float speed, float maxLength) {
    float row = floor(pixel.y);
    float drift = speed * (.78 + .44 * hash(vec2(row,91)));
    float x = pixel.x - floor(time*drift) + floor(hash(vec2(row,22))*spacing);
    float seed = hash(vec2(floor(x/spacing),row));
    float lengthPx = 1.0 + floor(maxLength*hash(vec2(row,seed)));
    float tail = floor(mod(x,spacing));
    if (seed < .63 || tail >= lengthPx) return 0.0;
    return tail >= lengthPx-2.0 ? .88 : (tail >= lengthPx*.42 ? .56 : .28);
}

void main() {
    float t = Gust.x;
    // Square pixels at any aspect ratio. The haze and the bright grains use the same grid.
    vec2 pixel = floor((uv-.5)*vec2(Gust.z,1.0)*144.0);
    vec2 p = pixel/144.0;
    float bend = .12*p.x + .028*sin(5.0*p.x-2.5*t+3.0*p.y);
    p.y -= bend;
    float bank = noise2d(p*vec2(2.6,6.0)-vec2(1.85*t,.18*t));
    float dust = noise2d(p*vec2(8.0,22.0)-vec2(7.2*t,.42*t));
    float shade = floor(6.0*(.68*bank+.32*dust)) / 5.0;
    float edge = smoothstep(.18,.74,length(uv-.5));
    float opacity = .18 + .54*shade + .14*edge;
    vec3 sand = mix(vec3(.62,.34,.13),vec3(1.0,.82,.48),shade);
    if (Gust.w > 0.0) {
        pixel.y -= floor(144.0*bend);
        float gust = gustLine(pixel,t,86.0,176.0,23.0);
        float grit = gustLine(pixel+vec2(0,307),t,24.0,112.0,2.0);
        float highlight = Gust.w*max(gust,grit*.74);
        sand = mix(sand,vec3(1.0,.94,.71),highlight);
        opacity += highlight*.47;
    }
    fragColor = vec4(sand,min(opacity,.93)*Gust.y);
}
