package logisticspipes.utils.gui;

import java.util.function.Consumer;

import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

import lombok.Getter;
import lombok.Setter;

import logisticspipes.utils.Color;

public class SmallGuiButton extends AbstractButton {

    /** Identifies the button to the screen's click handler. */
    public final int id;
    private final int stringOffset;
    @Getter
    @Setter
    private Consumer<SmallGuiButton> pressListener = b -> {};

    public SmallGuiButton(int buttonId, int x, int y, int width, int height, String label) {
        this(buttonId, x, y, width, height, Component.literal(label), 0);
    }

    public SmallGuiButton(int buttonId, int x, int y, int width, int height, Component label) {
        this(buttonId, x, y, width, height, label, 0);
    }

    public SmallGuiButton(int buttonId, int x, int y, int width, int height, String label, int offset) {
        this(buttonId, x, y, width, height, Component.literal(label), offset);
    }

    public SmallGuiButton(int buttonId, int x, int y, int width, int height, Component label, int offset) {
        super(x, y, width, height, label);
        this.id = buttonId;
        this.stringOffset = offset;
    }

    public SmallGuiButton(int buttonId, int x, int y, String label) {
        super(x, y, 20, 20, Component.literal(label));
        this.id = buttonId;
        this.stringOffset = 0;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        pressListener.accept(this);
    }

    /**
     * Like {@code renderDefaultLabel}, but with the label offset vertically by
     * {@code stringOffset}. The {@link ActiveTextCollector} takes a vertical band, and the colour
     * rides on the component's style.
     */
    @Override
    protected void extractContents(GuiGraphicsExtractor guiGraphics) {
        extractDefaultSprite(guiGraphics);
        Component message = getMessage().copy().withStyle(style -> style.withColor(getLabelTextColor()));
        guiGraphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE)
            .acceptScrollingWithDefaultCenter(
                message,
                this.getX() + TEXT_MARGIN,
                this.getX() + this.getWidth() - TEXT_MARGIN,
                this.getY() + stringOffset,
                this.getY() + this.getHeight() + stringOffset);
    }

    @Override
    public int getLabelTextColor() {
        if (!active) {
            return Color.getValue(Color.GREY);
        }
        return isHovered() ? Color.getValue(Color.LIGHT_YELLOW) : Color.getValue(Color.LIGHTER_GREY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput);
    }
}
