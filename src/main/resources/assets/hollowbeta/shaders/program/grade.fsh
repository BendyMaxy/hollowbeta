#version 150

uniform sampler2D DiffuseSampler;

uniform vec2 OutSize;
uniform float Time;
uniform float Saturation;
uniform vec3 Tint;
uniform float Contrast;
uniform float Aberration;
uniform float Grain;
uniform float Wobble;
uniform float Vignette;
uniform float Posterize;

in vec2 texCoord;
out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec2 uv = texCoord;
    float sway = sin(uv.y * 9.0 + Time * 12.5664) * sin(uv.y * 2.3 - Time * 6.2832);
    uv.x += sway * Wobble;
    vec2 c = uv - 0.5;
    float r2 = dot(c, c);
    vec2 off = c * r2 * Aberration;
    float cr = texture(DiffuseSampler, uv + off).r;
    float cg = texture(DiffuseSampler, uv).g;
    float cb = texture(DiffuseSampler, uv - off).b;
    vec3 col = vec3(cr, cg, cb);
    float luma = dot(col, vec3(0.299, 0.587, 0.114));
    col = mix(vec3(luma), col, Saturation);
    col = (col - 0.5) * Contrast + 0.5;
    col *= Tint;
    if (Posterize > 1.0) {
        col = floor(col * Posterize + 0.5) / Posterize;
    }
    float n = hash(uv * OutSize + vec2(Time * 97.0, Time * 53.0));
    col += (n - 0.5) * Grain;
    col *= 1.0 - Vignette * smoothstep(0.25, 0.85, length(c));
    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
