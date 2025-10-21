package com.sthons.inkinessgold.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.sthons.inkinessgold.core.effect.ModEffects;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

public class GlowCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("glow")
                .executes(context -> giveGlow(context.getSource(), 300))
                .then(
                    Commands.argument("duration", IntegerArgumentType.integer(1))
                        .executes(context -> giveGlow(context.getSource(), IntegerArgumentType.getInteger(context, "duration")))
                )
        );
    }
    
    private static int giveGlow(CommandSourceStack source, int duration) {
        if (source.getEntity() instanceof ServerPlayer player) {
            player.addEffect(new MobEffectInstance(ModEffects.CUSTOM_GLOW.get(), duration * 20, 0));
            source.sendSuccess(() -> Component.literal("已添加自定义发光效果 " + duration + " 秒"), true);
            return 1;
        }
        source.sendFailure(Component.literal("只能由玩家执行此命令"));
        return 0;
    }
}