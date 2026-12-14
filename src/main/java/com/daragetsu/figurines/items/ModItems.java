package com.daragetsu.figurines.items;

import com.daragetsu.figurines.blocks.ModBlocks;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.daragetsu.figurines.Figurines.MODID;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<BlockItem> FIGURINE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("figurine_block", ModBlocks.FIGURINE_BLOCK);

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
