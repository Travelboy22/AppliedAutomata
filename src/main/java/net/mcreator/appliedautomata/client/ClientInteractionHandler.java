package net.mcreator.appliedautomata.client;

import net.mcreator.appliedautomata.client.gui.DroneStationScreen;
import net.mcreator.appliedautomata.init.AppliedautomataModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

// Dist.CLIENT ensures this code never runs on a dedicated server, preventing crashes
@Mod.EventBusSubscriber(modid = "appliedautomata", value = Dist.CLIENT)
public class ClientInteractionHandler {

    @SubscribeEvent
    public static void onBlockRightClick(PlayerInteractEvent.RightClickBlock event) {
        
        // Check if the block being clicked is our Drone Station
        if (event.getLevel().getBlockState(event.getPos()).getBlock() == AppliedautomataModBlocks.DRONE_STATION.get()) {
            
            // If the player is holding SHIFT, do nothing. 
            // This allows the Architect's Wand to link to the block without the GUI interrupting!
            if (event.getEntity().isShiftKeyDown()) {
                return;
            }

            // Open the custom Screen
            if (event.getLevel().isClientSide()) {
                Minecraft.getInstance().setScreen(new DroneStationScreen(event.getPos()));
                
                // Cancel the default game logic so it doesn't try to place an item or swing your hand
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }
}