package logisticspipes.client.gui.screen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import logisticspipes.LPConstants;
import logisticspipes.Translations;
import logisticspipes.api.property.IBitSet;
import logisticspipes.interfaces.IFuzzySlot;
import logisticspipes.network.bidirectional.FuzzySlotFlagsMessage;
import logisticspipes.utils.Color;
import logisticspipes.utils.FuzzyFlag;
import logisticspipes.utils.FuzzyUtil;
import logisticspipes.utils.gui.IGuiAccess;
import logisticspipes.utils.gui.IItemTextureRenderSlot;
import logisticspipes.utils.gui.IRenderSlot;
import logisticspipes.utils.gui.ISmallColorRenderSlot;
import logisticspipes.utils.gui.ISubGuiController;
import logisticspipes.utils.gui.InputBar;
import logisticspipes.utils.gui.LPGuiGraphics;
import logisticspipes.utils.gui.SubGuiScreen;
import logisticspipes.utils.gui.extension.GuiExtensionController;
import logisticspipes.utils.gui.extension.GuiExtensionController.GuiSide;

public abstract class LogisticsBaseGuiScreen<T extends AbstractContainerMenu>
    extends AbstractContainerScreen<T> implements ISubGuiController, IGuiAccess {

    protected static final Identifier ITEMSINK = LPConstants.rl("textures/gui/itemsink.png");
    protected final int xCenterOffset;
    protected final int yCenterOffset;
    private final List<EditBox> textFields = new ArrayList<>();
    private final Queue<Runnable> renderAtTheEnd = new LinkedList<>();
    @Getter
    protected int right;
    @Getter
    protected int bottom;
    protected int xCenter;
    protected int yCenter;
    protected List<IRenderSlot> slots = new ArrayList<>();
    protected GuiExtensionController extensionControllerLeft = new GuiExtensionController(GuiSide.LEFT);
    protected GuiExtensionController extensionControllerRight = new GuiExtensionController(GuiSide.RIGHT);
    /**
     * Compatibility bridge: mirrors widgets added via addRenderableWidget so old buttonList.get(i) still works.
     */
    protected List<AbstractWidget> buttonList = new ArrayList<>();
    /**
     * Panel size, standing in for {@code imageWidth} / {@code imageHeight}.
     *
     * <p>26.1.2 made those final: they are constructor arguments of
     * {@code AbstractContainerScreen} now. LP cannot use them, because several of its screens
     * resize themselves after construction -- the crafting pipe grows for its satellite rows, the
     * request table widens and narrows as the recipe panel is toggled -- so the size is kept here
     * instead. Nothing is lost: LP already computed its own {@code leftPos}/{@code topPos} in
     * {@link #init()} rather than relying on vanilla's centring.</p>
     */
    protected int panelWidth;
    protected int panelHeight;
    @Nullable
    private SubGuiScreen subGui;
    @Nullable
    private AbstractWidget selectedButton;
    private int currentDrawScreenMouseX;
    private int currentDrawScreenMouseY;
    private static final int FUZZY_LINE_HEIGHT = 10;

    private @Nullable IFuzzySlot fuzzySlot;
    private boolean fuzzySlotActiveGui;
    private int fuzzySlotGuiHoverTime;

    public LogisticsBaseGuiScreen(T container) {
        super(container, Minecraft.getInstance().player.getInventory(), Component.empty());
        xCenterOffset = 0;
        yCenterOffset = 0;
    }

    public LogisticsBaseGuiScreen(T container, Inventory inventory, Component title,
        int panelWidth, int panelHeight, int xCenterOffset, int yCenterOffset) {
        super(container, inventory, title);
        this.panelWidth = panelWidth;
        this.panelHeight = panelHeight;
        this.xCenterOffset = xCenterOffset;
        this.yCenterOffset = yCenterOffset;
    }

    public LogisticsBaseGuiScreen(T container, int panelWidth, int panelHeight, int xCenterOffset,
        int yCenterOffset) {
        super(container, Minecraft.getInstance().player.getInventory(), Component.empty());
        this.panelWidth = panelWidth;
        this.panelHeight = panelHeight;
        this.xCenterOffset = xCenterOffset;
        this.yCenterOffset = yCenterOffset;
    }

    public int getCurrentMouseX() {
        return currentDrawScreenMouseX;
    }

    public int getCurrentMouseY() {
        return currentDrawScreenMouseY;
    }

    /**
     * The panel size as everyone outside LP sees it.
     *
     * <p>The fields behind these are final and were filled in by the three-argument
     * {@code AbstractContainerScreen} constructor, which defaults them to 176x166 -- so without
     * this override every LP screen, whatever its real size, claims to be a vanilla-sized chest
     * panel. Vanilla itself only uses them for centring, which LP does not rely on, but other mods
     * read them to keep clear of the window: JEI asks {@code getImageWidth}/{@code getImageHeight}
     * to place its ingredient list, and drew it straight over the request table.</p>
     */
    @Override
    public int getImageWidth() {
        return panelWidth;
    }

    @Override
    public int getImageHeight() {
        return panelHeight;
    }

    /**
     * Whether a click lands outside the panel -- which is what throws the carried stack away.
     */
    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY) {
        return mouseX < leftPos || mouseY < topPos
            || mouseX >= leftPos + panelWidth || mouseY >= topPos + panelHeight;
    }

    @Override
    public void init() {
        super.init();
        buttonList.clear();
        leftPos = width / 2 - panelWidth / 2 + xCenterOffset;
        topPos = height / 2 - panelHeight / 2 + yCenterOffset;
        // super.init() placed the slot widgets against vanilla's panel position; place them against LP's.
        updateSlotWidgets();

        right = width / 2 + panelWidth / 2 + xCenterOffset;
        bottom = height / 2 + panelHeight / 2 + yCenterOffset;

        xCenter = (right + leftPos) / 2;
        yCenter = (bottom + topPos) / 2;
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

    /**
     * Vanilla calls this once per frame, from {@code extractRenderStateWithTooltipAndSubtitles},
     * in its own stratum ahead of the one the widgets go into -- so everything drawn here lands
     * underneath them without any ordering care of LP's own.
     */
    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        super.extractBackground(guiGraphics);
        extractGuiBackground(guiGraphics);
    }

    /**
     * The panel chrome, drawn behind the widgets.
     *
     * <p>This used to be {@code AbstractContainerScreen#renderBg}, which 26.1.2 removed: a container
     * screen now paints its own background by overriding {@link #extractBackground}, the way
     * {@code AbstractFurnaceScreen} does. LP keeps a hook of its own only because dozens of screens
     * override it and because the argument order differs.</p>
     *
     * <p>Same name and argument order as {@code SubGuiScreen.extractGuiBackground}, which is the
     * matching hook on the popup side.</p>
     */
    protected void extractGuiBackground(GuiGraphicsExtractor guiGraphics) {
        renderExtensions(guiGraphics);
    }

    /**
     * Moves the side extensions and shows or hides the buttons they control before the frame is
     * drawn, so extraction only reads that state.
     */
    @Override
    public void update(DeltaTracker deltaTracker) {
        super.update(deltaTracker);
        extensionControllerLeft.update(leftPos, topPos, deltaTracker);
        extensionControllerRight.update(leftPos + panelWidth, topPos, deltaTracker);
        checkButtons();
        if (subGui != null) {
            subGui.update(deltaTracker);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        currentDrawScreenMouseX = guiGraphics.mouseX();
        currentDrawScreenMouseY = guiGraphics.mouseY();
        if (subGui != null) {
            // The mouse is hidden from the screen underneath, so nothing there highlights or shows a
            // tooltip while the popup has the pointer.
            guiGraphics.extractWithoutMouse(() -> super.extractRenderState(guiGraphics));
            subGui.extractRenderState(guiGraphics);
        } else {
            super.extractRenderState(guiGraphics);
            for (IRenderSlot slot : slots) {
                int localMouseX = guiGraphics.mouseX() - leftPos;
                int localMouseY = guiGraphics.mouseY() - topPos;
                int mouseXMax = localMouseX - slot.getSize();
                int mouseYMax = localMouseY - slot.getSize();
                if (slot.getXPos() < localMouseX && slot.getXPos() > mouseXMax && slot.getYPos() < localMouseY
                    && slot.getYPos() > mouseYMax) {
                    if (slot.displayToolTip()) {
                        if (slot.getToolTipText() != null && !slot.getToolTipText().isEmpty()) {
                            ArrayList<String> list = new ArrayList<>();
                            list.add(slot.getToolTipText());
                            LPGuiGraphics.drawToolTip(guiGraphics, guiGraphics.mouseX(), guiGraphics.mouseY(), list,
                                ChatFormatting.WHITE);
                        }
                    }
                }
            }
            renderToolTips(guiGraphics);
        }
        Runnable run = renderAtTheEnd.poll();
        while (run != null) {
            run.run();
            run = renderAtTheEnd.poll();
        }
    }

    protected void renderExtensions(GuiGraphicsExtractor guiGraphics) {
        extensionControllerLeft.render(guiGraphics, leftPos, topPos);
        extensionControllerRight.render(guiGraphics, leftPos + panelWidth, topPos);
    }

    /** Gives every slot of the menu an {@link LPSlotWidget}, so the screen decides which slots are present. */
    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        for (Slot slot : menu.slots) {
            widgets.add(new LPSlotWidget(slot));
        }
        setSlotWidgets(widgets);
    }

    /**
     * Whether {@code slot} is present in the current state of the screen -- a slot that fails here is neither
     * drawn nor interactive. Subclasses narrow this.
     */
    protected boolean shouldRenderSlot(Slot slot) {
        return extensionControllerLeft.renderSlot(slot) && extensionControllerRight.renderSlot(slot);
    }

    /**
     * Whether the cursor is on {@code slot}: the slot must be present, and the cursor inside the same 18x18
     * area its {@link SlotWidget} reacts to. Coordinates are screen coordinates.
     */
    protected boolean isHovering(Slot slot, double mouseX, double mouseY) {
        return shouldRenderSlot(slot) && isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY);
    }

    private void onRenderSlot(GuiGraphicsExtractor guiGraphics, Slot slot) {
        if (slot instanceof IFuzzySlot fuzzy) {
            final IBitSet set = fuzzy.getFuzzyFlags();
            final List<FuzzyFlag> offered = offeredFlags(fuzzy);
            int x1 = slot.x;
            int y1 = slot.y;
            // GL_LIGHTING removed — use shaders
            if (isSet(offered, set, FuzzyFlag.USE_ORE_DICT)) {
                guiGraphics.fill(x1 + 8, y1 - 1, x1 + 17, y1, 0xFFFF4040);
                guiGraphics.fill(x1 + 16, y1, x1 + 17, y1 + 8, 0xFFFF4040);
            }
            if (isSet(offered, set, FuzzyFlag.IGNORE_DAMAGE)) {
                guiGraphics.fill(x1 - 1, y1 - 1, x1 + 8, y1, 0xFF40FF40);
                guiGraphics.fill(x1 - 1, y1, x1, y1 + 8, 0xFF40FF40);
            }
            if (isSet(offered, set, FuzzyFlag.IGNORE_NBT)) {
                guiGraphics.fill(x1 - 1, y1 + 16, x1 + 8, y1 + 17, 0xFF4040FF);
                guiGraphics.fill(x1 - 1, y1 + 8, x1, y1 + 17, 0xFF4040FF);
            }
            if (isSet(offered, set, FuzzyFlag.USE_ORE_CATEGORY)) {
                guiGraphics.fill(x1 + 8, y1 + 16, x1 + 17, y1 + 17, 0xFF7F7F40);
                guiGraphics.fill(x1 + 16, y1 + 8, x1 + 17, y1 + 17, 0xFF7F7F40);
            }
            final boolean mouseOver = this.isMouseOverSlot(slot, currentDrawScreenMouseX, currentDrawScreenMouseY);
            if (mouseOver) {
                if (fuzzySlot == slot) {
                    fuzzySlotGuiHoverTime++;
                    if (fuzzySlotGuiHoverTime >= 10) {
                        fuzzySlotActiveGui = true;
                    }
                } else {
                    fuzzySlot = (IFuzzySlot) slot;
                    fuzzySlotGuiHoverTime = 0;
                    fuzzySlotActiveGui = false;
                }
            }
            if (fuzzySlotActiveGui && fuzzySlot == slot) {
                if (!mouseOver) {
                    //Check within FuzzyGui
                    if (!isHovering(slot.x, slot.y + 16, 60, fuzzyPanelHeight(fuzzy) + 5,
                        currentDrawScreenMouseX, currentDrawScreenMouseY)) {
                        fuzzySlotActiveGui = false;
                        fuzzySlot = null;
                    }
                }
                final int posX = slot.x + leftPos;
                final int posY = slot.y + 17 + topPos;
                final int panelHeight = fuzzyPanelHeight(fuzzy);
                renderAtTheEnd.add(() -> {
                    LPGuiGraphics.drawGuiBackGround(guiGraphics, posX, posY, posX + 61, posY + panelHeight, 0.0f,
                        true, true, true, true, true);
                    for (int i = 0; i < offered.size(); i++) {
                        final FuzzyFlag flag = offered.get(i);
                        guiGraphics.text(minecraft.font,
                            Component.translatable(Translations.Screen.enumValue("fuzzy", flag)),
                            posX + 5, posY + 5 + i * FUZZY_LINE_HEIGHT,
                            FuzzyUtil.get(set, flag) ? colorOf(flag) : 0xFF404040, false);
                    }
                });
            }
        }
    }

    /**
     * LP's own "is the cursor on this slot" test, used by the fuzzy-slot markers and the slot-finder flows.
     * <p>
     * Presence and bounds come from {@link #isHovering(Slot, double, double)}, so the extension and per-tab
     * filters live in {@link #shouldRenderSlot} only. Two conditions remain on top, and neither is about
     * whether the slot is drawn: an extension may keep a slot visible but inert (the crafting pipe's liquid
     * extension does exactly that until a satellite is chosen), and the open fuzzy panel swallows the cursor
     * from the slots it covers.
     */
    protected boolean isMouseOverSlot(Slot slot, int mouseX, int mouseY) {
        if (!isHovering(slot, mouseX, mouseY)) {
            return false;
        }
        if (!extensionControllerLeft.renderSelectSlot(slot) || !extensionControllerRight.renderSelectSlot(slot)) {
            return false;
        }
        return !isMouseInFuzzyPanel(currentDrawScreenMouseX, currentDrawScreenMouseY);
    }

    /** The flags the slot offers, in panel order: by bit index, not by declaration order. */
    private static List<FuzzyFlag> offeredFlags(IFuzzySlot slot) {
        return Arrays.stream(FuzzyFlag.values())
            .filter(slot.getUsedFlags()::contains)
            .sorted(Comparator.comparingInt(FuzzyFlag::getBit))
            .toList();
    }

    private static boolean isSet(List<FuzzyFlag> offered, IBitSet set, FuzzyFlag flag) {
        return offered.contains(flag) && FuzzyUtil.get(set, flag);
    }

    private static int fuzzyPanelHeight(IFuzzySlot slot) {
        return offeredFlags(slot).size() * FUZZY_LINE_HEIGHT + 7;
    }

    private static int colorOf(FuzzyFlag flag) {
        return switch (flag) {
            case USE_ORE_DICT -> 0xFFFF4040;
            case IGNORE_DAMAGE -> 0xFF40FF40;
            case IGNORE_NBT -> 0xFF4040FF;
            case USE_ORE_CATEGORY -> 0xFF7F7F40;
        };
    }

    private boolean isMouseInFuzzyPanel(int x, int y) {
        if (!fuzzySlotActiveGui || fuzzySlot == null) {
            return false;
        }
        return isHovering(fuzzySlot.getX(), fuzzySlot.getY() + 16, 60, fuzzyPanelHeight(fuzzySlot) + 5, x, y);
    }

    /**
     * A slot widget that follows {@link #shouldRenderSlot}: while its slot is not present the widget is not
     * visible, so it is neither drawn nor highlighted, shows no tooltip, and takes no hover, click or drag.
     * After drawing the slot it adds the fuzzy-flag markers; they belong to the screen underneath, so they
     * stay hidden while a popup is up -- otherwise they would draw over it.
     */
    private class LPSlotWidget extends SlotWidget {

        LPSlotWidget(Slot slot) {
            super(slot, LogisticsBaseGuiScreen.this.minecraft, imageWidth, leftPos, topPos,
                SlotWidget.defaultTooltip(LogisticsBaseGuiScreen.this.minecraft));
        }

        @Override
        public boolean isVisible() {
            return super.isVisible() && shouldRenderSlot(slot());
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics) {
            super.extractWidgetRenderState(guiGraphics);
            if (slot().isActive() && subGui == null) {
                // The markers are laid out relative to the panel, like the slot's own position.
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(leftPos, topPos);
                onRenderSlot(guiGraphics, slot());
                guiGraphics.pose().popMatrix();
            }
        }
    }

    /**
     * The areas this screen paints outside its own panel, so JEI can move its ingredient list out
     * of the way. Only the side extension panels for now; they are the only thing drawn outside.
     */
    public List<Rect2i> getGuiExtraAreas() {
        List<java.awt.Rectangle> areas = new ArrayList<>(extensionControllerLeft.getGuiExtraAreas());
        areas.addAll(extensionControllerRight.getGuiExtraAreas());
        return areas.stream().map(r -> new Rect2i(r.x, r.y, r.width, r.height)).toList();
    }

    protected void checkButtons() {
        for (AbstractWidget button : buttonList) {
            if (extensionControllerLeft.renderButtonControlled(button)) {
                button.setVisible(extensionControllerLeft.renderButton(button));
            }
            if (extensionControllerRight.renderButtonControlled(button)) {
                button.setVisible(extensionControllerRight.renderButton(button));
            }
        }
    }

    public <W extends AbstractWidget> W addRenderableWidget(W button) {
        buttonList.add(button);
        return super.addRenderableWidget(button);
    }

    public void addRenderSlot(IRenderSlot slot) {
        slots.add(slot);
    }

    /**
     * Draw tooltips here rather than from {@link #extractLabels}, and in <b>screen</b> coordinates.
     * <p>
     * This runs after {@code AbstractContainerScreen#render} has popped its pose, so nothing is
     * translated: what you pass to {@code GuiGraphicsExtractor#renderTooltip} is what the player sees.
     * {@code extractLabels}, by contrast, runs inside a pose already translated by
     * (leftPos, topPos), so drawing a tooltip there applies the gui origin twice. Mirrors
     * {@code SubGuiScreen#renderToolTips}, so both kinds of screen work the same way.
     * <p>
     * Only called when no popup is open; a popup draws its own tooltips.
     */
    protected void renderToolTips(GuiGraphicsExtractor guiGraphics) {
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics) {
        if (guiGraphics.mouseX() < leftPos) {
            extensionControllerLeft.mouseOver(guiGraphics.mouseX(), guiGraphics.mouseY());
        }
        if (guiGraphics.mouseX() > leftPos + panelWidth) {
            extensionControllerRight.mouseOver(guiGraphics.mouseX(), guiGraphics.mouseY());
        }
        for (IRenderSlot slot : slots) {
            if (slot instanceof IItemTextureRenderSlot itemTextureRenderSlot) {
                if (slot.drawSlotBackground()) {
                    LPGuiGraphics.drawSlotBackground(guiGraphics, slot.getXPos(), slot.getYPos());
                }
                if (itemTextureRenderSlot.drawSlotIcon() && !itemTextureRenderSlot.customRender(
                    minecraft, 0.0f)) {
                    LPGuiGraphics.renderIconAt(guiGraphics, slot.getXPos() + 1, slot.getYPos() + 1, 0.0f,
                        itemTextureRenderSlot.getTextureIcon());
                }
            } else if (slot instanceof ISmallColorRenderSlot smallColorRenderSlot) {
                if (slot.drawSlotBackground()) {
                    LPGuiGraphics.drawSmallSlotBackground(guiGraphics, slot.getXPos(), slot.getYPos());
                }
                if (smallColorRenderSlot.drawColor()) {
                    guiGraphics.fill(slot.getXPos() + 1, slot.getYPos() + 1, slot.getXPos() + 7, slot.getYPos() + 7,
                        smallColorRenderSlot.getColor());
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double par1 = event.x();
        double par2 = event.y();
        int par3 = event.button();
        // Popups are modal: route all input to the innermost sub-GUI (LP1 parity)
        if (subGui != null) {
            return subGui.mouseClicked(event, doubleClick);
        }
        for (IRenderSlot slot : slots) {
            int mouseX = (int) par1 - leftPos;
            int mouseY = (int) par2 - topPos;
            int mouseXMax = mouseX - slot.getSize();
            int mouseYMax = mouseY - slot.getSize();
            if (slot.getXPos() < mouseX && slot.getXPos() > mouseXMax && slot.getYPos() < mouseY
                && slot.getYPos() > mouseYMax) {
                slot.mouseClicked(par3);
                return true;
            }
        }
        if (isMouseInFuzzyPanel((int) par1, (int) par2)) {
            final int posX = fuzzySlot.getX() + leftPos;
            final int posY = fuzzySlot.getY() + 17 + topPos;
            final List<FuzzyFlag> offered = offeredFlags(fuzzySlot);
            int sel = -1;
            if (par1 >= posX + 5 && par1 <= posX + 56) {
                if (par2 >= posY + 5 && par2 < posY + 5 + offered.size() * FUZZY_LINE_HEIGHT) {
                    sel = (int) (par2 - posY - 4) / FUZZY_LINE_HEIGHT;
                }
            }
            if (sel < 0 || sel >= offered.size()) {
                return false;
            }
            IBitSet set = fuzzySlot.getFuzzyFlags();
            FuzzyFlag flag = offered.get(sel);
            set.flip(flag.getBit());
            ClientPacketDistributor.sendToServer(
                FuzzySlotFlagsMessage.of(fuzzySlot.getSlotId(), set.copyValue()));
            return true;
        }
        // A click beside the panel opens or closes the flyout panel on that side. Restored from
        // LP1: the port left the controllers wired for drawing but never handed them a click, so
        // an extension could not be opened at all and its slots stayed out of reach.
        if (par3 == InputConstants.MOUSE_BUTTON_LEFT && !mouseCanPressButton((int) par1, (int) par2) && !isOverSlot((int) par1, (int) par2)) {
            if (par1 < leftPos) {
                extensionControllerLeft.mouseClicked(par1, par2, par3);
            } else if (par1 > leftPos + panelWidth) {
                extensionControllerRight.mouseClicked(par1, par2, par3);
            }
        }
        // Button presses are handled by AbstractContainerScreen/Screen's own widget dispatch
        // (addRenderableWidget wires SmallGuiButton/GuiCheckBox press listeners in this class).
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (subGui != null) {
            return subGui.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (subGui != null) {
            return subGui.mouseDragged(event, dragX, dragY);
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (subGui != null) {
            return subGui.keyPressed(event);
        }
        // While a text field has the focus, swallow the key so the inventory hotkey ('e' by default)
        // types into the field instead of closing the GUI. ESC still closes, like vanilla does.
        if (event.key() != InputConstants.KEY_ESCAPE) {
            EditBox editing = getEditingTextField();
            if (editing != null) {
                editing.keyPressed(event);
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Nullable
    private EditBox getEditingTextField() {
        if (getFocused() instanceof EditBox focused && focused.canConsumeInput()) {
            return focused;
        }
        // Text fields that are not registered as screen children still track their own focus state.
        return InputBar.focusedAmong(textFields);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (subGui != null) {
            return subGui.charTyped(event);
        }
        return super.charTyped(event);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (subGui != null) {
            return subGui.mouseReleased(event);
        }
        if (selectedButton != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            selectedButton.mouseReleased(event);
            selectedButton = null;
            return true;
        } else if (isMouseInFuzzyPanel((int) (event.x() - leftPos), (int) (event.y() - topPos))) {
            return false;
        } else {
            return super.mouseReleased(event);
        }
    }

    private boolean mouseCanPressButton(int par1, int par2) {
        for (AbstractWidget b : buttonList) {
            if (b.isVisible() && b.isMouseOver(par1, par2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOverSlot(int par1, int par2) {
        for (int k = 0; k < menu.slots.size(); ++k) {
            Slot slot = menu.slots.get(k);
            if (isMouseOverSlot(slot, par1, par2)) {
                return true;
            }
        }
        return false;
    }

    public void drawPoint(GuiGraphicsExtractor guiGraphics, int x, int y, int color) {
        guiGraphics.fill(x, y, x + 1, y + 1, color);
    }

    public void drawPoint(GuiGraphicsExtractor guiGraphics, int x, int y, Color color) {
        guiGraphics.fill(x, y, x + 1, y + 1, Color.getValue(color));
    }

    public void fillRect(GuiGraphicsExtractor guiGraphics, int x1, int y1, int x2, int y2, Color color) {
        guiGraphics.fill(x1, y1, x2, y2, Color.getValue(color));
    }

    public void drawLine(GuiGraphicsExtractor guiGraphics, int x1, int y1, int x2, int y2, Color color) {
        int lasty = y1;
        for (int dx = 0; x1 + dx < x2; dx++) {
            int plotx = x1 + dx;
            int ploty;

            if (x2 - x1 == 1) {
                ploty = y1 + (y2 - y1) / (x2 - x1) * dx;
            } else {
                ploty = y1 + (y2 - y1) / (x2 - x1 - 1) * dx;
            }

            drawPoint(guiGraphics, plotx, ploty, color);
            while (lasty < ploty) {
                drawPoint(guiGraphics, plotx, ++lasty, color);
            }
            while (lasty > ploty) {
                drawPoint(guiGraphics, plotx, --lasty, color);
            }
        }
        while (lasty < y2) {
            drawPoint(guiGraphics, x2, ++lasty, color);
        }
        while (lasty > y2) {
            drawPoint(guiGraphics, x2, --lasty, color);
        }
    }

    public void closeGui() throws IOException {
        onClose();
    }

    @Override
    public LogisticsBaseGuiScreen<?> getBaseScreen() {
        return this;
    }

    public void registerTextField(EditBox textField) {
        textFields.add(textField);
    }

    public void drawCenteredString(GuiGraphicsExtractor guiGraphics, String text, int x, int y, int color) {
        int actualX = x - minecraft.font.width(text) / 2;
        guiGraphics.text(minecraft.font, text, actualX, y, color, false);
    }

    public void drawCenteredString(GuiGraphicsExtractor guiGraphics, Component text, int x, int y, int color) {
        int actualX = x - minecraft.font.width(text) / 2;
        guiGraphics.text(minecraft.font, text, actualX, y, color, false);
    }
}
