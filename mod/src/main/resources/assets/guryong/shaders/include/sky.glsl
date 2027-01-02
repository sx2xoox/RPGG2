#ifndef GURYONG_SKY_GLSL
#define GURYONG_SKY_GLSL
float hash21(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float vnoise(vec2 p) { vec2 i = floor(p), f = p - i; f = f * f * (3.0 - 2.0 * f); return mix(mix(hash21(i), hash21(i + vec2(1, 0)), f.x), mix(hash21(i + vec2(0, 1)), hash21(i + vec2(1, 1)), f.x), f.y); }
float fbm(vec2 p, int n) { float s = 0.0, a = 0.5; for (int i = 0; i < n; i++) { s += a * vnoise(p); p = mat2(1.6, 1.2, -1.2, 1.6) * p; a *= 0.5; } return s; }
// 봉우리가 뾰족하게 선 능선. 원 위의 무늬라 한 바퀴를 돌아도 이어진다.
float ridge(vec2 a, float k, float seed) { vec2 p = a * k + seed; float big = smoothstep(0.15, 0.85, vnoise(p)), s = 0.0, w = 0.5; vec2 q = p * 2.3 + 9.0; for (int i = 0; i < 5; i++) { float n = 1.0 - abs(vnoise(q) * 2.0 - 1.0); s += n * w; q = mat2(1.7, 1.1, -1.1, 1.7) * q + 3.1; w *= 0.48; } return big * (0.25 + 0.75 * s) + s * 0.16; }
vec3 skyColor(vec3 d, bool rich) {
    float up = max(d.y, 0.0), day = Lit.w, night = Dim.w, dusk = Haze.w, rain = Zen.w; vec3 hor = Haze.rgb;
    vec3 c = mix(hor, Zen.rgb, 1.0 - exp(-up * 3.4));
    vec2 a = normalize(d.xz + vec2(1e-5)), s = normalize(Orb.xz + vec2(1e-5)); float side = dot(a, s) * 0.5 + 0.5;
    c = mix(c, mix(vec3(0.95, 0.60, 0.38), vec3(0.66, 0.44, 0.52), smoothstep(0.0, 0.42, up)), dusk * side * side * exp(-up * 2.4) * 0.85);
    float sd = max(dot(d, Orb.xyz), 0.0), md = max(dot(d, -Orb.xyz), 0.0), clear = 1.0 - rain * 0.85;
    vec3 sunc = mix(vec3(1.0, 0.93, 0.78), vec3(1.0, 0.52, 0.28), dusk);
    c += sunc * clear * (pow(sd, 260.0) * 0.38 + pow(sd, 10.0) * 0.13) * max(day, dusk);
    if (rich && Mist.w > 0.5) {
        if (Orb.w > 0.01 && d.y > 0.0) {   // 별: 격자마다 많아야 하나, 깜빡이지 않는다
            vec2 q = vec2(atan(d.z, d.x) * 24.0, asin(clamp(d.y, -1.0, 1.0)) * 26.0), g = floor(q); float h = hash21(g); vec2 o = fract(q) - vec2(0.2 + 0.6 * fract(h * 17.0), 0.2 + 0.6 * fract(h * 31.0));
            o.x *= max(0.25, 1.0 - d.y * 0.7); c += vec3(0.85, 0.9, 1.0) * step(0.80, h) * smoothstep(0.075, 0.03, length(o)) * (0.25 + 0.75 * fract(h * 71.0)) * Orb.w * clear * smoothstep(0.03, 0.3, d.y);
        }
        c = mix(c, mix(vec3(1.0, 0.97, 0.88), vec3(1.0, 0.64, 0.40), dusk), smoothstep(0.99905, 0.99925, sd) * clear);
        if (night > 0.01) { float disc = smoothstep(0.99885, 0.99900, md); vec3 u = normalize(cross(-Orb.xyz, vec3(0, 1, 0))), v = cross(u, -Orb.xyz); vec2 m = vec2(dot(d, u), dot(d, v)) * 42.0; float sea = smoothstep(0.50, 0.56, vnoise(m + 3.0)) * 0.13; c += vec3(0.55, 0.66, 0.85) * (pow(md, 60.0) * 0.16 + pow(md, 700.0) * 0.16) * night * clear; c = mix(c, vec3(0.96, 0.95, 0.88) * (1.0 - sea), disc * night * clear); }
        if (d.y > 0.0) {   // 붓으로 쓸어 놓은 구름
            vec2 q = d.xz / (d.y + 0.16) * vec2(0.95, 1.5) + vec2(Cam.w * 0.0055, Cam.w * 0.0018); float n = fbm(q, 5), gloom = Body[1].w, edge = mix(0.56, 0.30, max(rain, gloom * 0.75));
            float cov = smoothstep(edge, edge + 0.17, n), thick = smoothstep(edge + 0.06, edge + 0.30, fbm(q + normalize(Orb.xz + 1e-5) * 0.16, 4));
            vec3 top = mix(mix(vec3(1.0, 0.99, 0.96), vec3(1.0, 0.76, 0.60), dusk), vec3(0.20, 0.24, 0.34), night), low = mix(mix(Zen.rgb, hor, 0.5) * 0.92, vec3(0.10, 0.13, 0.20), night * 0.8); top = mix(mix(top, hor * 1.10, gloom), hor * 0.85, rain);
            c = mix(c, mix(top, low, thick * 0.5), cov * smoothstep(0.03, 0.26, d.y) * 0.85);
        }
    }
    if (Mist.w > 0.5) for (int i = 0; i < 4; i++) {   // 먼 산. 뒤로 갈수록 엷다
        float f = float(i), top = mix(0.155, 0.050, f / 3.0) * (0.25 + ridge(a, 1.5 + f * 0.9, 3.7 + f * 11.3)) - 0.012, m = smoothstep(top + 0.0016, top - 0.0016, d.y); if (m <= 0.0) continue;
        vec3 ink = mix(hor * vec3(0.42, 0.50, 0.60), vec3(0.035, 0.05, 0.085), night * 0.8); float thin = mix(0.80, 0.34, f / 3.0), low = 1.0 - smoothstep(-0.01, top * 0.95, d.y);
        c = mix(c, mix(ink, mix(hor, c, 0.25), clamp(thin + low * 0.75 + rain * 0.2, 0.0, 1.0)), m);
    }
    return mix(hor, c, smoothstep(-0.05, 0.0, d.y));
}
#endif
