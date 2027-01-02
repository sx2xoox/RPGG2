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
        if (!any && !pul && dist < 60.0) { vec3 w = q + Cam.xyz, g = (floor(w * 16.0) + 0.5) / 16.0; vec3 an = abs(n); q = mix(g, w, step(0.6, an)) - Cam.xyz; }
        float open = smoothstep(2.0, 12.0, sky) * Mist.w, ndl = dot(n, Sun.xyz), l = leaf ? 0.74 + 0.26 * max(ndl, 0.0) : any ? smoothstep(-0.45, 0.35, ndl) : smoothstep(0.02, 0.28, ndl);
        if (l > 0.0 && Sun.w > 0.01 && open > 0.0) { float e = smoothstep(REACH, REACH - 50.0, max(abs(rel.x), abs(rel.z))); if (e > 0.0) { float v = sunlight(leaf ? q + Sun.xyz * 1.6 : q, Sun.xyz, Opt.x > 1.5 ? 96 : 48); if (leaf) v = 0.38 + 0.62 * v; if (v > 0.0 && dist < 60.0) v *= bodyShade(q, Sun.xyz); l *= mix(1.0, v, e); } } 
        if (any) l = 0.30 + 0.70 * l;
        vec3 sunlit = mix(Dim.rgb, Lit.rgb, l); c *= mix(vec3(Mist.w > 0.5 ? 1.20 : 1.0), mix(vec3(0.92), sunlit, Sun.w), open);
        if (leaf) c *= 1.0 + Lit.rgb * 0.26 * l * pow(max(dot(dir, Sun.xyz), 0.0), 3.0) * Sun.w;
        c *= mix(1.0, mi.g, leaf ? 0.38 : pul ? 0.25 : 0.72);
        if (Zen.w > 0.01 && !any && !leaf && n.y > 0.8 && open > 0.9) {   // 비에 젖은 바닥: 물이 고인 데는 하늘이 비친다
            vec2 w = (floor((rel.xz + Cam.xz) * 16.0) + 0.5) / 16.0; float pool = smoothstep(0.52, 0.66, vnoise(w * 0.32) * 0.7 + vnoise(w * 1.1) * 0.3), fr = 0.10 + 0.75 * pow(1.0 - abs(dir.y), 3.0); c *= 1.0 - 0.20 * Zen.w;
            c = mix(c, mix(Haze.rgb, Zen.rgb, 0.35), Zen.w * fr * mix(0.18, 0.80, pool));
        }
        float b = blk / 15.0, dark = max(night, 1.0 - open); c *= 1.0 + vec3(0.95, 0.48, 0.05) * b * b * dark * (blk >= 15.0 ? 0.15 : 1.0);
        if (Mist.w < 0.5) c *= mix(vec3(0.56, 0.62, 0.74), vec3(1.22, 1.08, 0.90), any ? 0.62 : smoothstep(0.0, 0.85, b));   // 하늘이 없는 곳은 등불 둘레만 밝다
        if (blk >= 15.0) emit = smoothstep(0.42, 0.8, max(c.r, c.g)) * mix(0.22, 0.55, dark);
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
        float far = min(dist, 420.0), k = Mist.z, y0 = -Mist.y, dy = dir.y * far * k, h = Mist.x * exp(-max(y0, -6.0) * k) * (abs(dy) < 1e-3 ? far : far * (1.0 - exp(-dy)) / dy);
        float fog = d > 0.0 ? 1.0 - exp(-max(h - Mist.x * 7.0, 0.0)) : (1.0 - exp(-max(h, 0.0))) * smoothstep(0.30, 0.0, abs(dir.y)) * 0.8; fog = min(fog, 0.90);
        float ph = pow(max(dot(dir, Sun.xyz), 0.0), 5.0), beam = mi.r * Sun.w * Mist.w; vec3 air = Haze.rgb * mix(0.88, 1.0, beam);
        float blue = d > 0.0 ? (1.0 - exp(-max(dist - 24.0, 0.0) * 0.0032)) * Mist.w : 0.0; c = mix(c, mix(Haze.rgb, Zen.rgb, 0.30), blue * 0.62);
        c = mix(c, air, fog); c += Lit.rgb * mix(vec3(0.30, 0.25, 0.17), vec3(0.10, 0.13, 0.20), night) * beam * (0.10 + 1.15 * ph) * (0.25 + 0.75 * (1.0 - exp(-far * (0.006 + Mist.x)))) ;
    }
    fragColor = vec4(c, emit);
}
