package com.sthons.inkinessgold.core.effect;

import com.sthons.inkinessgold.InkinessGoldMod;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = 
        DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, InkinessGoldMod.MOD_ID);
    
    public static final RegistryObject<MobEffect> CUSTOM_GLOW = 
        EFFECTS.register("custom_glow", CustomGlowEffect::new);
}