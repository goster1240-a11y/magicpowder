package com.magicpowder.registry;

import com.magicpowder.MagicPowderMod;
import com.magicpowder.block.MagicPowderPileBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MagicPowderMod.MOD_ID);

    public static final RegistryObject<Block> MAGIC_POWDER_PILE = BLOCKS.register("magic_powder_pile",
            () -> new MagicPowderPileBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .instabreak()
                    .noCollission()
                    .noOcclusion()
                    .sound(SoundType.SAND)
                    .pushReaction(PushReaction.DESTROY)));

    private ModBlocks() {
    }
}
