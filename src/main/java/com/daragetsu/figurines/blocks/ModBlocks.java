package com.daragetsu.figurines.blocks;

import com.daragetsu.figurines.blocks.figurine_block.FigurineBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.daragetsu.figurines.Figurines.MODID;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredBlock<Block> FIGURINE_BLOCK = BLOCKS.registerBlock("figurine_block", p -> new FigurineBlock(p.mapColor(MapColor.STONE).noOcclusion()));

    public static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
    }
}
