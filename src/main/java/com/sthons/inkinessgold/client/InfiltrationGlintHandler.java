package com.sthons.inkinessgold.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.infiltration.InfiltrationData;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 为拥有渗透槽历史的匠魂工具/护甲附加附魔光效。
 * <p>
 * 背包 / 快捷栏等 GUI 中使用原版附魔光效样式；实体与世界渲染中使用随机颜色的彩色流光。
 * 怪物掉落时自带预装锁定渗透槽的装备会额外叠加一层光效（GUI 叠加彩色流光、实体叠加原版附魔光效），
 * 以便与通过强化获得渗透槽的装备区分。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class InfiltrationGlintHandler {
    private static final ResourceLocation GLINT_TEXTURE =
            new ResourceLocation(InkinessGoldMod.MOD_ID, "textures/misc/infiltration_glint.png");

    /** 自定义光效着色器实例，资源重载时会被重新赋值 */
    @Nullable
    private static ShaderInstance glintShader;
    /** 物品栏中怪物掉落预装槽装备的外扩轮廓光着色器 */
    @Nullable
    private static ShaderInstance haloShader;

    /** 基础透明度与呼吸幅度：让底下的工具贴图始终可见 */
    private static final float ALPHA_BASE = 0.55F;
    private static final float ALPHA_SWING = 0.1F;
    /** 呼吸角速度（弧度/秒），约 10 秒一个周期，避免高亮闪烁 */
    private static final float ALPHA_BREATH_SPEED = 0.6F;

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(),
                        new ResourceLocation(InkinessGoldMod.MOD_ID, "infiltration_glint"), DefaultVertexFormat.NEW_ENTITY),
                shader -> glintShader = shader);
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(),
                        new ResourceLocation(InkinessGoldMod.MOD_ID, "infiltration_halo"), DefaultVertexFormat.NEW_ENTITY),
                shader -> haloShader = shader);
    }

    /** 延迟到首次渲染带渗透光效的物品时再创建渲染类型，避免在客户端启动早期触发着色器初始化 */
    private static RenderType glintRenderType() {
        return GlintRenderTypeHolder.INSTANCE;
    }

    private static RenderType haloRenderType() {
        return HaloRenderTypeHolder.INSTANCE;
    }

    /** 物品栏外扩轮廓光的渲染类型：仅输出顶点颜色，加法混合、不写深度 */
    private static final class HaloRenderTypeHolder {
        private static final RenderType INSTANCE = RenderType.create(
                "inkinessgold_infiltration_halo",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                false,
                false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(() -> haloShader))
                        .setTextureState(new RenderStateShard.TextureStateShard(InventoryMenu.BLOCK_ATLAS, false, false))
                        .setTransparencyState(new RenderStateShard.TransparencyStateShard("inkinessgold_infiltration_halo_transparency",
                                () -> {
                                    RenderSystem.enableBlend();
                                    RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                                },
                                () -> {
                                    RenderSystem.disableBlend();
                                    RenderSystem.defaultBlendFunc();
                                }))
                        .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                        .setCullState(new RenderStateShard.CullStateShard(false))
                        .setDepthTestState(new RenderStateShard.DepthTestStateShard("lequal", 515))
                        .createCompositeState(false));
    }

    /** 自发光、加法混合、不写深度的彩色光效渲染类型；Sampler0 为物品图集，Sampler1 为流光贴图 */
    private static final class GlintRenderTypeHolder {
        private static final RenderType INSTANCE = RenderType.create(
                "inkinessgold_infiltration_glint",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                false,
                false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(() -> glintShader))
                        .setTextureState(new RenderStateShard.TextureStateShard(InventoryMenu.BLOCK_ATLAS, false, false))
                        .setTexturingState(new RenderStateShard.TexturingStateShard("infiltration_glint_texture",
                                () -> RenderSystem.setShaderTexture(1, GLINT_TEXTURE), () -> {
                                }))
                        .setTransparencyState(new RenderStateShard.TransparencyStateShard("infiltration_glint_transparency",
                                () -> {
                                    RenderSystem.enableBlend();
                                    RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                                },
                                () -> {
                                    RenderSystem.disableBlend();
                                    RenderSystem.defaultBlendFunc();
                                }))
                        .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                        .setCullState(new RenderStateShard.CullStateShard(false))
                        .setDepthTestState(new RenderStateShard.DepthTestStateShard("lequal", 515))
                        .createCompositeState(false));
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
            return new GlintPassModel(resolved, InfiltrationData.getGlintColor(stack),
                    InfiltrationData.hasDropSlot(stack), null);
        }
    }

    /**
     * 在原模型渲染通道后追加光效通道：
     * GUI 使用原版附魔光效；实体/世界使用彩色流光；
     * 怪物掉落预装槽装备额外叠加一层光效以与强化获得的槽位区分。
     */
    private static final class GlintPassModel extends BakedModelWrapper<BakedModel> {
        private final int color;
        private final boolean dropSlot;
        @Nullable
        private final ItemDisplayContext displayContext;

        GlintPassModel(BakedModel original, int color, boolean dropSlot, @Nullable ItemDisplayContext displayContext) {
            super(original);
            this.color = color;
            this.dropSlot = dropSlot;
            this.displayContext = displayContext;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            List<BakedModel> original = originalModel.getRenderPasses(stack, fabulous);
            List<BakedModel> passes = new ArrayList<>(original.size() + 4);
            boolean gui = displayContext == ItemDisplayContext.GUI;
            if (gui && dropSlot) {
                // 怪物掉落预装槽装备：在物品本体之后方叠多层外扩轮廓光，由轮廓向外渐隐，不遮挡武器细节
                passes.add(new SilhouetteGlowModel(originalModel, color, 1.16F, 0.14F));
                passes.add(new SilhouetteGlowModel(originalModel, color, 1.10F, 0.24F));
                passes.add(new SilhouetteGlowModel(originalModel, color, 1.05F, 0.4F));
            }
            passes.addAll(original);
            if (gui) {
                passes.add(new VanillaGlintGeometryModel(originalModel, false));
            } else {
                passes.add(new GlintGeometryModel(originalModel, color));
                if (dropSlot) {
                    passes.add(new VanillaGlintGeometryModel(originalModel, true));
                }
            }
            return passes;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand) {
            BakedModel transformed = originalModel.applyTransform(ctx, poseStack, leftHand);
            // 即使模型没有位移变换，也要记录展示上下文（GUI / 实体）用于选择光效样式
            return new GlintPassModel(transformed, color, dropSlot, ctx);
        }
    }

    /** 原版附魔光效通道：复用模型四边形，仅替换为原版 glint 渲染类型 */
    private static final class VanillaGlintGeometryModel extends BakedModelWrapper<BakedModel> {
        private final boolean entityContext;

        VanillaGlintGeometryModel(BakedModel original, boolean entityContext) {
            super(original);
            this.entityContext = entityContext;
        }

        @Override
        public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
            return List.of(entityContext ? RenderType.entityGlint() : RenderType.glint());
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand) {
            BakedModel transformed = originalModel.applyTransform(ctx, poseStack, leftHand);
            if (transformed == originalModel) {
                return this;
            }
            return new VanillaGlintGeometryModel(transformed, entityContext);
        }
    }

    /** 物品栏外扩轮廓光：把原模型四边形以物品中心为基准放大，绘制在原物品下方形成向外发散的彩色光晕 */
    private static final class SilhouetteGlowModel extends BakedModelWrapper<BakedModel> {
        private final int color;
        private final float scale;
        private final float alpha;

        SilhouetteGlowModel(BakedModel original, int color, float scale, float alpha) {
            super(original);
            this.color = color;
            this.scale = scale;
            this.alpha = alpha;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return expandQuads(originalModel.getQuads(state, side, rand), color, scale, alpha);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                        ModelData data, @Nullable RenderType renderType) {
            return expandQuads(originalModel.getQuads(state, side, rand, data, renderType), color, scale, alpha);
        }

        @Override
        public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
            return List.of(haloRenderType());
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand) {
            BakedModel transformed = originalModel.applyTransform(ctx, poseStack, leftHand);
            if (transformed == originalModel) {
                return this;
            }
            return new SilhouetteGlowModel(transformed, color, scale, alpha);
        }
    }

    /** 以物品中心为基准放大四边形，并赋予带呼吸变化的顶点颜色 */
    private static List<BakedQuad> expandQuads(List<BakedQuad> quads, int rgb, float scale, float alpha) {
        if (quads.isEmpty()) {
            return quads;
        }
        float time = (System.currentTimeMillis() % 100000L) / 1000.0F;
        float breath = 0.85F + 0.15F * Mth.sin(time * ALPHA_BREATH_SPEED);
        float finalAlpha = Mth.clamp(alpha * breath, 0.0F, 1.0F);
        float scaleNow = scale * (1.0F + 0.02F * Mth.sin(time * ALPHA_BREATH_SPEED));
        int abgr = ((int) (finalAlpha * 255.0F) << 24)
                | ((rgb & 0xFF) << 16) | (rgb & 0xFF00) | ((rgb >> 16) & 0xFF);
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            int[] vertices = quad.getVertices().clone();
            for (int i = 0; i < 4; i++) {
                int base = i * 8;
                float x = Float.intBitsToFloat(vertices[base]);
                float y = Float.intBitsToFloat(vertices[base + 1]);
                vertices[base] = Float.floatToRawIntBits((x - 0.5F) * scaleNow + 0.5F);
                vertices[base + 1] = Float.floatToRawIntBits((y - 0.5F) * scaleNow + 0.5F);
                vertices[base + 3] = abgr;
            }
            result.add(new BakedQuad(vertices, -1, quad.getDirection(), quad.getSprite(),
                    quad.isShade(), quad.hasAmbientOcclusion()));
        }
        return result;
    }

    /** 只负责几何体与渲染类型：沿用原模型四边形（含贴图 UV 与法线），仅替换顶点颜色 */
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

    /** 把四边形顶点染成记录颜色，并让整体透明度做周期性呼吸 */
    private static List<BakedQuad> tintQuads(List<BakedQuad> quads, int rgb) {
        if (quads.isEmpty()) {
            return quads;
        }
        float time = (System.currentTimeMillis() % 100000L) / 1000.0F;
        float alpha = Mth.clamp(ALPHA_BASE + ALPHA_SWING * Mth.sin(time * ALPHA_BREATH_SPEED), 0.0F, 1.0F);
        // Forge 顶点颜色字节序为 ABGR（低字节为 R）
        int abgr = ((int) (alpha * 255.0F) << 24)
                | ((rgb & 0xFF) << 16) | (rgb & 0xFF00) | ((rgb >> 16) & 0xFF);
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            int[] vertices = quad.getVertices().clone();
            for (int i = 0; i < 4; i++) {
                vertices[i * 8 + 3] = abgr;
            }
            result.add(new BakedQuad(vertices, -1, quad.getDirection(), quad.getSprite(),
                    quad.isShade(), quad.hasAmbientOcclusion()));
        }
        return result;
    }
}
