package com.magicpowder.registry;

import com.magicpowder.MagicPowderMod;
import com.magicpowder.item.MagicPowderItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MagicPowderMod.MOD_ID);

    public static final RegistryObject<Item> MAGIC_POWDER =
            ITEMS.register("magic_powder", () -> new MagicPowderItem(new Item.Properties()));

    private ModItems() {
    }
}
