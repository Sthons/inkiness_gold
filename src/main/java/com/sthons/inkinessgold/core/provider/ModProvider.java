package com.sthons.inkinessgold.core.provider;

import com.sthons.inkinessgold.InkinessGoldMod;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD)
public class ModProvider {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        generator.addProvider(event.includeServer(), new SmelteryRecipe(packOutput));
    }
}
