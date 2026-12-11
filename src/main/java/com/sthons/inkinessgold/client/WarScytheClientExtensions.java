package com.sthons.inkinessgold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sthons.inkinessgold.tool.ModToolItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * 战争镰刀的第一人称手持变换。
 *
 * <p>在原生挥砍变换之外叠加一段随挥砍进度变化的旋转，让刀身从屏幕右上压向斜下，
 * 接近影视作品里镰刀斜切的感觉。角度都是可调参数，改这里即可。</p>
 */
public class WarScytheClientExtensions implements IClientItemExtensions {
    public static final WarScytheClientExtensions INSTANCE = new WarScytheClientExtensions();

    /** 挥砍时刀身向内滚动的角度 */
    private static final float SWING_ROLL = 42.0F;
    /** 挥砍时刀身横向带动的角度 */
    private static final float SWING_YAW = -18.0F;
    /** 挥砍时刀身前压的角度 */
    private static final float SWING_PITCH = -10.0F;

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                           float partialTick, float equipProcess, float swingProcess) {
        if (!stack.is(ModToolItems.war_scythe.asItem())) {
            return false;
        }
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float swing = Math.max(0.0F, Math.min(1.0F, swingProcess));

        poseStack.mulPose(Axis.ZP.rotationDegrees(side * SWING_ROLL * swing));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * SWING_YAW * swing));
        poseStack.mulPose(Axis.XP.rotationDegrees(SWING_PITCH * swing));
        poseStack.translate(side * 0.08F * swing, -0.03F * swing, -0.06F * swing);
        // 返回 false 表示继续叠用原生的手臂/挥砍变换
        return false;
    }
}
