package logisticspipes.utils.gui.extension;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

public abstract class GuiExtension {

    private static final float MILLIS_PER_TICK = 50;
    /** How long one animation step takes. */
    private static final float MILLIS_PER_STEP = 5;
    /** Caps a long frame, so a stall does not make the extension jump. */
    private static final double MAX_STEPS = 20;

    @Getter
    @Setter(value = AccessLevel.PACKAGE)
    private boolean extending;
    private int currentW = getMinimumWidth();
    private int currentH = getMinimumHeight();
    @Getter
    private int currentXPos = 0;
    @Getter
    private int currentYPos = 0;
    private int targetYPos = 0;
    private boolean init = true;
    private float pendingMillis;
    private List<Integer> slotList = new ArrayList<>();
    private List<Integer> buttonList = new ArrayList<>();

    public abstract int getFinalWidth();

    public abstract int getFinalHeight();

    public abstract void renderForeground(GuiGraphicsExtractor guiGraphics, int left, int top);

    /**
     * Moves one frame further towards {@code (xPos, yPos)} and towards the open or closed size.
     * Steps are whole pixels, so real time is saved up until it covers at least one.
     */
    public final void update(int xPos, int yPos, DeltaTracker deltaTracker) {
        pendingMillis += deltaTracker.getRealtimeDeltaTicks() * MILLIS_PER_TICK;
        double d = 0;
        if (pendingMillis >= MILLIS_PER_STEP) {
            d = Math.min(pendingMillis / MILLIS_PER_STEP, MAX_STEPS);
            pendingMillis = 0;
        }
        currentXPos = xPos;
        if (yPos > currentYPos + 1 * d && !init) {
            currentYPos += 2 * d;
        } else if (yPos < currentYPos - 1 * d && !init) {
            currentYPos -= 2 * d;
        } else {
            currentYPos = yPos;
        }
        targetYPos = yPos;
        init = false;
        if (extending) {
            if (currentH < getFinalHeight()) {
                currentH += 4 * d;
            } else {
                currentH = getFinalHeight();
            }
            if (currentW < getFinalWidth()) {
                currentW += 2 * d;
            } else {
                currentW = getFinalWidth();
            }
        } else {
            if (currentH > getMinimumHeight()) {
                currentH -= 4 * d;
            } else {
                currentH = getMinimumHeight();
            }
            if (currentW > getMinimumWidth()) {
                currentW -= 2 * d;
            } else {
                currentW = getMinimumWidth();
            }
        }
    }

    public int getMinimumWidth() {
        return 23;
    }

    public int getMinimumHeight() {
        return 26;
    }

    public int getCurrentWidth() {
        return currentW;
    }

    public int getCurrentHeight() {
        return currentH;
    }

    public boolean isFullyExtended() {
        return currentW == getFinalWidth() && currentH == getFinalHeight() && targetYPos == currentYPos;
    }

    public boolean isFullyRetracted() {
        return currentW == getMinimumWidth() && currentH == getMinimumHeight() && targetYPos == currentYPos;
    }

    public void handleMouseOverAt(int xPos, int yPos) {
    }

    public void registerSlot(int id) {
        slotList.add(id);
    }

    public boolean renderSlot(int id) {
        return slotList.contains(id);
    }

    public boolean renderSelectSlot(int id) {
        return slotList.contains(id);
    }

    public void registerButton(int id) {
        buttonList.add(id);
    }

    public boolean renderButton(int id) {
        return buttonList.contains(id);
    }
}
