package logisticspipes.utils.gui.extension;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.inventory.Slot;

import org.jspecify.annotations.Nullable;

import logisticspipes.utils.gui.LPGuiGraphics;

public class GuiExtensionController {

    public enum GuiSide {
        LEFT,
        RIGHT
    }

    private final List<GuiExtension> extensions = new ArrayList<>();
    private final List<GuiExtension> extensionsToRemove = new ArrayList<>();
    private @Nullable GuiExtension currentlyExtended = null;
    private Map<Slot, Integer> slotMap = new HashMap<>();
    private Map<AbstractWidget, Integer> buttonMap = new HashMap<>();

    private final GuiSide side;

    public GuiExtensionController(GuiSide side) {
        this.side = side;
    }

    /**
     * Advances the extensions' animation and settles which one is open, before the frame is drawn.
     * {@code xPos} is the edge of the gui the extensions hang off, {@code yPos} its top.
     */
    public void update(int xPos, int yPos, DeltaTracker deltaTracker) {
        yPos += 4;
        if (currentlyExtended == null) {
            for (GuiExtension extension : extensions) {
                extension.setExtending(false);
                int height = extension.getCurrentHeight();
                extension.update(left(extension, xPos), yPos, deltaTracker);
                yPos += height;
            }
        } else {
            if (!currentlyExtended.isExtending()) {
                // Retracting: slide back to its own place in the column.
                for (GuiExtension extension : extensions) {
                    if (extension == currentlyExtended) {
                        break;
                    }
                    extension.setExtending(false);
                    yPos += extension.getCurrentHeight();
                }
            }
            currentlyExtended.update(left(currentlyExtended, xPos), yPos, deltaTracker);
            if (!currentlyExtended.isExtending() && currentlyExtended.isFullyRetracted()) {
                currentlyExtended = null;
            }
        }
        if (currentlyExtended != null && extensionsToRemove.contains(currentlyExtended)) {
            currentlyExtended = null;
        }
        extensions.removeAll(extensionsToRemove);
        extensionsToRemove.clear();
    }

    /** Draws the extensions where {@link #update} left them. */
    public void render(GuiGraphicsExtractor guiGraphics, int xPos, int yPos) {
        yPos += 4;
        if (currentlyExtended == null) {
            for (GuiExtension extension : extensions) {
                int bottom = yPos + extension.getCurrentHeight();
                drawExtension(guiGraphics, extension, xPos, yPos, bottom);
                yPos = bottom;
            }
        } else {
            drawExtension(guiGraphics, currentlyExtended, xPos, currentlyExtended.getCurrentYPos(),
                currentlyExtended.getCurrentYPos() + currentlyExtended.getCurrentHeight());
        }
    }

    private void drawExtension(GuiGraphicsExtractor guiGraphics, GuiExtension extension, int xPos, int top,
        int bottom) {
        int left = left(extension, xPos);
        int right = side == GuiSide.LEFT ? xPos + 15 : xPos + extension.getCurrentWidth();
        LPGuiGraphics.drawGuiBackGround(guiGraphics, left, top, right, bottom, 0, true, true,
            side != GuiSide.RIGHT, true, side != GuiSide.LEFT);
        extension.renderForeground(guiGraphics, left + (side == GuiSide.RIGHT ? 20 : 0), top);
    }

    private int left(GuiExtension extension, int xPos) {
        return side == GuiSide.LEFT ? xPos - extension.getCurrentWidth() : xPos - 15;
    }

    public void addExtension(GuiExtension extension) {
        extensions.add(extension);
    }

    public void removeExtension(GuiExtension extension) {
        extensionsToRemove.add(extension);
    }

    public boolean mouseClicked(double x, double y, int k) {
        if (currentlyExtended == null) {
            extensions.stream()
                .filter(extension -> x > extension.getCurrentXPos()
                    && x < extension.getCurrentXPos() + extension.getCurrentWidth() + (side == GuiSide.RIGHT ? 15 : 0)
                    && y > extension.getCurrentYPos() && y < extension.getCurrentYPos() + extension.getCurrentHeight())
                .forEach(extension -> {
                    currentlyExtended = extension;
                    currentlyExtended.setExtending(true);
                });
        } else {
            if (x > currentlyExtended.getCurrentXPos()
                && x < currentlyExtended.getCurrentXPos() + currentlyExtended.getCurrentWidth() + (
                side == GuiSide.RIGHT ? 15 : 0) && y > currentlyExtended.getCurrentYPos()
                && y < currentlyExtended.getCurrentYPos() + currentlyExtended.getCurrentHeight()) {
                currentlyExtended.setExtending(false);
            }
        }
        return false;
    }

    public void mouseOver(int i, int j) {
        int x = i;
        int y = j;
        if (currentlyExtended == null) {
            for (GuiExtension extension : extensions) {
                if (x > extension.getCurrentXPos() && x < extension.getCurrentXPos() + extension.getCurrentWidth() + (
                    side == GuiSide.RIGHT ?
                        15 :
                        0) && y > extension.getCurrentYPos()
                    && y < extension.getCurrentYPos() + extension.getCurrentHeight()) {
                    extension.handleMouseOverAt(x, y);
                    return;
                }
            }
        } else {
            if (x > currentlyExtended.getCurrentXPos()
                && x < currentlyExtended.getCurrentXPos() + currentlyExtended.getCurrentWidth() + (
                side == GuiSide.RIGHT ? 15 : 0) && y > currentlyExtended.getCurrentYPos()
                && y < currentlyExtended.getCurrentYPos() + currentlyExtended.getCurrentHeight()) {
                currentlyExtended.handleMouseOverAt(x, y);
                return;
            }
        }
    }

    public int registerControlledSlot(Slot slot) {
        int size = slotMap.size();
        slotMap.put(slot, size);
        return size;
    }

    public boolean renderSlot(Slot slot) {
        if (!slotMap.containsKey(slot)) {
            return true;
        }
        if (currentlyExtended == null) {
            return false;
        }
        if (!currentlyExtended.isFullyExtended()) {
            return false;
        }
        int id = slotMap.get(slot);
        return currentlyExtended.renderSlot(id);
    }

    public boolean renderSelectSlot(Slot slot) {
        if (!slotMap.containsKey(slot)) {
            return true;
        }
        if (currentlyExtended == null) {
            return false;
        }
        if (!currentlyExtended.isFullyExtended()) {
            return false;
        }
        int id = slotMap.get(slot);
        return currentlyExtended.renderSelectSlot(id);
    }

    public int registerControlledButton(AbstractWidget button) {
        int size = buttonMap.size();
        buttonMap.put(button, size);
        return size;
    }

    public boolean renderButtonControlled(AbstractWidget button) {
        return buttonMap.containsKey(button);
    }

    public boolean renderButton(AbstractWidget button) {
        if (!buttonMap.containsKey(button)) {
            return true;
        }
        if (currentlyExtended == null) {
            return false;
        }
        if (!currentlyExtended.isFullyExtended()) {
            return false;
        }
        int id = buttonMap.get(button);
        return currentlyExtended.renderButton(id);
    }

    public void clear() {
        extensions.clear();
        extensionsToRemove.clear();
        currentlyExtended = null;
    }

    public void retract() {
        if (currentlyExtended != null) {
            currentlyExtended.setExtending(false);
        }
    }

    public List<Rectangle> getGuiExtraAreas() {
        List<Rectangle> list = new ArrayList<>();
        if (currentlyExtended == null) {
            for (GuiExtension extension : extensions) {
                list.add(new Rectangle(extension.getCurrentXPos(), extension.getCurrentYPos(),
                    extension.getCurrentWidth() + (side == GuiSide.RIGHT ? 15 : 0), extension.getCurrentHeight()));
            }
        } else {
            list.add(new Rectangle(currentlyExtended.getCurrentXPos(), currentlyExtended.getCurrentYPos(),
                currentlyExtended.getCurrentWidth() + (side == GuiSide.RIGHT ? 15 : 0),
                currentlyExtended.getCurrentHeight()));
        }
        return list;
    }
}
