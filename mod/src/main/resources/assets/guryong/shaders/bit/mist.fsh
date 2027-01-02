#version 330
#extension GL_ARB_separate_shader_objects : require
#include <guryong:bit.glsl>
#include <guryong:trace.glsl>
uniform sampler2D DepthSampler;
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
// r 안개 속에 든 볕, g 구석의 어둠, ba 거리(흐릴 때 가장자리를 지키려고)
void main() {
    vec2 size = vec2(textureSize(DepthSampler, 0)); float d = texelFetch(DepthSampler, ivec2(texCoord * size), 0).r, j = bayer(ivec2(gl_FragCoord.xy)); vec3 dir = eyeDir(texCoord), rel = d > 0.0 ? unproject(texCoord, d) : dir * 400.0; float dist = length(rel), far = min(dist, 110.0), lit = 0.0, sum = 0.0, ao = 1.0;
    int n = Opt.x > 1.5 ? 14 : 8;
    if (Sun.w > 0.02 && Mist.w > 0.5) { for (int i = 0; i < n; i++) { float u = (float(i) + j) / float(n), t = u * u * far; vec3 p = dir * t; float w = (u + 0.1) * exp(-max(p.y - Mist.y, 0.0) * Mist.z); lit += w * sunlight(p, Sun.xyz, 18); sum += w; } lit /= max(sum, 1e-4); }
    if (Opt.x > 1.5 && d > 0.0 && dist < 90.0) {
        vec2 px = 1.0 / size; vec3 ax = unproject(texCoord + vec2(px.x, 0), texture(DepthSampler, texCoord + vec2(px.x, 0)).r) - rel, bx = rel - unproject(texCoord - vec2(px.x, 0), texture(DepthSampler, texCoord - vec2(px.x, 0)).r), ay = unproject(texCoord + vec2(0, px.y), texture(DepthSampler, texCoord + vec2(0, px.y)).r) - rel, by = rel - unproject(texCoord - vec2(0, px.y), texture(DepthSampler, texCoord - vec2(0, px.y)).r);
        vec3 nn = normalize(cross(dot(ax, ax) < dot(bx, bx) ? ax : bx, dot(ay, ay) < dot(by, by) ? ay : by)); if (dot(nn, dir) > 0.0) nn = -nn; float o = 0.0, rad = 0.9 * size.y / max(dist, 1.5) * 0.75;
        for (int i = 0; i < 10; i++) { float r = (float(i) + j) / 10.0, an = (float(i) + j * 4.0) * 2.39996; vec2 uv = texCoord + vec2(cos(an), sin(an)) * r * rad * px; float e = texture(DepthSampler, uv).r; if (e <= 0.0) continue; vec3 v = unproject(uv, e) - rel; float l = length(v); o += max(dot(v / max(l, 1e-3), nn) - 0.12, 0.0) * smoothstep(1.7, 0.5, l); }
        ao = clamp(1.0 - o / 10.0 * 2.1, 0.0, 1.0); ao = mix(ao, 1.0, smoothstep(55.0, 90.0, dist));
    }
    float q = clamp(dist / 400.0, 0.0, 1.0) * 255.0; fragColor = vec4(lit, ao, floor(q) / 255.0, fract(q));
}
