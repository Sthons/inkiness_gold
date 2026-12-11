package com.sthons.inkinessgold.client.material;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.mojang.blaze3d.platform.NativeImage;
import com.sthons.inkinessgold.InkinessGoldMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import slimeknights.tconstruct.library.client.data.spritetransformer.IColorMapping;
import slimeknights.tconstruct.library.client.data.spritetransformer.ISpriteTransformer;

import javax.annotation.Nullable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 材质级贴图转换器：把灰度部件贴图按调色板着色，并在剪影内部叠加一条流动的短曲线高光。
 *
 * <p>由于作用在材质层，任何模组的工具部件只要允许动画（allow_animated），都会自动获得同样效果。</p>
 */
public class AnimatedPartTransformer implements ISpriteTransformer {
    public static final ResourceLocation NAME = InkinessGoldMod.getResource("animated_overlay");
    public static final JsonDeserializer<AnimatedPartTransformer> DESERIALIZER = new Deserializer();

    private static final int DEFAULT_HEAD_GREY = 255;
    private static final int DEFAULT_TRAIL_GREY = 216;

    private final IColorMapping colorMapping;
    private final int frames;
    private final int frametime;
    /** 曲线头部使用的灰度值（映射为材质调色板中的某个颜色） */
    private final int headGrey;
    /** 曲线拖尾使用的灰度值 */
    private final int trailGrey;

    private AnimatedPartTransformer(IColorMapping colorMapping, int frames, int frametime, int headGrey, int trailGrey) {
        this.colorMapping = colorMapping;
        this.frames = frames;
        this.frametime = frametime;
        this.headGrey = headGrey;
        this.trailGrey = trailGrey;
    }

    private static int greyInput(int grey) {
        int clamped = Math.max(0, Math.min(255, grey));
        return 0xFF000000 | (clamped << 16) | (clamped << 8) | clamped;
    }

    @Override
    public void transform(NativeImage image, boolean allowAnimated) {
        int frameCount = allowAnimated ? frames : 1;
        int width = image.getWidth();
        int height = image.getHeight() / frameCount;
        if (width <= 0 || height <= 0) {
            return;
        }

        // 用第一帧计算剪影与每帧的曲线位置
        boolean[][] mask = new boolean[width][height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                mask[x][y] = (image.getPixelRGBA(x, y) >>> 24) != 0;
            }
        }
        int headColor = colorMapping.mapColor(greyInput(headGrey));
        int trailColor = colorMapping.mapColor(greyInput(trailGrey));

        List<int[]> overlays = new ArrayList<>(frameCount);
        for (int f = 0; f < frameCount; f++) {
            overlays.add(buildOverlay(mask, width, height, f, frameCount, headColor, trailColor));
        }

        // 从最后一帧往前写，保证第一帧数据只读取一次
        for (int f = frameCount - 1; f >= 0; f--) {
            int[] overlay = overlays.get(f);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int color = image.getPixelRGBA(x, y);
                    int mapped = colorMapping.mapColor(color);
                    int over = overlay[x + y * width];
                    if (over != 0) {
                        mapped = over;
                    }
                    image.setPixelRGBA(x, y + f * height, mapped);
                }
            }
        }
    }

    /** 生成某一帧的曲线覆盖层，0 表示不覆盖 */
    private static int[] buildOverlay(boolean[][] mask, int width, int height, int frame, int frameCount,
                                      int headColor, int trailColor) {
        int[] overlay = new int[width * height];

        int minX = width, minY = height, maxX = -1, maxY = -1;
        long sumX = 0, sumY = 0, count = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (mask[x][y]) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                    sumX += x;
                    sumY += y;
                    count++;
                }
            }
        }
        if (count < 4) {
            return overlay;
        }

        double cx = (minX + maxX) / 2.0;
        double cy = (minY + maxY) / 2.0;
        int bw = maxX - minX;
        int bh = maxY - minY;
        double dx = bw >= bh ? 0.94 : 0.34;
        double dy = bw >= bh ? -0.34 : -0.94;
        double length = Math.max(2.0, Math.min(6.0, 0.6 * Math.max(bw, bh)));
        double phase = 2 * Math.PI * frame / frameCount;
        double amp = 1.0 + 0.6 * Math.sin(phase);

        double p0x = cx - dx * length / 2, p0y = cy - dy * length / 2;
        double p1x = cx + dx * length / 2, p1y = cy + dy * length / 2;
        double nx = -dy, ny = dx;
        double ctrlX = (p0x + p1x) / 2 + nx * amp;
        double ctrlY = (p0y + p1y) / 2 + ny * amp;

        Set<Integer> points = new LinkedHashSet<>();
        int steps = 48;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double x = (1 - t) * (1 - t) * p0x + 2 * (1 - t) * t * ctrlX + t * t * p1x;
            double y = (1 - t) * (1 - t) * p0y + 2 * (1 - t) * t * ctrlY + t * t * p1y;
            int px = (int) Math.round(x);
            int py = (int) Math.round(y);
            if (px < 0 || py < 0 || px >= width || py >= height) {
                continue;
            }
            // 留 1px 边距，避免高光贴到轮廓外沿
            if (!mask[px][py]
                    || !mask[Math.max(0, px - 1)][py] || !mask[Math.min(width - 1, px + 1)][py]
                    || !mask[px][Math.max(0, py - 1)] || !mask[px][Math.min(height - 1, py + 1)]) {
                continue;
            }
            points.add(px + py * width);
        }

        int total = points.size();
        int index = 0;
        for (int key : points) {
            overlay[key] = index >= total / 2 ? headColor : trailColor;
            index++;
        }
        return overlay;
    }

    @Override
    public NativeImage copyImage(NativeImage image, boolean allowAnimated) {
        int frameCount = allowAnimated ? frames : 1;
        NativeImage copy = new NativeImage(image.getWidth(), image.getHeight() * frameCount, true);
        copy.copyFrom(image);
        return copy;
    }

    @Nullable
    @Override
    public JsonObject animationMeta(NativeImage image) {
        JsonObject animation = new JsonObject();
        animation.addProperty("frametime", frametime);
        animation.addProperty("interpolate", true);
        JsonObject root = new JsonObject();
        root.add("animation", animation);
        return root;
    }

    @Override
    public int getFrames() {
        return frames;
    }

    @Override
    public int getFallbackColor() {
        return colorMapping.mapColor(greyInput(trailGrey));
    }

    @Override
    public JsonObject serialize(JsonSerializationContext context) {
        JsonObject object = new JsonObject();
        object.addProperty("type", NAME.toString());
        object.addProperty("frames", frames);
        object.addProperty("frametime", frametime);
        object.addProperty("head_grey", headGrey);
        object.addProperty("trail_grey", trailGrey);
        object.add("color_mapping", context.serialize(colorMapping, IColorMapping.class));
        return object;
    }

    private static class Deserializer implements JsonDeserializer<AnimatedPartTransformer> {
        @Override
        public AnimatedPartTransformer deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject object = json.getAsJsonObject();
            IColorMapping mapping = context.deserialize(GsonHelper.getAsJsonObject(object, "color_mapping"), IColorMapping.class);
            int frames = Math.max(1, Math.min(40, GsonHelper.getAsInt(object, "frames", 10)));
            int frametime = Math.max(1, GsonHelper.getAsInt(object, "frametime", 2));
            int headGrey = Math.max(0, Math.min(255, GsonHelper.getAsInt(object, "head_grey", DEFAULT_HEAD_GREY)));
            int trailGrey = Math.max(0, Math.min(255, GsonHelper.getAsInt(object, "trail_grey", DEFAULT_TRAIL_GREY)));
            return new AnimatedPartTransformer(mapping, frames, frametime, headGrey, trailGrey);
        }
    }
}
