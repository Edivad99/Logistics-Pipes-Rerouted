package logisticspipes.utils.gui;

import net.minecraft.SharedConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.components.Updatable;

import lombok.Getter;

public class CursorBlink implements Updatable {

    /** Half a second, in ticks of real time. */
    private static final float HALF_PERIOD = (float) SharedConstants.TICKS_PER_SECOND / 2;

    private float elapsed;
    @Getter
    private boolean visible = true;

    @Override
    public void update(DeltaTracker deltaTracker) {
        elapsed += deltaTracker.getRealtimeDeltaTicks();
        if (elapsed > HALF_PERIOD) {
            visible = !visible;
            elapsed = 0;
        }
    }
}
