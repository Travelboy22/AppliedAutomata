package net.mcreator.appliedautomata.ae2;

import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;

/** Forwards AE2 grid node events to the Drone Station. */
public final class StationNodeListener implements IGridNodeListener<DroneStationBlockEntity> {

    public static final StationNodeListener INSTANCE = new StationNodeListener();

    private StationNodeListener() {}

    @Override
    public void onSaveChanges(DroneStationBlockEntity station, IGridNode node) {
        station.setChanged();
    }

    @Override
    public void onStateChanged(DroneStationBlockEntity station, IGridNode node, State state) {
        station.onGridStateChanged();
    }

    @Override
    public void onGridChanged(DroneStationBlockEntity station, IGridNode node) {
        station.onGridStateChanged();
    }
}
