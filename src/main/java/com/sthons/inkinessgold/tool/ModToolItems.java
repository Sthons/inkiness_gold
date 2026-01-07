package com.sthons.inkinessgold.tool;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.ModModule;
import com.sthons.inkinessgold.item.ModCommonItems;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModToolItems extends ModModule {
    public static final ItemObject<ModifiableItem> war_scythe = ITEMS.register("war_scythe",
            () -> new ModifiableItem(NonStackItem, ToolsDefinitions.WAR_SCYTHE));

    public static final RegistryObject<CreativeModeTab> tabTool = CREATIVE_TABS.register(
            "tool", () -> CreativeModeTab.builder().title(InkinessGoldMod.makeTranslation("itemGroup", "tool"))
                    .icon(() -> ModToolItems.war_scythe.get().getRenderTool())
                    .displayItems(ModToolItems::addTabItems)
                    .withTabsBefore(ModCommonItems.tab.getId())
                    .build());

    private static void addTabItems(CreativeModeTab.ItemDisplayParameters itemDisplayParameters,
            CreativeModeTab.Output output) {
        Consumer<ItemStack> tab = output::accept;
        acceptTool(tab, war_scythe);
    }

    private static void acceptTool(Consumer<ItemStack> output, Supplier<? extends IModifiable> tool) {
        ToolBuildHandler.addVariants(output, tool.get(), "");
    }

    private static void acceptPart(Consumer<ItemStack> output, Supplier<? extends IMaterialItem> item) {
        item.get().addVariants(output, "");
    }

}
