package com.sthons.inkinessgold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.infiltration.InfiltrationData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 为拥有渗透槽历史的匠魂工具/护甲附加随机颜色的附魔光效。
 * <p>
 * 通过包装匠魂工具烘焙模型，在原有渲染通道后追加一个使用自发光半透明渲染类型的彩色光效通道，
 * 颜色来自工具持久化数据中的随机颜色；每次获得新渗透槽时由 {@link InfiltrationData} 覆盖颜色。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class InfiltrationGlintHandler {
    private static final ResourceLocation GLINT_TEXTURE =
            new ResourceLocation(InkinessGoldMod.MOD_ID, "textures/misc/infiltration_glint.png");

    /** 延迟到首次渲染带渗透光效的物品时再创建渲染类型，避免在客户端启动早期触发着色器初始化 */
    private static RenderType glintRenderType() {
        return GlintRenderTypeHolder.INSTANCE;
    }

    private static final class GlintRenderTypeHolder {
        private static final RenderType INSTANCE = RenderType.entityTranslucentEmissive(GLINT_TEXTURE);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        for (Map.Entry<ResourceLocation, BakedModel> entry : event.getModels().entrySet()) {
            BakedModel model = entry.getValue();
            if (model instanceof ToolGlintModel) {
                continue;
            }
            if (isTinkersToolModel(model)) {
                entry.setValue(new ToolGlintModel(model));
            }
        }
    }

    /** 匠魂工具烘焙模型使用 MaterialOverrideHandler 作为 ItemOverrides */
    private static boolean isTinkersToolModel(BakedModel model) {
        try {
            return model.getOverrides().getClass().getName().contains("MaterialOverrideHandler");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 包装匠魂工具外层模型，拦截 overrides.resolve 以加入彩色光效通道 */
    private static final class ToolGlintModel extends BakedModelWrapper<BakedModel> {
        private final GlintItemOverrides glintOverrides;

        ToolGlintModel(BakedModel original) {
            super(original);
            this.glintOverrides = new GlintItemOverrides(original.getOverrides(), original);
        }

        @Override
        public ItemOverrides getOverrides() {
            return glintOverrides;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand) {
            BakedModel transformed = originalModel.applyTransform(ctx, poseStack, leftHand);
            if (transformed == originalModel || transformed instanceof ToolGlintModel) {
                return this;
            }
            return new ToolGlintModel(transformed);
        }
    }

    /** 先交给匠魂完成材质/词条模型解析，再在有渗透光效历史时包一层光效通道 */
    private static final class GlintItemOverrides extends ItemOverrides {
        private final ItemOverrides delegate;
        private final BakedModel baseModel;

        GlintItemOverrides(ItemOverrides delegate, BakedModel baseModel) {
            this.delegate = delegate;
            this.baseModel = baseModel;
        }

        @Nullable
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable net.minecraft.client.multiplayer.ClientLevel level,
                                  @Nullable net.minecraft.world.entity.LivingEntity entity, int seed) {
            BakedModel resolved = delegate.resolve(baseModel, stack, level, entity, seed);
            if (resolved == null) {
                return null;
            }
            if (!InfiltrationData.hasHistory(stack)) {
                return resolved;
            }
            return new GlintPassModel(resolved, InfiltrationData.getGlintColor(stack));
        }
    }

    /** 在原模型渲染通道后追加一个彩色光效通道 */
    private static final class GlintPassModel extends BakedModelWrapper<BakedModel> {
        private final int color;

        GlintPassModel(BakedModel original, int color) {
            super(original);
            this.color = color;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            List<BakedModel> original = originalModel.getRenderPasses(stack, fabulous);
            List<BakedModel> passes = new ArrayList<>(original.size() + 1);
            passes.addAll(original);
            passes.add(new GlintGeometryModel(originalModel, color));
            return passes;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand) {
            BakedModel transformed = originalModel.applyTransform(ctx, poseStack, leftHand);
            if (transformed == originalModel) {
                return this;
            }
            return new GlintPassModel(transformed, color);
        }
    }

    /** 只负责几何体与渲染类型：把原模型四边形复制并染成随机颜色，使用自发光半透明渲染类型 */
    private static final class GlintGeometryModel extends BakedModelWrapper<BakedModel> {
        private final int color;

        GlintGeometryModel(BakedModel original, int color) {
            super(original);
            this.color = color;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return tintQuads(originalModel.getQuads(state, side, rand), color);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                        ModelData data, @Nullable RenderType renderType) {
            return tintQuads(originalModel.getQuads(state, side, rand, data, renderType), color);
        }

        @Override
        public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
            return List.of(glintRenderType());
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand) {
            BakedModel transformed = originalModel.applyTransform(ctx, poseStack, leftHand);
            if (transformed == originalModel) {
                return this;
            }
            return new GlintGeometryModel(transformed, color);
        }
    }

    private static List<BakedQuad> tintQuads(List<BakedQuad> quads, int rgb) {
        if (quads.isEmpty()) {
            return quads;
        }
        // Forge 顶点颜色字节序为 ABGR（低字节为 R）
        int abgr = 0xFF000000 | ((rgb & 0xFF) << 16) | (rgb & 0xFF00) | ((rgb >> 16) & 0xFF);
        float time = (System.currentTimeMillis() % 60000L) / 1000.0F;
        float driftU = time * 0.18F;
        float driftV = -time * 0.12F;
        double rot = Math.toRadians(10.0D);
        float cos = (float) Math.cos(rot);
        float sin = (float) Math.sin(rot);
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            int[] vertices = quad.getVertices().clone();
            for (int i = 0; i < 4; i++) {
                int base = i * 8;
                vertices[base + 3] = abgr;
                float u = Float.intBitsToFloat(vertices[base + 4]);
                float v = Float.intBitsToFloat(vertices[base + 5]);
                float su = u * 4.0F;
                float sv = v * 4.0F;
                float ru = su * cos - sv * sin + driftU;
                float rv = su * sin + sv * cos + driftV;
                vertices[base + 4] = Float.floatToRawIntBits(ru);
                vertices[base + 5] = Float.floatToRawIntBits(rv);
            }
            result.add(new BakedQuad(vertices, -1, quad.getDirection(), quad.getSprite(),
                    quad.isShade(), quad.hasAmbientOcclusion()));
        }
        return result;
    }
}
