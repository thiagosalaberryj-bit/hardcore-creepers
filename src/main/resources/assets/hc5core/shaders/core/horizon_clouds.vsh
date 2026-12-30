#version 150
#moj_import <fog.glsl>

in vec3 Position;
in vec2 UV0;
in vec4 Color;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 StepCorrection;
uniform int FogShape;
out vec3 ray;
out vec2 uv;
out vec4 tint;
out float distanceToEye;

void main() {
    vec4 eye = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * (StepCorrection * eye);
    // Remove the camera rotation while retaining cloud drift, translation and nonuniform scale.
    mat3 rotation = mat3(normalize(ModelViewMat[0].xyz), normalize(ModelViewMat[1].xyz), normalize(ModelViewMat[2].xyz));
    ray = transpose(rotation) * eye.xyz;
    uv = UV0;
    tint = Color;
    distanceToEye = fog_distance(eye.xyz, FogShape);
}
