package com.sthons.inkinessgold.core.modifier;

import com.sthons.inkinessgold.InkinessGoldMod;

import com.sthons.inkinessgold.core.modifier.default_modifier.ArmyDestroyerModifier;
import com.sthons.inkinessgold.core.modifier.default_modifier.BalanceModifier;
import com.sthons.inkinessgold.core.modifier.default_modifier.MarkModifier;
import com.sthons.inkinessgold.core.modifier.default_modifier.SplendorModifier;
import com.sthons.inkinessgold.core.modifier.armor_modifier.ArmorKinglyWayModifier;
import com.sthons.inkinessgold.core.modifier.armor_modifier.ArmorEatFireModifier;
import com.sthons.inkinessgold.core.modifier.armor_modifier.ArmorMarkModifier;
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
    // default
    public static final StaticModifier<Modifier> BALANCE = MODIFIERS.register("balance", BalanceModifier::new);
    public static final StaticModifier<Modifier> SPLENDOR = MODIFIERS.register("splendor", SplendorModifier::new);
    public static final StaticModifier<Modifier> MARK = MODIFIERS.register("mark", MarkModifier::new);
    public static final StaticModifier<Modifier> ARMYDESTROYER = MODIFIERS.register("army_destroyer", ArmyDestroyerModifier::new);

    // armor_modifier
    public static final StaticModifier<Modifier> ARMOR_KINGLYWAY = MODIFIERS.register("armor_kingly_way", ArmorKinglyWayModifier::new);
    public static final StaticModifier<Modifier> ARMOR_EATFIRE = MODIFIERS.register("armor_eat_fire", ArmorEatFireModifier::new);
    public static final StaticModifier<Modifier> ARMOR_MARK = MODIFIERS.register("armor_mark", ArmorMarkModifier::new);

    // bow_modifier

}