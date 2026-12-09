package logisticspipes.utils.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class GuiStringHandlerButton extends Button {

    private final StringHandler handler;

    public GuiStringHandlerButton(int x, int y, int width, int height, StringHandler handler, Runnable onPress) {
        super(x, y, width, height, handler.getContent(), b -> onPress.run(), DEFAULT_NARRATION);
        this.handler = handler;
    }

    /**
     * Draws like {@code Button.Plain}, after refreshing the message.
     */
    @Override
    protected void extractContents(GuiGraphicsExtractor guiGraphics) {
        setMessage(handler.getContent());
        extractDefaultSprite(guiGraphics);
        extractDefaultLabel(guiGraphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }

    public interface StringHandler {

        Component getContent();
    }

}
