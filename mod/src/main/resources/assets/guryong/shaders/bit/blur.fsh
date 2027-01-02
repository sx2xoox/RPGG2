#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D InSampler;
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
    vec2 p = 1.0 / vec2(textureSize(InSampler, 0));
    #ifdef ACROSS
    p.y = 0.0;
    #else
    p.x = 0.0;
    #endif
    vec3 s = texture(InSampler, texCoord).rgb * 0.227; s += (texture(InSampler, texCoord + p * 1.385).rgb + texture(InSampler, texCoord - p * 1.385).rgb) * 0.316; s += (texture(InSampler, texCoord + p * 3.231).rgb + texture(InSampler, texCoord - p * 3.231).rgb) * 0.0702; fragColor = vec4(s, 1.0);
}
