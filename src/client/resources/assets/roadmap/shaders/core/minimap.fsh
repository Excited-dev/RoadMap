#version 330

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec2 uv = texCoord0;
    vec2 center = vec2(0.5);
    float dist = distance(uv, center);

    float radius = 0.47;
    float borderWidth = 0.025;
    float aa = 0.003;

    float terrainAlpha = texture(Sampler0, uv).a;
    vec3 terrainColor = texture(Sampler0, uv).rgb;

    float innerMask = 1.0 - smoothstep(radius - borderWidth - aa, radius - borderWidth, dist);

    float vignette = smoothstep(0.15, radius - borderWidth, dist);
    terrainColor *= 1.0 - vignette * 0.2;

    float edgeShadow = smoothstep(radius - borderWidth - 0.06, radius - borderWidth - 0.01, dist);
    terrainColor *= 1.0 - edgeShadow * 0.35;

    float borderMask = smoothstep(radius - borderWidth - aa, radius - borderWidth, dist)
                     * (1.0 - smoothstep(radius - aa, radius, dist));
    float borderBevel = smoothstep(radius - borderWidth, radius - borderWidth * 0.5, dist);
    vec3 borderBase = mix(vec3(0.20, 0.21, 0.24), vec3(0.08, 0.08, 0.10), borderBevel);
    vec3 borderColor = borderBase + vec3(0.04) * (1.0 - abs(borderBevel - 0.5) * 2.0);

    float outerFade = smoothstep(radius + aa, radius + 0.02, dist);
    float outerMask = (1.0 - outerFade) * (1.0 - innerMask);
    vec3 outerColor = vec3(0.02, 0.02, 0.03);

    vec3 finalColor = mix(outerColor, terrainColor, innerMask);
    finalColor = mix(finalColor, borderColor, borderMask);

    float finalAlpha = max(innerMask * terrainAlpha, outerMask * 0.25 * terrainAlpha);
    finalAlpha = max(finalAlpha, borderMask);

    if (finalAlpha < 0.01) {
        discard;
    }

    fragColor = vec4(finalColor, finalAlpha) * vertexColor * ColorModulator;
}
