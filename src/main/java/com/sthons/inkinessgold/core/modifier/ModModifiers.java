package com.sthons.inkinessgold.core.modifier;

import com.sthons.inkinessgold.InkinessGoldMod;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

public class ModModifiers {
    private static final ModifierDeferredRegister MODIFIERS = ModifierDeferredRegister.create("inkinessgold");

    public ModModifiers() {
        MODIFIERS.register(FMLJavaModLoadingContext.get().getModEventBus());
    }

    public static void initRegisters() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        RECIPE_SERIALIZERS.register(bus);
    }

    protected static final SynchronizedDeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = SynchronizedDeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, InkinessGoldMod.MOD_ID);
    public static final StaticModifier<Modifier> BALANCE = MODIFIERS.register("balance", BalanceModifier::new);
    public static final StaticModifier<Modifier> SPLENDOR = MODIFIERS.register("splendor", SplendorModifier::new);
    public static final StaticModifier<Modifier> KINGLYWAY = MODIFIERS.register("kingly_way", KinglyWayModifier::new);
    public static final StaticModifier<Modifier> EATFIRE = MODIFIERS.register("eat_fire", KinglyWayModifier::new);
    public static final StaticModifier<Modifier> MARK = MODIFIERS.register("mark", MarkModifier::new);
    public static final StaticModifier<Modifier> ARMYDESTROYER = MODIFIERS.register("army_destroyer", ArmyDestroyerModifier::new);
}