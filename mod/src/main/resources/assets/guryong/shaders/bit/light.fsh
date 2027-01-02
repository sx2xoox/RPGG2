#version 330
#extension GL_ARB_separate_shader_objects : require
#include <guryong:bit.glsl>
#include <guryong:trace.glsl>
#include <guryong:sky.glsl>
uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
uniform sampler2D MistSampler;
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
float dep(vec2 uv) { return texture(DepthSampler, uv).r; }
float lum(vec3 c) { return dot(c, vec3(0.30, 0.59, 0.11)); }
// 이웃 도트의 밝기. 같은 면이 아니면 음수
float dotAt(vec3 p, vec3 n) { vec4 h = Vp * vec4(p, 1.0); if (h.w < 0.05) return -1.0; vec2 uv = h.xy / h.w * 0.5 + 0.5; if (uv != clamp(uv, 0.0, 1.0)) return -1.0; float d = dep(uv); if (d <= 0.0 || abs(dot(unproject(uv, d) - p, n)) > 0.04 + length(p) * 0.003) return -1.0; return lum(texture(InSampler, uv).rgb); }
// 도트의 밝고 어두움을 높낮이로 읽어 면을 기울인다: 밝은 데는 솟고 줄눈은 팬다
vec3 relief(vec3 p, vec3 n, float k) {
    vec3 a = abs(n), t = a.y > 0.9 ? vec3(1, 0, 0) : normalize(cross(vec3(0, 1, 0), n)), b = cross(n, t); float x0 = dotAt(p - t * 0.03125, n), x1 = dotAt(p + t * 0.03125, n), y0 = dotAt(p - b * 0.03125, n), y1 = dotAt(p + b * 0.03125, n);
    float gx = min(x0, x1) < 0.0 ? 0.0 : (x1 - x0) / (x1 + x0 + 0.05), gy = min(y0, y1) < 0.0 ? 0.0 : (y1 - y0) / (y1 + y0 + 0.05); return normalize(n - (t * gx + b * gy) * k);
}
// 지붕 아래 얼마나 깊이 들어와 있나: 네 쪽으로 세 칸 떨어진 데도 지붕이 덮였는지 본다
float lid(vec2 p, float y) { vec2 b = p - 0.5, f = smoothstep(0.0, 1.0, fract(b)); ivec2 c = ivec2(floor(b)); vec4 h = step(vec4(y), vec4(cell(c).g, cell(c + ivec2(1, 0)).g, cell(c + ivec2(0, 1)).g, cell(c + ivec2(1, 1)).g)); return mix(mix(h.x, h.y, f.x), mix(h.z, h.w, f.x), f.y); }
float indoor(vec3 q) { vec2 p = q.xz + Cam.xz; float y = q.y + Cam.y + 0.3, o = lid(p, y); if (o <= 0.0) return 0.0; return o * (lid(p + vec2(3, 0), y) + lid(p - vec2(3, 0), y) + lid(p + vec2(0, 3), y) + lid(p - vec2(0, 3), y)) * 0.25; }
void main() {
    vec4 s = texture(InSampler, texCoord); float d = dep(texCoord), emit = 0.0, dist = 1e4; vec3 c = s.rgb, dir = eyeDir(texCoord), rel = dir * 420.0; vec2 px = 1.0 / vec2(textureSize(InSampler, 0)), mi = texture(MistSampler, texCoord).rg; float night = Dim.w;
    if (d > 0.0) {
        rel = unproject(texCoord, d); dist = length(rel);
        float dr = dep(texCoord + vec2(px.x, 0)), dl = dep(texCoord - vec2(px.x, 0)), du = dep(texCoord + vec2(0, px.y)), dd = dep(texCoord - vec2(0, px.y));
        vec3 ax = unproject(texCoord + vec2(px.x, 0), dr) - rel, bx = rel - unproject(texCoord - vec2(px.x, 0), dl), ay = unproject(texCoord + vec2(0, px.y), du) - rel, by = rel - unproject(texCoord - vec2(0, px.y), dd);
        vec3 n = normalize(cross(dot(ax, ax) < dot(bx, bx) ? ax : bx, dot(ay, ay) < dot(by, by) ? ay : by)); if (dot(n, dir) > 0.0) n = -n;
        int code = int(s.a * 255.0 + 0.5); bool any = code == 255, paper = code == 250, leaf = code >= 240 && code < 248, pul = code == 248 || code == 249 || code == 251; if (pul) n = vec3(0.0, 1.0, 0.0); float blk = any || paper ? 0.0 : pul ? float(code - 248) * 4.0 + 1.0 : leaf ? float(code - 240) * 2.0 : float(code & 15), sky = any || leaf || pul ? 14.0 : paper ? 10.0 : float(code >> 4);
        vec3 q = rel + n * (0.05 + dist * 0.0012); vec4 own = cell(ivec2(floor(q.xz + Cam.xz)));
        if (any && q.y + Cam.y < own.g) sky = 4.0;
        // 그림자도 도트 한 칸 크기로 끊는다
        vec3 nb = n, tc = rel; float near = smoothstep(46.0, 22.0, dist);
        if (!any && !pul && dist < 60.0) { vec3 w = q + Cam.xyz, g = (floor(w * 32.0) + 0.5) / 32.0; vec3 an = abs(n); q = mix(g, w, step(0.6, an)) - Cam.xyz; tc = max(an.x, max(an.y, an.z)) > 0.9 ? q - n * (0.05 + dist * 0.0012) : rel; }
        if (Opt.x > 1.5 && !any && !leaf && !pul && blk < 15.0 && near > 0.0) nb = relief(tc, n, 1.5 * near);
        float open = smoothstep(2.0, 12.0, sky) * Mist.w, ndl = dot(n, Sun.xyz), l = leaf ? 0.74 + 0.26 * max(ndl, 0.0) : any ? smoothstep(-0.45, 0.35, ndl) : smoothstep(0.02, 0.28, ndl);
        if (l > 0.0 && Sun.w > 0.01 && open > 0.0) { float e = smoothstep(REACH, REACH - 50.0, max(abs(rel.x), abs(rel.z))); if (e > 0.0) { float v = sunlight(leaf ? q + Sun.xyz * 1.6 : q, Sun.xyz, Opt.x > 1.5 ? 96 : 48); if (leaf) v = 0.38 + 0.62 * v; if (v > 0.0 && dist < 60.0) v *= bodyShade(q, Sun.xyz); l *= mix(1.0, v, e); } } 
        if (any) l = 0.30 + 0.70 * l;
        if (leaf) c *= mix(vec3(1.10, 1.08, 0.94), vec3(0.74, 0.82, 0.88), smoothstep(0.0, 5.0, own.r - q.y - Cam.y));   // 나무는 위가 밝고 속이 짙다
        if (!any && !leaf && !paper && open > 0.5 && (pul || n.y > 0.8) && c.g > c.r * 1.04 && c.g > c.b * 1.3) { vec2 w = (rel.xz + Cam.xz) * 0.0122718463; float v = sin(w.x * 3.0 + sin(w.y * 5.0) * 1.6) * sin(w.y * 4.0 + sin(w.x * 7.0) * 1.3) + 0.5 * sin(w.x * 13.0 + 2.0 * sin(w.y * 11.0)) * sin(w.y * 17.0); c *= mix(vec3(0.90, 1.0, 0.92), vec3(1.16, 1.05, 0.84), smoothstep(-0.8, 0.8, v)); }
        float lean = dot(nb, Sun.xyz) - dot(n, Sun.xyz); vec3 raw = s.rgb;
        float room = Mist.w > 0.5 && dist < 60.0 ? smoothstep(0.45, 1.0, indoor(rel + n * 0.35)) : 0.0; vec3 shade = mix(Dim.rgb, vec3(0.98, 0.90, 0.78), room * (1.0 - 0.75 * night));
        vec3 sunlit = mix(shade * clamp(1.0 + 0.5 * (nb.y - n.y) + 0.25 * lean, 0.7, 1.25), Lit.rgb * clamp(1.0 + 1.1 * lean, 0.55, 1.5), l); c *= mix(vec3(Mist.w > 0.5 ? mix(vec3(1.36, 1.25, 1.08), vec3(1.15), night) : vec3(1.0)), mix(vec3(0.92), sunlit, Sun.w), open);
        if (leaf) c *= 1.0 + Lit.rgb * 0.26 * l * pow(max(dot(dir, Sun.xyz), 0.0), 3.0) * Sun.w;
        c *= mix(1.0, mi.g, leaf ? 0.38 : pul ? 0.25 : 0.72);
        if (Zen.w > 0.01 && !any && !leaf && n.y > 0.8 && open > 0.9) {   // 비에 젖은 바닥: 물이 고인 데는 하늘이 비친다
            vec2 w = (floor((rel.xz + Cam.xz) * 16.0) + 0.5) / 16.0; float pool = smoothstep(0.52, 0.66, vnoise(w * 0.32) * 0.7 + vnoise(w * 1.1) * 0.3), fr = 0.10 + 0.75 * pow(1.0 - abs(dir.y), 3.0); c *= 1.0 - 0.20 * Zen.w;
            c = mix(c, mix(Haze.rgb, Zen.rgb, 0.35), Zen.w * fr * mix(0.18, 0.80, pool));
        }
        float hi = max(raw.r, max(raw.g, raw.b)), sat = (hi - min(raw.r, min(raw.g, raw.b))) / max(hi, 0.02);
        if (!any && !leaf && !pul && !paper && Sun.w > 0.02 && open > 0.5) {   // 돌과 기와의 윤기
            float gl = max(smoothstep(0.42, 0.12, sat) * 0.55, Zen.w * 0.9), sp = pow(max(dot(nb, normalize(Sun.xyz - dir)), 0.0), mix(26.0, 70.0, Zen.w)); c += Lit.rgb * (0.06 + raw) * sp * gl * l * Sun.w * open * 1.5;
        }
        if (any) {   // 사람 가장자리에 맺히는 볕
            vec2 e = px * clamp(26.0 / dist, 1.0, 4.0); float gap = 0.0; for (int i = 0; i < 4; i++) { vec2 o = i == 0 ? vec2(e.x, 0) : i == 1 ? vec2(-e.x, 0) : i == 2 ? vec2(0, e.y) : vec2(0, -e.y); float z = dep(texCoord + o); gap = max(gap, z <= 0.0 ? 1.0 : smoothstep(0.7, 1.8, length(unproject(texCoord + o, z)) - dist)); }
            c += (0.10 + raw) * mix(Zen.rgb * 0.5 + Dim.rgb * 0.2, Lit.rgb, l * Sun.w) * gap * mix(0.16, 0.50, l) * mix(0.5, 1.0, open) * smoothstep(50.0, 20.0, dist);
        }
        float b = blk / 15.0 * (1.0 + 0.035 * sin(Cam.w * 7.0 + floor(rel.x + Cam.x) * 0.3) * sin(Cam.w * 3.1)), dark = max(night, 1.0 - open); c *= 1.0 + vec3(0.95, 0.48, 0.05) * b * b * dark * (blk >= 15.0 ? 0.15 : 1.0);
        if (Mist.w < 0.5) c *= mix(vec3(0.56, 0.62, 0.74), vec3(1.22, 1.08, 0.90), any ? 0.62 : smoothstep(0.0, 0.85, b));   // 하늘이 없는 곳은 등불 둘레만 밝다
        if (blk >= 15.0) emit = smoothstep(0.42, 0.8, max(c.r, c.g)) * mix(0.22, 0.55, dark);
        vec3 alb = raw / (0.22 + 0.78 * max(sky / 14.0 * (1.0 - 0.75 * night) * (Mist.w > 0.5 ? 1.0 : 0.5), blk / 15.0)), sum = vec3(0.0);
        for (int i = 0; i < 12; i++) { vec4 m = Lamp[i * 2]; if (m.w <= 0.0) break; vec3 to = m.xyz - rel; float d2 = dot(to, to), r2 = m.w * m.w; if (d2 > r2) continue; vec4 k = Lamp[i * 2 + 1]; float a = 1.0 - d2 / r2; sum += k.rgb * k.w * a * a * (leaf || pul || any ? 0.75 : 0.25 + 0.75 * max(dot(nb, to) / sqrt(d2 + 0.04), 0.0)); }
        c += min(alb, 0.9) * sum / (1.0 + 1.1 * lum(sum)) * (any ? 0.55 : 1.0);
        if (paper && night < 1.0 && Mist.w > 0.5) {   // 낮의 방 안: 창호지가 바깥빛을 머금는다
            bool deep = true; for (int i = 1; i < 6 && deep; i++) { vec4 h = cell(ivec2(floor((rel + n * (0.3 + float(i) * 0.9)).xz + Cam.xz))); deep = h.g > q.y + Cam.y; }
            if (deep) { c = mix(c, mix(vec3(0.98, 0.91, 0.76), Lit.rgb * 0.85, 0.35) * (0.45 + 0.55 * lum(raw) / 0.55), 0.62 * (1.0 - night)); emit = max(emit, 0.20 * (1.0 - night)); }
        }
        if (paper && night > 0.0) {   // 집마다 불 켠 데가 다르고, 밤이 깊으면 하나둘 꺼진다
            vec3 w = floor((rel + Cam.xyz - n * 0.3) / vec3(11.0, 7.0, 11.0)); float h = fract(sin(dot(w, vec3(12.9898, 78.233, 37.719))) * 43758.5453), on = step(h, mix(0.9, 0.5, smoothstep(0.75, 0.98, -Orb.y))) * smoothstep(0.15, 0.55, night);
            c = mix(c, vec3(1.0, 0.70, 0.37) * (0.80 + 0.12 * fract(h * 7.0)), on * 0.9); emit = max(emit, on * 0.55);
        }
        // 붓으로 그은 가장자리: 앞뒤로 크게 벌어진 곳에만
        float z = dist, zr = length(ax), step2 = max(max(length(unproject(texCoord + vec2(px.x, 0), dr)), length(unproject(texCoord - vec2(px.x, 0), dl))), max(length(unproject(texCoord + vec2(0, px.y), du)), length(unproject(texCoord - vec2(0, px.y), dd)))) - z;
        if (!leaf && !pul) c *= 1.0 - 0.42 * smoothstep(1.2 + z * 0.05, 3.5 + z * 0.12, step2) * smoothstep(90.0, 30.0, z);
    } else emit = pow(max(dot(dir, Orb.xyz), 0.0), 900.0) * 0.5 * Lit.w;
    // 안개와 먼 빛
    if (Opt.w < 0.5) {
        float far = min(dist, 420.0), h = murk(dir, far);
        float fog = d > 0.0 ? 1.0 - exp(-max(h - Mist.x * 7.0, 0.0)) : (1.0 - exp(-max(h, 0.0))) * smoothstep(0.30, 0.0, abs(dir.y)) * 0.8; fog = min(fog, 0.90);
        float ph = pow(max(dot(dir, Sun.xyz), 0.0), 5.0), beam = mi.r * Sun.w * Mist.w; vec3 air = Haze.rgb * mix(0.88, 1.0, beam);
        float blue = d > 0.0 ? (1.0 - exp(-max(dist - 24.0, 0.0) * 0.0032)) * Mist.w : 0.0; c = mix(c, mix(Haze.rgb, Zen.rgb, 0.30), blue * 0.62);
        c = mix(c, air, fog); c += Lit.rgb * mix(vec3(0.30, 0.25, 0.17), vec3(0.10, 0.13, 0.20), night) * beam * (0.10 + 1.15 * ph) * (0.25 + 0.75 * (1.0 - exp(-far * (0.006 + Mist.x)))) ;
    }
    fragColor = vec4(c, emit);
}
