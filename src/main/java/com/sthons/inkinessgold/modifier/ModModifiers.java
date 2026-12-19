package com.sthons.inkinessgold.modifier;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.modifier.armor_modifier.*;
import com.sthons.inkinessgold.modifier.default_modifier.*;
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

    /** 渗透槽部件转移配方序列化器 */
    public static final net.minecraftforge.registries.RegistryObject<RecipeSerializer<?>> INFUSION_SERIALIZER =
            RECIPE_SERIALIZERS.register("infusion", com.sthons.inkinessgold.recipe.InfusionRecipeSerializer::new);
    // default
    public static final StaticModifier<Modifier> BALANCE = MODIFIERS.register("balance", BalanceModifier::new);
    public static final StaticModifier<Modifier> SPLENDOR = MODIFIERS.register("splendor", SplendorModifier::new);
    public static final StaticModifier<Modifier> MARK = MODIFIERS.register("mark", MarkModifier::new);
    public static final StaticModifier<Modifier> ARMYDESTROYER = MODIFIERS.register("army_destroyer", ArmyDestroyerModifier::new);
    public static final StaticModifier<Modifier> BROKEN = MODIFIERS.register("broken", BrokenModifier::new);
    public static final StaticModifier<Modifier> POISONOUSBONE = MODIFIERS.register("poisonous_bone", PoisonousBoneModifier::new);
    public static final StaticModifier<Modifier> ZHEN = MODIFIERS.register("zhen", ZhenModifier::new);
    public static final StaticModifier<Modifier> ENHANCEMENT = MODIFIERS.register("enhancement", EnhancementModifier::new);

    // experience system (memory_gold material traits)
    public static final StaticModifier<Modifier> EXPERIENCE_REPAIR = MODIFIERS.register("experience_repair", ExperienceRepairModifier::new);
    public static final StaticModifier<Modifier> EXPERIENCE_STRIKE = MODIFIERS.register("experience_strike", ExperienceStrikeModifier::new);
    public static final StaticModifier<Modifier> EXPERIENCE_SHIELD = MODIFIERS.register("experience_shield", ExperienceShieldModifier::new);

    // slot modifiers
    public static final StaticModifier<Modifier> INKINESS_TEMPERING = MODIFIERS.register("inkiness_tempering", InkinessTemperingModifier::new);
    public static final StaticModifier<Modifier> ZHEN_BLIGHT = MODIFIERS.register("zhen_blight", ZhenBlightModifier::new);
    public static final StaticModifier<Modifier> SPIRIT_SIPHON = MODIFIERS.register("spirit_siphon", SpiritSiphonModifier::new);
    public static final StaticModifier<Modifier> XUAN_SHOT = MODIFIERS.register("xuan_shot", XuanShotModifier::new);

    // armor_modifier
    public static final StaticModifier<Modifier> ARMOR_KINGLYWAY = MODIFIERS.register("armor_kingly_way", ArmorKinglyWayModifier::new);
    public static final StaticModifier<Modifier> ARMOR_EATFIRE = MODIFIERS.register("armor_eat_fire", ArmorEatFireModifier::new);
    public static final StaticModifier<Modifier> ARMOR_MARK = MODIFIERS.register("armor_mark", ArmorMarkModifier::new);
    public static final StaticModifier<Modifier> ARMOR_WHITE_GOLD_WARD = MODIFIERS.register("white_gold_ward", WhiteGoldWardModifier::new);

    // bow_modifier
    public static final StaticModifier<Modifier> EVIL_RAID = MODIFIERS.register("evil_raid", EvilRaidModifier::new);

}