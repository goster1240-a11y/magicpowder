package com.magicpowder.client;

import com.magicpowder.InputLatch;
import com.magicpowder.MagicPowderMod;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MagicPowderMod.MOD_ID, value = Dist.CLIENT)
public final class ClientInputHandler {
    /** One press of the use button performs at most one powder action. */
    @SubscribeEvent
    public static void onUseKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isUseItem() && InputLatch.isLatched()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !Minecraft.getInstance().options.keyUse.isDown()) {
            InputLatch.release();
        }
    }

    private ClientInputHandler() {
    }
}
