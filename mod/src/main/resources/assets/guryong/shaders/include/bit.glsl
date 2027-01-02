#ifndef GURYONG_BIT_GLSL
#define GURYONG_BIT_GLSL
// 구룡강호의 빛. 모든 좌표는 카메라를 원점으로 한다.
layout(std140) uniform Bit {
    mat4 Inv;      // 화면 → 공간
    mat4 Vp;       // 공간 → 화면
    vec4 Cam;      // 높이 지도 안의 카메라 자리, w 시각(초)
    vec4 Sun;      // 빛이 오는 쪽(낮은 해, 밤은 달), w 세기
    vec4 Lit;      // 볕의 색, w 낮 정도
    vec4 Dim;      // 그늘의 색, w 밤 정도
    vec4 Haze;     // 지평선 색, w 노을 정도
    vec4 Zen;      // 하늘 꼭대기 색, w 비 정도
    vec4 Mist;     // 안개 짙기, 안개 바닥 높이(카메라 기준), 높이에 따라 엷어지는 정도, 트인 세계인지
    vec4 Tone;     // 색 기운, w 채도
    vec4 Opt;      // 품질, 사람 그림자 수, 지도에서 가장 높은 곳, 물속인지
    vec4 Orb;      // 하늘에 뜬 해의 방향, w 별
    vec4 Body[32]; // 둘씩: 가운데와 반지름, 반높이. Body[1].w 하늘이 흐린 정도, Body[3].w 뒤 흐림, Body[5].w 초점 거리
    vec4 Lamp[24]; // 둘씩: 자리와 닿는 거리, 색과 세기. 무공이 내는 빛
    vec4 Wave[8];  // 둘씩: 자리와 반지름, 세기. 타격이 일으킨 공기의 일렁임
};
#ifdef RENDERPEARL_DEPTH_IS_ZERO_TO_ONE
#define GU_Z(d) (d)
#else
#define GU_Z(d) ((d) * 2.0 - 1.0)
#endif
vec3 unproject(vec2 uv, float d) { vec4 p = Inv * vec4(uv * 2.0 - 1.0, GU_Z(d), 1.0); return p.xyz / p.w; }
vec3 eyeDir(vec2 uv) { return normalize(unproject(uv, 0.02)); }
// 눈에서 far만큼 가는 동안 지나는 안개의 양. 낮게 깔리고, 바닥 아래로는 더 짙어지지 않는다.
float airy(float y) { return exp(-max(y - Mist.y, -6.0) * Mist.z); }
float murk(vec3 dir, float far) { float y = dir.y * far; return Mist.x * far * (airy(0.0) + 4.0 * airy(y * 0.5) + airy(y)) / 6.0; }
float bayer(ivec2 p) { int x = p.x & 3, y = p.y & 3; int v = ((x ^ y) & 1) * 8 + (y & 1) * 4 + (((x >> 1) ^ (y >> 1)) & 1) * 2 + ((y >> 1) & 1); return (float(v) + 0.5) / 16.0; }
#endif
