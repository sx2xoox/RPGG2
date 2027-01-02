#ifndef GURYONG_TRACE_GLSL
#define GURYONG_TRACE_GLSL
// 칸마다 꼭대기·밑면·물 높이를 적은 지도. 이 위로 빛이 온 길을 되짚어 그림자를 얻는다.
uniform sampler2D MapSampler;
const float REACH = 232.0;
vec4 cell(ivec2 c) { return texelFetch(MapSampler, c & 511, 0); }
float sunlight(vec3 p, vec3 dir, int steps) {
    vec2 o = p.xz + Cam.xz; float y = p.y + Cam.y; ivec2 c = ivec2(floor(o)); ivec2 st = ivec2(sign(dir.xz)); vec2 inv = 1.0 / max(abs(dir.xz), vec2(1e-4)), f = o - vec2(c), tm = mix(f, 1.0 - f, step(0.0, dir.xz)) * inv; float t = 0.0, l = 1.0;
    for (int i = 0; i < steps; i++) {
        float t1 = min(tm.x, tm.y), y0 = y + dir.y * t, y1 = y + dir.y * t1; if (y0 > Opt.z || t > 150.0) break;
        vec4 h = cell(c); bool own = i == 0 && y > h.g - 0.02;
        if (!own && y0 < h.r - 0.03 && y1 > h.g - 1.0) { if (h.a > 0.5) { l *= 0.62; if (l < 0.2) return 0.16; } else return 0.0; }
        t = t1; if (tm.x < tm.y) { tm.x += inv.x; c.x += st.x; } else { tm.y += inv.y; c.y += st.y; }
    }
    return l;
}
// 사람과 짐승은 지도에 없으니 길쭉한 공으로 어림한다.
float bodyShade(vec3 p, vec3 dir) {
    float l = 1.0; int n = int(Opt.y);
    for (int i = 0; i < n; i++) { vec4 a = Body[i * 2]; vec3 r = vec3(a.w, Body[i * 2 + 1].x, a.w), q = (p - a.xyz) / r, v = dir / r; float c = dot(q, q); if (c < 1.35) continue; float b = dot(q, v); if (b > 0.0) continue; float k = c - b * b / dot(v, v); l = min(l, smoothstep(0.80, 1.05, k)); }
    return l;
}
#endif
