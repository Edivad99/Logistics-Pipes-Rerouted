package logisticspipes.utils.gui;

import java.util.function.Consumer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import lombok.Setter;

import logisticspipes.LPConstants;

public class GuiCheckBox extends AbstractButton {

    /**
     * Replaces the old Button.id field removed in 1.20.1
     */
    public final int id;
    @Setter
    private boolean state;
    @Setter
    private Consumer<GuiCheckBox> pressListener = b -> {};

    public GuiCheckBox(int par1, int par2, int par3, int par4, int par5, boolean startState) {
        super(par2, par3, par4, par5, Component.empty());
        this.id = par1;
        state = startState;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        // State is owned by the press listener (they call change()/setState themselves);
        // toggling here too made every click a double flip, i.e. a no-op.
        pressListener.accept(this);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics) {
        if (visible) {
            int mouseX = guiGraphics.mouseX();
            int mouseY = guiGraphics.mouseY();
            boolean hover = mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
            Identifier tex = LPConstants.rl(
                "textures/gui/checkbox-" + (state ? "on" : "out") + (hover ? "-mouse" : "") + ".png");
            guiGraphics.blit(GuiPipeline.TEXTURED, tex, getX(), getY(), 0, 0, width, height, width, height);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput);
    }

    public boolean change() {
        return state = !state;
    }

    public boolean getState() {
        return state;
    }
}
