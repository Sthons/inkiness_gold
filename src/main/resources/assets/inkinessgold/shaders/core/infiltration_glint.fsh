#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

uniform vec4 ColorModulator;
uniform float GameTime;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 texCoord1;

out vec4 fragColor;

void main() {
    // 用物品贴图的 alpha 裁剪出装备轮廓，避免光效铺成整块矩形
    if (texture(Sampler0, texCoord0).a < 0.1) {
        discard;
    }

    // 斜向旋转 + 随时间漂移，形成流动的附魔光带
    const float CA = 0.9396926;
    const float SA = 0.3420202;
    vec2 rotated = vec2(texCoord1.x * CA - texCoord1.y * SA, texCoord1.x * SA + texCoord1.y * CA);
    rotated += vec2(GameTime * 140.0, -GameTime * 95.0);

    float pattern = texture(Sampler1, rotated).r;
    float alpha = pattern * vertexColor.a;
    if (alpha < 0.02) {
        discard;
    }

    vec3 color = vertexColor.rgb * (0.55 + 0.95 * pattern) * ColorModulator.rgb;
    fragColor = vec4(color, alpha * ColorModulator.a);
}
