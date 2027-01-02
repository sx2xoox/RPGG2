#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D InSampler;
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
float far(vec4 v) { return v.b + v.a / 255.0; }
// 네 칸마다 되풀이되는 결을 네 칸 너비로 고르게 편다. 거리가 다른 이웃은 섞지 않는다.
void main() { ivec2 o = ivec2(gl_FragCoord.xy), m = textureSize(InSampler, 0) - 1; vec4 c = texelFetch(InSampler, o, 0); float d = far(c); vec2 s = vec2(0.0); float w = 0.0; for (int y = -2; y < 2; y++) for (int x = -2; x < 2; x++) { vec4 v = texelFetch(InSampler, clamp(o + ivec2(x, y), ivec2(0), m), 0); float k = 0.002 + max(0.0, 1.0 - abs(far(v) - d) / (d * 0.07 + 0.0015)); s += v.rg * k; w += k; } fragColor = vec4(s / w, c.ba); }
