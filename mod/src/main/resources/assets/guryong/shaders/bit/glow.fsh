#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D InSampler;
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
// 빛나는 것만 골라 줄인다. 알파에는 빛 입히기가 적어 둔 세기와, 그 위에 덧그린 이펙트의 진하기가 들어 있다.
void main() { vec2 p = 1.0 / vec2(textureSize(InSampler, 0)); vec3 s = vec3(0.0); for (int y = 0; y < 2; y++) for (int x = 0; x < 2; x++) { vec4 v = texture(InSampler, texCoord + (vec2(x, y) * 2.0 - 1.0) * p); float l = max(v.r, max(v.g, v.b)); s += v.rgb * v.a * smoothstep(0.45, 0.95, l); } fragColor = vec4(s * 0.25, 1.0); }
