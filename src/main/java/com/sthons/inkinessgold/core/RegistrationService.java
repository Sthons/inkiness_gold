package com.sthons.inkinessgold.core;

import net.minecraft.world.item.Item;
import slimeknights.mantle.registration.deferred.ItemDeferredRegister;
import slimeknights.mantle.registration.object.ItemObject;

public class RegistrationService {
    private final ItemDeferredRegister itemRegister;

    public RegistrationService(ItemDeferredRegister itemRegister) {
        this.itemRegister = itemRegister;
    }

    public <T extends Item> ItemObject<T> registerItem(String name, Item.Properties props, Class<T> itemClass) {
        return itemRegister.register(name, () -> {
            try {
                return itemClass.getConstructor(Item.Properties.class).newInstance(props);
            } catch (Exception e) {
                throw new RuntimeException("Failed to create item: " + name, e);
            }
        });
    }

    public <T extends Item> ItemObject<T> registerItem(String name, Class<T> itemClass) {
        return registerItem(name, new Item.Properties(), itemClass);
    }
}