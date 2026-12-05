package net.mcreator.appliedautomata.network;

import net.mcreator.appliedautomata.init.AppliedautomataModBlocks;
import net.mcreator.appliedautomata.security.StationSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Server side of right-clicking a Drone Station: grants the station session (see {@link StationSessions}) that every
 * station packet requires, but only when no claim or protection mod refused the click. Also stops the click from
 * placing the held item against the station.
 */
@Mod.EventBusSubscriber(modid = "appliedautomata")
public class ServerInteractionHandler {

    /**
     * LOWEST priority and cancelled events are not received: we only get here if no claim/protection
     * mod objected to this player clicking the station. That's what grants the station session.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().getBlockState(event.getPos()).getBlock() != AppliedautomataModBlocks.DRONE_STATION.get()) return;

        // Sneak-clicking is for linking the Architect's Wand (the wand grants the session itself).
        if (event.getEntity().isShiftKeyDown()) return;

        // Some protection mods block interactions by denying block use instead of cancelling the event:
        // respect that too, so they can't be bypassed through the station's menu.
        if (event.getEntity() instanceof ServerPlayer player && event.getUseBlock() != Event.Result.DENY) {
            StationSessions.grant(player, event.getPos());
        }

        // Cancels the vanilla block placement behavior globally
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
