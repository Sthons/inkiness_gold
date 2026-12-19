#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec4 vertexColor;
out vec2 texCoord0;
out vec2 texCoord1;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    vertexColor = Color;
    // 轮廓遮罩沿用物品自身贴图 UV
    texCoord0 = UV0;
    // 流光图案 UV 由模型空间坐标生成，保证不同材质/部件的图案比例一致
    texCoord1 = vec2((Position.x + Position.z) * 0.14, (Position.y - Position.x * 0.25) * 0.14);
}
