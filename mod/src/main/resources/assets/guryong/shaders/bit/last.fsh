#version 330
#extension GL_ARB_separate_shader_objects : require
#include <guryong:bit.glsl>
#include <guryong:sky.glsl>
#include <guryong:trace.glsl>
uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
uniform sampler2D NearSampler;
uniform sampler2D WideSampler;
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
vec3 wave(vec2 p, float t) { vec2 g = vec2(0.0); g += vec2(0.8, 0.6) * cos(dot(p, vec2(0.8, 0.6)) * 1.3 + t * 1.1) * 0.5; g += vec2(-0.5, 0.86) * cos(dot(p, vec2(-0.5, 0.86)) * 2.3 + t * 1.5) * 0.42; g += vec2(0.2, -0.98) * cos(dot(p, vec2(0.2, -0.98)) * 4.1 + t * 2.1) * 0.3; g += vec2(vnoise(p * 1.1 + t * 0.35) - 0.5, vnoise(p * 1.1 + 40.0 - t * 0.3) - 0.5) * 1.5; return normalize(vec3(-g.x * 0.045, 1.0, -g.y * 0.045)); }
vec4 mirror(vec3 p, vec3 r) {
    float t = 0.35, last = 0.0;
    for (int i = 0; i < 30; i++) { vec3 q = p + r * t; vec4 h = Vp * vec4(q, 1.0); if (h.w <= 0.05) break; vec2 uv = h.xy / h.w * 0.5 + 0.5; if (uv.x < 0.0 || uv.y < 0.0 || uv.x > 1.0 || uv.y > 1.0) break;
        float d = texture(DepthSampler, uv).r; if (d > 0.0) { float a = length(unproject(uv, d)), b = length(q); if (b > a && b - a < 0.6 + t * 0.32) { for (int k = 0; k < 4; k++) { float m = (last + t) * 0.5; vec3 z = p + r * m; vec4 e = Vp * vec4(z, 1.0); vec2 u = e.xy / e.w * 0.5 + 0.5; float f = texture(DepthSampler, u).r; if (f > 0.0 && length(z) > length(unproject(u, f))) { t = m; uv = u; } else last = m; } vec2 ed = smoothstep(vec2(0.0), vec2(0.09), uv) * smoothstep(vec2(0.0), vec2(0.09), 1.0 - uv); return vec4(texture(InSampler, uv).rgb, ed.x * ed.y); } }
        last = t; t *= 1.22; t += 0.1; }
    return vec4(0.0);
}
void main() {
    vec2 at = texCoord, asp = vec2(float(textureSize(InSampler, 0).x) / float(textureSize(InSampler, 0).y), 1.0);
    for (int i = 0; i < 4; i++) { vec4 m = Wave[i * 2]; if (m.w <= 0.0) break; vec4 h = Vp * vec4(m.xyz, 1.0); if (h.w < 0.3) continue; vec2 v = (texCoord - (h.xy / h.w * 0.5 + 0.5)) * asp; float r = length(v) + 1e-4, g = m.w / h.w, k = (r - g) / (0.05 + g * 0.22); at -= v / r / asp * exp(-k * k) * Wave[i * 2 + 1].x * sign(k + 0.2); }
    vec4 s = texture(InSampler, at); float soft = Body[3].w;
    if (soft > 0.01) { float z = texture(DepthSampler, texCoord).r, far = z > 0.0 ? length(unproject(texCoord, z)) : 400.0, k = soft * clamp((far - Body[5].w - 1.2) / 14.0, 0.0, 1.0) * 0.0085; if (k > 0.0006) { vec3 a = s.rgb; float w = 1.0; for (int i = 1; i < 22; i++) { float t = float(i) * 2.39996, r = sqrt(float(i) / 21.0); vec2 u = texCoord + vec2(cos(t), sin(t)) / asp * r * k; float y = texture(DepthSampler, u).r; if (y > 0.0 && length(unproject(u, y)) < Body[5].w + 1.2) continue; vec3 e = texture(InSampler, u).rgb; float q = 1.0 + 2.5 * max(max(e.r, e.g) - 0.75, 0.0); a += e * q; w += q; } s.rgb = a / w; } }
    vec3 c = s.rgb, dir = eyeDir(texCoord); float d = texture(DepthSampler, texCoord).r;
    if (d > 0.0 && Opt.w < 0.5) {   // 물: 바닥이 물 높이보다 낮으면 그 위로 눈길이 물낯을 지난다
        vec3 q = unproject(texCoord, d); float lv = cell(ivec2(floor(q.xz + Cam.xz))).b - Cam.y;
        if (lv > -400.0 && q.y < lv - 0.015 && lv < -0.02 && max(abs(q.x), abs(q.z)) < REACH) {
            float t = lv / q.y; vec3 p = q * t; float way = length(p), deep = length(q - p), same = cell(ivec2(floor(p.xz + Cam.xz))).b - Cam.y;
            if (abs(same - lv) < 0.3) {
                vec2 w = (floor((p.xz + Cam.xz) * 16.0) + 0.5) / 16.0; vec3 n = wave(w, Cam.w * 0.8); n = normalize(mix(vec3(0, 1, 0), n, smoothstep(170.0, 20.0, way))); vec3 r = reflect(dir, n); r.y = abs(r.y); float fr = 0.05 + 0.80 * pow(1.0 - max(dot(-dir, n), 0.0), 3.2);
                vec3 sk = skyColor(r, false); if (Opt.x > 1.5) { vec4 m = mirror(p + vec3(0, 0.03, 0), r); sk = mix(sk, m.rgb, m.a); }
                float lit = Sun.w > 0.02 ? sunlight(p + vec3(0, 0.05, 0), Sun.xyz, 40) : 0.0;
                c *= mix(vec3(1.0), vec3(0.50, 0.66, 0.68), 1.0 - exp(-deep * 0.35)); c = mix(c, sk, fr);
                c += Lit.rgb * lit * Sun.w * smoothstep(0.985, 0.998, max(dot(r, Sun.xyz), 0.0)) * mix(0.75, 0.4, Dim.w);
                float shore = smoothstep(0.55, 0.05, lv - q.y) * step(0.0, sin((lv - q.y) * 26.0 - Cam.w * 1.4 + vnoise(w * 1.3) * 4.0)); c = mix(c, mix(vec3(0.95, 0.97, 0.94), vec3(0.35, 0.42, 0.55), Dim.w), shore * 0.34 * smoothstep(70.0, 20.0, way)); c = mix(c, Haze.rgb * 0.94, clamp((1.0 - exp(-max(murk(dir, way) - Mist.x * 7.0, 0.0))) * (1.0 - 0.5 * fr), 0.0, 0.9));
            }
        }
    }
    vec3 glow = texture(NearSampler, texCoord).rgb * 0.75 + texture(WideSampler, texCoord).rgb * 0.95; c += glow / (1.0 + 0.5 * glow) * (1.0 - 0.55 * min(c, 1.0));
    // 색 다듬기: 기운, 채도, 밝은 곳은 부드럽게 눌러 날아가지 않게
    c *= Tone.rgb * (1.0 + 0.30 * Dim.w); float g = dot(c, vec3(0.30, 0.59, 0.11)); c = max(mix(vec3(g), c, Tone.w), 0.0); c = mix(c, c * c * (3.0 - 2.0 * min(c, 1.0)), 0.22); vec3 over = max(c - 0.78, 0.0); c = min(c, 0.78) + over / (1.0 + over * 2.6);
    vec2 v = texCoord * 2.0 - 1.0; c *= 1.0 - 0.13 * smoothstep(0.7, 1.95, dot(v, v));
    fragColor = vec4(c, 1.0);
}
