#version 150
#moj_import <fog.glsl>
#moj_import <hc5core:horizon_rift.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform vec4 FogColor;
uniform float FogStart;
uniform float FogEnd;
in vec3 ray;
in vec2 uv;
in vec4 tint;
in float distanceToEye;
out vec4 fragColor;

void main() {
    float outside = 1.0 - coverage(tear(normalize(ray)));
    if (outside <= 0.001) discard;
    vec4 cloud = tint * ColorModulator * texture(Sampler0, uv);
    if (cloud.a < 0.1) discard;
    fragColor = linear_fog(cloud, distanceToEye, FogStart, FogEnd, FogColor);
    fragColor.a *= outside;
}
