package net.mcreator.appliedautomata.compat.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import net.mcreator.appliedautomata.api.event.DroneStationEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;

import java.util.function.Function;

/**
 * Optional KubeJS support (KubeJS 2001.x for Forge 1.20.1). This class is named in {@code kubejs.plugins.txt}, so only
 * KubeJS ever loads it: without KubeJS installed none of the {@code compat.kubejs} classes are touched, and KubeJS is
 * only a compileOnly dependency, never bundled.
 *
 * <p>What it adds:
 * <ul>
 *   <li>The {@code AppliedAutomataEvents} script event group ({@link AppliedAutomataKubeEvents}). Each script event
 *       is fed from the matching {@link DroneStationEvent} on the Forge bus; {@code event.cancel()} in a script
 *       cancels the Java event.</li>
 *   <li>The {@code AppliedAutomata} binding ({@link AppliedAutomataBindings}): small helpers for scripts.</li>
 *   <li>The recipe schema for {@code appliedautomata:guide_book}, so {@code event.recipes.appliedautomata.guide_book()}
 *       works in recipe scripts.</li>
 * </ul>
 * The 1.21.1 (KubeJS 2101) version of this class differs: there the plugin is an interface and the schema is a data file.
 */
public class AppliedAutomataKubeJSPlugin extends KubeJSPlugin {

    @Override
    public void init() {
        // Bridge the mod's own events to the script events. Listeners only cost anything when a script listens.
        bridge(DroneStationEvent.BuildStarted.class, AppliedAutomataKubeEvents.BUILD_STARTED, AppliedAutomataKubeEvents.BuildStarted::new);
        bridge(DroneStationEvent.BuildFinished.class, AppliedAutomataKubeEvents.BUILD_FINISHED, AppliedAutomataKubeEvents.BuildFinished::new);
        bridge(DroneStationEvent.BuildBlocked.class, AppliedAutomataKubeEvents.BUILD_BLOCKED, AppliedAutomataKubeEvents.BuildBlocked::new);
        bridge(DroneStationEvent.BlockPlaced.class, AppliedAutomataKubeEvents.BLOCK_PLACED, AppliedAutomataKubeEvents.BlockPlaced::new);
        bridge(DroneStationEvent.BlockCleared.class, AppliedAutomataKubeEvents.BLOCK_CLEARED, AppliedAutomataKubeEvents.BlockCleared::new);
    }

    /** Posts {@code wrap(event)} to the script handler; a script's {@code event.cancel()} cancels cancellable events. */
    private static <E extends DroneStationEvent> void bridge(Class<E> type, EventHandler handler, Function<E, EventJS> wrap) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, type, event -> {
            if (!handler.hasListeners()) return;
            var result = handler.post(wrap.apply(event));
            if (event.isCancelable() && result.interruptFalse()) event.setCanceled(true);
        });
    }

    @Override
    public void registerEvents() {
        AppliedAutomataKubeEvents.GROUP.register();
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        event.add("AppliedAutomata", AppliedAutomataBindings.class);
    }

    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        // The guide book recipe has no ingredients or result of its own (see GuideBookRecipe): a "special" recipe.
        event.namespace("appliedautomata").special("guide_book");
    }
}