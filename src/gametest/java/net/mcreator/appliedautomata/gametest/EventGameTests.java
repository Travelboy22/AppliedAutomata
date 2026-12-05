package net.mcreator.appliedautomata.gametest;

import net.mcreator.appliedautomata.api.event.DroneStationEvent;
import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;
import net.mcreator.appliedautomata.build.ObstacleMode;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import static net.mcreator.appliedautomata.gametest.MeGameTests.*;

/**
 * Dev-only tests for the modpack hooks: the Java events on the Forge bus (always), and the KubeJS script events,
 * binding and recipe schema (only when KubeJS is loaded: {@code gradlew runGameTestServer -PwithKubeJS}, which also
 * copies the test script from {@code src/gametest/kubejs} into the run folder). Without KubeJS the KubeJS tests pass
 * straight away, which is the "still works without KubeJS" check.
 */
@GameTestHolder("appliedautomata")
@PrefixGameTestTemplate(false)
public class EventGameTests {

    /** Per test: listeners keyed by station position, so tests running side by side don't see each other's events. */
    private static final Map<BlockPos, Consumer<DroneStationEvent>> LISTENERS = new ConcurrentHashMap<>();

    static {
        // One listener per concrete event class.
        listen(DroneStationEvent.BuildStarted.class);
        listen(DroneStationEvent.BuildFinished.class);
        listen(DroneStationEvent.BuildBlocked.class);
        listen(DroneStationEvent.BlockPlaced.class);
        listen(DroneStationEvent.BlockCleared.class);
    }

    private static <E extends DroneStationEvent> void listen(Class<E> type) {
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, type, event -> {
            Consumer<DroneStationEvent> listener = LISTENERS.get(event.getStationPos());
            if (listener != null) listener.accept(event);
        });
    }

    private static boolean kubeJsLoaded() {
        return ModList.get().isLoaded("kubejs");
    }

    /** A BlockPlaced listener vetoes the bottom layer: 4 of 8 stone placed, 4 back in ME, and BuildFinished reports it. */
    @GameTest(template = "empty8", timeoutTicks = 600)
    public static void blockPlacedCanBeCancelled(GameTestHelper helper) throws Exception {
        DroneStationBlockEntity station = network(helper, "test.litematic", false);
        ServerPlayer builder = player(helper, "vetoed");
        List<DroneStationEvent.BuildFinished> finished = new CopyOnWriteArrayList<>();
        int bottomY = station.getBlockPos().getY() + 3;
        LISTENERS.put(station.getBlockPos(), event -> {
            if (event instanceof DroneStationEvent.BlockPlaced placed && placed.getPos().getY() == bottomY) placed.setCanceled(true);
            if (event instanceof DroneStationEvent.BuildFinished done) finished.add(done);
        });
        int[] stage = {0};
        helper.onEachTick(() -> {
            if (stage[0] == 0 && station.getMainNode().isActive() && station.getBlueprint() != null) {
                insert(station, Items.STONE, 8);
                station.startBuildPhase(ObstacleMode.CLEAR, builder, false);
                stage[0] = 1;
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(stage[0] == 1 && !station.isBuilding, "still building, status " + station.getStatus());
            helper.assertTrue(countBuilt(helper, station, Blocks.STONE) == 4, "placed " + countBuilt(helper, station, Blocks.STONE) + "/4");
            helper.assertTrue(stored(station, Items.STONE) == 4, "ME stone left: " + stored(station, Items.STONE) + " (expected 4)");
            helper.assertTrue(finished.size() == 1, "BuildFinished fired " + finished.size() + " times");
            helper.assertTrue(finished.get(0).isCompleted() && finished.get(0).getSkippedByEvents() == 4,
                "outcome " + finished.get(0).getOutcome() + ", skipped by events " + finished.get(0).getSkippedByEvents());
            LISTENERS.remove(station.getBlockPos());
        });
    }

    /** A cancelled BuildStarted keeps the station idle and takes nothing from storage. */
    @GameTest(template = "empty8", timeoutTicks = 200)
    public static void buildStartedCanBeCancelled(GameTestHelper helper) throws Exception {
        DroneStationBlockEntity station = network(helper, "test.litematic", false);
        ServerPlayer builder = player(helper, "refused");
        boolean[] seen = {false};
        LISTENERS.put(station.getBlockPos(), event -> {
            if (event instanceof DroneStationEvent.BuildStarted started) {
                seen[0] = true;
                started.setCanceled(true);
            }
        });
        int[] stage = {0};
        long[] at = {0};
        helper.onEachTick(() -> {
            if (stage[0] == 0 && station.getMainNode().isActive() && station.getBlueprint() != null) {
                insert(station, Items.STONE, 8);
                station.startBuildPhase(ObstacleMode.CLEAR, builder, false);
                stage[0] = 1;
                at[0] = helper.getTick();
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(stage[0] == 1 && helper.getTick() - at[0] > 40, "waiting");
            helper.assertTrue(seen[0], "BuildStarted never fired");
            helper.assertFalse(station.isBuilding, "the build started anyway");
            helper.assertTrue(countBuilt(helper, station, Blocks.STONE) == 0, "placed blocks");
            helper.assertTrue(stored(station, Items.STONE) == 8, "stone taken: " + stored(station, Items.STONE));
            LISTENERS.remove(station.getBlockPos());
        });
    }

    /** KubeJS: the test script cancels BlockPlaced for the bottom layer of "kubejs_veto.litematic". */
    @GameTest(template = "empty8", timeoutTicks = 600)
    public static void kubeJsBlockPlacedCancel(GameTestHelper helper) throws Exception {
        if (!kubeJsLoaded()) { helper.succeed(); return; }
        DroneStationBlockEntity station = network(helper, "test.litematic", false);
        station.setBlueprintDataLocal("kubejs_veto.litematic", schematic("test.litematic"));
        station.setPreviewOffset(new BlockPos(0, 3, 0));
        ServerPlayer builder = player(helper, "kubejs_veto");
        int[] stage = {0};
        helper.onEachTick(() -> {
            if (stage[0] == 0 && station.getMainNode().isActive() && station.getBlueprint() != null) {
                insert(station, Items.STONE, 8);
                station.startBuildPhase(ObstacleMode.CLEAR, builder, false);
                stage[0] = 1;
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(stage[0] == 1 && !station.isBuilding, "still building, status " + station.getStatus());
            helper.assertTrue(countBuilt(helper, station, Blocks.STONE) == 4, "placed " + countBuilt(helper, station, Blocks.STONE) + "/4");
            helper.assertTrue(stored(station, Items.STONE) == 4, "ME stone left: " + stored(station, Items.STONE));
        });
    }

    /** KubeJS: the test script cancels BuildStarted for "kubejs_refuse.litematic". */
    @GameTest(template = "empty8", timeoutTicks = 200)
    public static void kubeJsBuildStartedCancel(GameTestHelper helper) throws Exception {
        if (!kubeJsLoaded()) { helper.succeed(); return; }
        DroneStationBlockEntity station = network(helper, "test.litematic", false);
        station.setBlueprintDataLocal("kubejs_refuse.litematic", schematic("test.litematic"));
        station.setPreviewOffset(new BlockPos(0, 3, 0));
        ServerPlayer builder = player(helper, "kubejs_refuse");
        int[] stage = {0};
        long[] at = {0};
        helper.onEachTick(() -> {
            if (stage[0] == 0 && station.getMainNode().isActive() && station.getBlueprint() != null) {
                insert(station, Items.STONE, 8);
                station.startBuildPhase(ObstacleMode.CLEAR, builder, false);
                stage[0] = 1;
                at[0] = helper.getTick();
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(stage[0] == 1 && helper.getTick() - at[0] > 40, "waiting");
            helper.assertFalse(station.isBuilding, "the script didn't stop the build");
            helper.assertTrue(stored(station, Items.STONE) == 8, "stone taken: " + stored(station, Items.STONE));
        });
    }

    /** KubeJS: the test script made a guide book recipe with the appliedautomata:guide_book schema. */
    @GameTest(template = "empty8")
    public static void kubeJsRecipeSchema(GameTestHelper helper) {
        if (!kubeJsLoaded()) { helper.succeed(); return; }
        var recipe = helper.getLevel().getServer().getRecipeManager()
            .byKey(new ResourceLocation("kubejs", "aa_test_guide_book"));
        helper.assertTrue(recipe.isPresent(), "the KubeJS guide_book recipe wasn't created");
        helper.assertTrue(recipe.get().getType() == net.minecraft.world.item.crafting.RecipeType.CRAFTING, "wrong recipe type");
        helper.succeed();
    }
}
