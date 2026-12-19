#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    // 用物品贴图的 alpha 裁剪出装备轮廓，避免整块物品栏背景被染色
    if (texture(Sampler0, texCoord0).a < 0.1) {
        discard;
    }
    vec4 color = vertexColor * ColorModulator;
    if (color.a < 0.01) {
        discard;
    }
    fragColor = color;
}
