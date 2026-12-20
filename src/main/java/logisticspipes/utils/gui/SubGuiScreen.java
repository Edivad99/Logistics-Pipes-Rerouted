package logisticspipes.utils.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import logisticspipes.client.gui.screen.LogisticsBaseGuiScreen;

public abstract class SubGuiScreen extends Screen implements ISubGuiController, IGuiAccess {

    protected int guiLeft;
    protected int guiTop;
    protected int xCenter;
    protected int yCenter;
    @Getter
    protected int right;
    @Getter
    protected int bottom;
    protected int xSize;
    protected int ySize;

    // Named after AbstractContainerScreen's current accessors rather than after the fields, so a
    // popup and a container screen look the same through IGuiAccess.
    @Override
    public int getLeftPos() {
        return guiLeft;
    }

    @Override
    public int getTopPos() {
        return guiTop;
    }

    @Override
    public int getImageWidth() {
        return xSize;
    }

    @Override
    public int getImageHeight() {
        return ySize;
    }

    protected int xCenterOffset;
    protected int yCenterOffset;
    protected @Nullable ISubGuiController controller;
    @Nullable
    private SubGuiScreen subGui;

    public SubGuiScreen(int xSize, int ySize, int xOffset, int yOffset) {
        super(Component.empty());
        this.xSize = xSize;
        this.ySize = ySize;
        xCenterOffset = xOffset;
        yCenterOffset = yOffset;
    }

    @Override
    public void init() {
        super.init();
        guiLeft = width / 2 - xSize / 2 + xCenterOffset;
        guiTop = height / 2 - ySize / 2 + yCenterOffset;

        right = width / 2 + xSize / 2 + xCenterOffset;
        bottom = height / 2 + ySize / 2 + yCenterOffset;

        xCenter = (right + guiLeft) / 2;
        yCenter = (bottom + guiTop) / 2;
    }

    public void register(ISubGuiController gui) {
        controller = gui;
    }

    public void exitGui() {
        controller.resetSubGui();
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (subGui != null) {
            return subGui.charTyped(event);
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (subGui != null) {
            return subGui.keyPressed(event);
        }
        if (event.isEscape()) { // close only this popup, not the whole GUI
            exitGui();
            return true;
        }
        EditBox editing = InputBar.focusedAmong(children());
        if (editing != null) {
            if (event.key() != InputConstants.KEY_TAB) {
                editing.keyPressed(event);
                return true;
            }
            InputBar.releaseUntrackedFocus(editing, this);
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (subGui != null) {
            return subGui.keyReleased(event);
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (subGui != null) {
            return subGui.mouseClicked(event, doubleClick);
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (subGui != null) {
            return subGui.mouseReleased(event);
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (subGui != null) {
            return subGui.mouseDragged(event, dragX, dragY);
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (subGui != null) {
            return subGui.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        // Background is drawn by extractGuiBackground() — suppress Screen's renderMenuBackground overlay
    }

    /** Nested popups are not widgets of this screen, so pass the frame update on by hand. */
    @Override
    public void update(DeltaTracker deltaTracker) {
        super.update(deltaTracker);
        if (subGui != null) {
            subGui.update(deltaTracker);
        }
    }

    @Override
    public final void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        // A new stratum draws above everything before it; nested popups each open their own.
        guiGraphics.nextStratum();
        extractGuiBackground(guiGraphics);
        super.extractRenderState(guiGraphics);
        this.extractLabels(guiGraphics);
        if (subGui != null) {
            if (!subGui.hasSubGui()) {
                // Same intent as in LogisticsBaseGuiScreen<?>: dim what this popup covers, nothing else.
                extractTransparentBackground(guiGraphics);
            }
            // Nested popups stack: each one lifts itself another step above the one it covers.
            subGui.extractRenderState(guiGraphics);
        }
        renderToolTips(guiGraphics);
    }

    protected void renderToolTips(GuiGraphicsExtractor guiGraphics) {
    }

    protected void extractLabels(GuiGraphicsExtractor guiGraphics) {
    }

    protected abstract void extractGuiBackground(GuiGraphicsExtractor guiGraphics);

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (subGui != null) {
            subGui.resize(width, height);
        }
    }

    @Override
    public void resetSubGui() {
        subGui = null;
    }

    @Override
    public boolean hasSubGui() {
        return subGui != null;
    }

    @Override
    public @Nullable SubGuiScreen getSubGui() {
        return subGui;
    }

    @Override
    public void setSubGui(SubGuiScreen gui) {
        if (subGui == null) {
            subGui = gui;
            subGui.register(this);
            subGui.init(width, height);
        }
    }

    @Override
    public LogisticsBaseGuiScreen<?> getBaseScreen() {
        return controller.getBaseScreen();
    }
}
