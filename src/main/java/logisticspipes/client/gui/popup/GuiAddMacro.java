package logisticspipes.client.gui.popup;

import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import com.mojang.blaze3d.platform.InputConstants;
import org.jspecify.annotations.Nullable;

import logisticspipes.Translations;
import logisticspipes.interfaces.IDiskProvider;
import logisticspipes.network.to_server.block.SaveDiskContentMessage;
import logisticspipes.utils.Color;
import logisticspipes.utils.gui.IItemSearch;
import logisticspipes.utils.gui.ItemTooltip;
import logisticspipes.utils.gui.LPGuiGraphics;
import logisticspipes.utils.gui.SmallGuiButton;
import logisticspipes.utils.gui.SubGuiScreen;
import logisticspipes.utils.item.ItemIdentifier;
import logisticspipes.utils.item.ItemIdentifierStack;
import logisticspipes.utils.item.ItemStackRenderer;
import logisticspipes.utils.item.ItemStackRenderer.DisplayAmount;

public class GuiAddMacro extends SubGuiScreen implements IItemSearch {

    private static final int NAME_WIDTH = 122;
    private static final int SEARCH_WIDTH = 138;
    private final IDiskProvider diskProvider;
    private final LinkedList<ItemIdentifierStack> macroItems = new LinkedList<>();
    private int mousePosX = 0;
    private int mousePosY = 0;
    private int mouseButton = 0;
    private int pageAll = 0;
    private int maxPageAll = 0;
    private int pageMacro = 0;
    private int maxPageMacro = 0;
    private int wheelUp = 0;
    private int wheelDown = 0;
    private boolean editSearch = false;
    private boolean editName = false;
    private String name1;
    private String name2 = "";
    private String Search1 = "";
    private String Search2 = "";
    private boolean displayCursor = false;
    private long oldSystemTime = 0;
    private @Nullable ItemTooltip tooltip;

    public GuiAddMacro(IDiskProvider diskProvider, String macroName) {
        super(200, 200, 0, 0);
        this.diskProvider = diskProvider;
        name1 = macroName;
        loadMacroItems();
    }

    private void loadMacroItems() {
        if ((name1 + name2).isEmpty()) {
            return;
        }
        ListTag inventar = null;

        var compTag = diskProvider.getDisk().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

        ListTag list = compTag.getListOrEmpty("macroList");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompoundOrEmpty(i);
            String name = tag.getStringOr("name", "");
            if (name.equals(name1 + name2)) {
                inventar = tag.getListOrEmpty("inventar");
                break;
            }
        }
        if (inventar == null) {
            return;
        }
        for (int i = 0; i < inventar.size(); i++) {
            ItemIdentifierStack stack = ItemIdentifierStack.loadFromNBT(inventar.getCompoundOrEmpty(i),
                minecraft.level.registryAccess());
            if (stack != null) {
                macroItems.add(stack);
            }
        }
    }

    @Override
    public void init() {
        super.init();
        SmallGuiButton nAll = new SmallGuiButton(0, right - 15, guiTop + 5, 10, 10, ">");
        nAll.setPressListener(b -> nextPageAll());
        addRenderableWidget(nAll);
        SmallGuiButton pAll = new SmallGuiButton(1, right - 90, guiTop + 5, 10, 10, "<");
        pAll.setPressListener(b -> prevPageAll());
        addRenderableWidget(pAll);
        SmallGuiButton nMac = new SmallGuiButton(2, right - 15, guiTop + 135, 10, 10, ">");
        nMac.setPressListener(b -> nextPageMacro());
        addRenderableWidget(nMac);
        SmallGuiButton pMac = new SmallGuiButton(3, right - 90, guiTop + 135, 10, 10, "<");
        pMac.setPressListener(b -> prevPageMacro());
        addRenderableWidget(pMac);
        SmallGuiButton saveBtn = new SmallGuiButton(4, right - 39, bottom - 27, 35, 20,
            Component.translatable(Translations.Screen.SAVE));
        saveBtn.setPressListener(b -> handleSave());
        addRenderableWidget(saveBtn);
    }

    private void handleSave() {
        if (!(name1 + name2).equals("") && macroItems.size() != 0) {
            ListTag inventar = new ListTag();
            for (ItemIdentifierStack stack : macroItems) {
                inventar.add(stack.saveToNBT(minecraft.level.registryAccess()));
            }

            boolean flag = false;
            var compTag = diskProvider.getDisk().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

            ListTag list = compTag.getListOrEmpty("macroList");

            for (int i = 0; i < list.size(); i++) {
                CompoundTag tag = list.getCompoundOrEmpty(i);
                String name = tag.getStringOr("name", "");
                if (name.equals(name1 + name2)) {
                    flag = true;
                    tag.put("inventar", inventar);
                    break;
                }
            }
            if (!flag) {
                CompoundTag nbt = new CompoundTag();
                nbt.putString("name", name1 + name2);
                nbt.put("inventar", inventar);
                list.add(nbt);
            }
            compTag.put("macroList", list);
            diskProvider.getDisk().set(DataComponents.CUSTOM_DATA, CustomData.of(compTag));
            ClientPacketDistributor.sendToServer(new SaveDiskContentMessage(
                diskProvider.getBlockPos(), diskProvider.getDisk()));
            exitGui();
        } else if (macroItems.size() != 0) {
            setSubGui(new GuiMessagePopup("Please enter a name"));
        } else {
            setSubGui(new GuiMessagePopup("Select some items"));
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double i = event.x();
        double j = event.y();
        int k = event.button();
        mousePosX = (int) i;
        mousePosY = (int) j;
        mouseButton = k;
        int x = (int) i - guiLeft;
        int y = (int) j - guiTop;
        if (50 < x && x < 188 && 118 < y && y < 133) {
            editSearch = true;
            editName = false;
        } else if (37 < x && x < 159 && 176 < y && y < 190) {
            editSearch = false;
            editName = true;
        } else {
            editSearch = false;
            editName = false;
        }
        return super.mouseClicked(event, doubleClick);
    }

    // Deferred: scroll wheel handling not wired

    @Override
    protected void renderToolTips(GuiGraphicsExtractor guiGraphics) {
        if (tooltip != null) {
            guiGraphics.setTooltipForNextFrame(minecraft.font, tooltip.stack(), tooltip.screenX(), tooltip.screenY());
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();
        int panelXSize = 20;
        int panelYSize = 20;

        int ppi = 0;
        int column = 0;
        int row = 0;

        if (wheelUp != 0 || wheelDown != 0) {
            mouseButton = wheelUp != 0 ? InputConstants.MOUSE_BUTTON_LEFT : InputConstants.MOUSE_BUTTON_RIGHT;
            mousePosX = mouseX;
            mousePosY = mouseY;
        }

        tooltip = null;

        for (ItemIdentifierStack itemIdStack : diskProvider.getItemDisplay().allItems) {
            ItemIdentifier item = itemIdStack.getItem();
            if (!itemSearched(item)) {
                continue;
            }
            ppi++;

            if (ppi <= 45 * pageAll) {
                continue;
            }
            if (ppi > 45 * (pageAll + 1)) {
                continue;
            }
            ItemStack st = itemIdStack.makeNormalStack();
            int x = guiLeft + 10 + panelXSize * column;
            int y = guiTop + 18 + panelYSize * row;

            if (!super.hasSubGui()) {
                if (mouseX >= x && mouseX < x + panelXSize && mouseY >= y && mouseY < y + panelYSize) {
                    guiGraphics.fill(x - 3, y - 1, x + panelXSize - 3, y + panelYSize - 3, Color.getValue(Color.BLACK));
                    guiGraphics.fill(x - 2, y, x + panelXSize - 4, y + panelYSize - 4,
                        Color.getValue(Color.DARKER_GREY));
                    tooltip = new ItemTooltip(mouseX, mouseY, st);
                }

                if (mousePosX != 0 && mousePosY != 0) {
                    if ((mousePosX >= x && mousePosX < x + panelXSize && mousePosY >= y && mousePosY < y + panelYSize)
                        || (mouseX >= x && mouseX < x + panelXSize && mouseY >= y && mouseY < y + panelYSize && (
                        wheelDown != 0 || wheelUp != 0))) {
                        boolean handled = false;
                        for (ItemIdentifierStack stack : macroItems) {
                            if (stack.getItem().equals(item)) {
                                if (mouseButton == InputConstants.MOUSE_BUTTON_LEFT || wheelUp != 0) {
                                    stack.setStackSize(stack.getStackSize() + (1 + (wheelUp != 0 ? wheelUp - 1 : 0)));
                                } else if (mouseButton == InputConstants.MOUSE_BUTTON_RIGHT || wheelDown != 0) {
                                    stack.setStackSize(
                                        stack.getStackSize() - (1 + (wheelDown != 0 ? wheelDown - 1 : 0)));
                                    if (stack.getStackSize() <= 0) {
                                        macroItems.remove(stack);
                                    }
                                }
                                handled = true;
                                break;
                            }
                        }
                        if (!handled) {
                            int i = 0;
                            for (ItemIdentifierStack stack : macroItems) {
                                // Insert in sorted position. This used to be two branches, one keyed
                                // on damage and one on the registry id; ItemIdentifier's total order
                                // starts with the registry id and continues with the damage, so a
                                // single compareTo covers both.
                                if (item.compareTo(stack.getItem()) < 0) {
                                    if (mouseButton == InputConstants.MOUSE_BUTTON_LEFT || wheelUp != 0) {
                                        macroItems.add(i, item.makeStack(1 + (wheelUp != 0 ? wheelUp - 1 : 0)));
                                    } else if (mouseButton == InputConstants.MOUSE_BUTTON_MIDDLE) {
                                        macroItems.add(i, item.makeStack(64));
                                    }
                                    handled = true;
                                    break;
                                }
                                i++;
                            }
                            if (!handled) {
                                if (mouseButton == InputConstants.MOUSE_BUTTON_LEFT || wheelUp != 0) {
                                    macroItems.addLast(item.makeStack(1 + (wheelUp != 0 ? wheelUp - 1 : 0)));
                                } else if (mouseButton == InputConstants.MOUSE_BUTTON_MIDDLE) {
                                    macroItems.addLast(item.makeStack(64));
                                }
                            }
                        }
                        mousePosX = 0;
                        mousePosY = 0;
                        wheelUp = 0;
                        wheelDown = 0;
                    }
                }
            }
            column++;
            if (column == 9) {
                row++;
                column = 0;
            }
        }

        ItemStackRenderer.renderItemIdentifierStackListIntoGui(guiGraphics, diskProvider.getItemDisplay().allItems,
            this, pageAll, guiLeft + 9, guiTop + 17, 9, 45, panelXSize, panelYSize, 100.0F, DisplayAmount.NEVER);

        ppi = 0;
        column = 0;
        row = 0;

        for (ItemIdentifierStack itemStack : macroItems) {
            ItemIdentifier item = itemStack.getItem();
            if (!itemSearched(item)) {
                continue;
            }
            ppi++;

            if (ppi <= 9 * pageMacro) {
                continue;
            }
            if (ppi > 9 * (pageMacro + 1)) {
                continue;
            }
            ItemStack st = itemStack.makeNormalStack();
            int x = guiLeft + 10 + panelXSize * column;
            int y = guiTop + 150 + panelYSize * row;

            if (!super.hasSubGui()) {
                if (mouseX >= x && mouseX < x + panelXSize && mouseY >= y && mouseY < y + panelYSize) {
                    tooltip = new ItemTooltip(mouseX, mouseY, st);
                }
            }
            column++;
            if (column == 9) {
                row++;
                column = 0;
            }
        }
        ItemStackRenderer.renderItemIdentifierStackListIntoGui(guiGraphics, macroItems, this, pageMacro, guiLeft + 10,
            guiTop + 150, 9, 9, panelXSize, panelYSize, 100.0F, DisplayAmount.ALWAYS);
    }

    @Override
    protected void extractGuiBackground(GuiGraphicsExtractor guiGraphics) {
        LPGuiGraphics.drawGuiBackGround(guiGraphics, guiLeft, guiTop, right, bottom, 0.0f, false);
        guiGraphics.text(minecraft.font, "Add Macro", guiLeft + minecraft.font.width("Add Macro") / 2, guiTop + 6,
            0xFF404040, false);

        maxPageAll = (int) Math.floor((getSearchedItemNumber(diskProvider.getItemDisplay().allItems) - 1) / 45F);
        if (maxPageAll == -1) {
            maxPageAll = 0;
        }
        if (pageAll > maxPageAll) {
            pageAll = maxPageAll;
        }

        String pageString1 = "Page " + (pageAll + 1) + " / " + (maxPageAll + 1);
        guiGraphics.text(minecraft.font, pageString1, right - 47 - minecraft.font.width(pageString1) / 2, guiTop + 6,
            0xFF404040, false);

        guiGraphics.text(minecraft.font, "Macro Items", guiLeft + minecraft.font.width("Add Macro") / 2, guiTop + 136,
            0xFF404040, false);

        maxPageMacro = (int) Math.floor((getSearchedItemNumber(macroItems) - 1) / 9F);
        if (maxPageMacro == -1) {
            maxPageMacro = 0;
        }
        if (pageMacro > maxPageMacro) {
            pageMacro = maxPageMacro;
        }

        String pageString2 = "Page " + (pageMacro + 1) + " / " + (maxPageMacro + 1);
        guiGraphics.text(minecraft.font, pageString2, right - 47 - minecraft.font.width(pageString2) / 2, guiTop + 136,
            0xFF404040, false);

        guiGraphics.text(minecraft.font, "Search:", guiLeft + 8, guiTop + 122, 0xFF404040, false);

        if (editSearch) {
            guiGraphics.fill(guiLeft + 50, bottom - 66, right - 10, bottom - 83, Color.getValue(Color.BLACK));
            guiGraphics.fill(guiLeft + 51, bottom - 67, right - 11, bottom - 82, Color.getValue(Color.WHITE));
        } else {
            guiGraphics.fill(guiLeft + 51, bottom - 67, right - 11, bottom - 82, Color.getValue(Color.BLACK));
        }
        guiGraphics.fill(guiLeft + 52, bottom - 68, right - 12, bottom - 81, Color.getValue(Color.DARKER_GREY));

        guiGraphics.text(minecraft.font, Search1 + Search2, guiLeft + 55, guiTop + 122, 0xFFFFFFFF, false);

        if (editSearch) {
            int lineX = guiLeft + 55 + minecraft.font.width(Search1);
            if (System.currentTimeMillis() - oldSystemTime > 500) {
                displayCursor = !displayCursor;
                oldSystemTime = System.currentTimeMillis();
            }
            if (displayCursor) {
                guiGraphics.fill(lineX, guiTop + 120, lineX + 1, guiTop + 131, Color.getValue(Color.WHITE));
            }
        }

        guiGraphics.text(minecraft.font, "Name:", guiLeft + 8, bottom - 20, 0xFF404040, false);

        if (editName) {
            guiGraphics.fill(guiLeft + 36, bottom - 8, right - 40, bottom - 25, Color.getValue(Color.BLACK));
            guiGraphics.fill(guiLeft + 37, bottom - 9, right - 41, bottom - 24, Color.getValue(Color.WHITE));
        } else {
            guiGraphics.fill(guiLeft + 37, bottom - 9, right - 41, bottom - 24, Color.getValue(Color.BLACK));
        }
        guiGraphics.fill(guiLeft + 38, bottom - 10, right - 42, bottom - 23, Color.getValue(Color.DARKER_GREY));

        guiGraphics.text(minecraft.font, name1 + name2, guiLeft + 41, bottom - 20, 0xFFFFFFFF, false);

        if (editName) {
            int lineX = guiLeft + 41 + minecraft.font.width(name1);
            if (System.currentTimeMillis() - oldSystemTime > 500) {
                displayCursor = !displayCursor;
                oldSystemTime = System.currentTimeMillis();
            }
            if (displayCursor) {
                guiGraphics.fill(lineX, bottom - 11, lineX + 1, bottom - 22, Color.getValue(Color.WHITE));
            }
        }

        guiGraphics.fill(guiLeft + 6, guiTop + 16, right - 12, bottom - 84, Color.getValue(Color.GREY));
        guiGraphics.fill(guiLeft + 6, bottom - 52, right - 12, bottom - 32, Color.getValue(Color.DARKER_GREY));
    }

    private int getSearchedItemNumber(List<ItemIdentifierStack> list) {
        int count = 0;
        for (ItemIdentifierStack item : list) {
            if (itemSearched(item.getItem())) {
                count++;
            }
        }
        return count;
    }

    @Override
    public boolean itemSearched(ItemIdentifier item) {
        if (Search1.isEmpty() && Search2.isEmpty()) {
            return true;
        }
        if (isSearched(item.getFriendlyName().toLowerCase(Locale.US), (Search1 + Search2).toLowerCase(Locale.US))) {
            return true;
        }
        return isSearched(String.valueOf(BuiltInRegistries.ITEM.getId(item.item)), (Search1 + Search2));
    }

    private boolean isSearched(String value, String search) {
        boolean flag = true;
        for (String s : search.split(" ")) {
            if (!value.contains(s)) {
                flag = false;
                break;
            }
        }
        return flag;
    }

    private void nextPageAll() {
        if (pageAll < maxPageAll) {
            pageAll++;
        } else {
            pageAll = 0;
        }
    }

    private void prevPageAll() {
        if (pageAll > 0) {
            pageAll--;
        } else {
            pageAll = maxPageAll;
        }
    }

    private void nextPageMacro() {
        if (pageMacro < maxPageMacro) {
            pageMacro++;
        } else {
            pageMacro = 0;
        }
    }

    private void prevPageMacro() {
        if (pageMacro > 0) {
            pageMacro--;
        } else {
            pageMacro = maxPageMacro;
        }
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        char c = (char) event.codepoint();
        int i = 0 /* CharacterEvent carries no modifiers in 26.1.2 */;
        if (editName) {
            if (c == 13) {
                editName = false;
                return true;
            } else if (i == 47 && Minecraft.getInstance().hasControlDown()) {
                name1 = name1 + Minecraft.getInstance().keyboardHandler.getClipboard();
            } else if (c == 8) {
                if (name1.length() > 0) {
                    name1 = name1.substring(0, name1.length() - 1);
                }
                return true;
            } else if (Character.isLetterOrDigit(c) || c == ' ') {
                if (minecraft.font.width(name1 + c + name2) <= NAME_WIDTH) {
                    name1 += c;
                }
                return true;
            } else if (i == 203) { //Left
                if (name1.length() > 0) {
                    name2 = name1.substring(name1.length() - 1) + name2;
                    name1 = name1.substring(0, name1.length() - 1);
                }
            } else if (i == 205) { //Right
                if (name2.length() > 0) {
                    name1 += name2.substring(0, 1);
                    name2 = name2.substring(1);
                }
            } else if (i == 1) { //ESC
                editName = false;
            } else if (i == 28) { //Enter
                editName = false;
            } else if (i == 199) { //Pos
                name2 = name1 + name2;
                name1 = "";
            } else if (i == 207) { //Ende
                name1 = name1 + name2;
                name2 = "";
            } else if (i == 211) { //Entf
                if (name2.length() > 0) {
                    name2 = name2.substring(1);
                }
            }
        } else if (editSearch) {
            if (c == 13) {
                editSearch = false;
                return true;
            } else if (i == 47 && Minecraft.getInstance().hasControlDown()) {
                Search1 = Search1 + Minecraft.getInstance().keyboardHandler.getClipboard();
            } else if (c == 8) {
                if (Search1.length() > 0) {
                    Search1 = Search1.substring(0, Search1.length() - 1);
                }
                return true;
            } else if (Character.isLetterOrDigit(c) || c == ' ') {
                if (minecraft.font.width(Search1 + c + Search2) <= SEARCH_WIDTH) {
                    Search1 += c;
                }
                return true;
            } else if (i == 203) { //Left
                if (Search1.length() > 0) {
                    Search2 = Search1.substring(Search1.length() - 1) + Search2;
                    Search1 = Search1.substring(0, Search1.length() - 1);
                }
            } else if (i == 205) { //Right
                if (Search2.length() > 0) {
                    Search1 += Search2.substring(0, 1);
                    Search2 = Search2.substring(1);
                }
            } else if (i == 1) { //ESC
                editSearch = false;
            } else if (i == 28) { //Enter
                editSearch = false;
            } else if (i == 199) { //Pos
                Search2 = Search1 + Search2;
                Search1 = "";
            } else if (i == 207) { //Ende
                Search1 = Search1 + Search2;
                Search2 = "";
            } else if (i == 211) { //Entf
                if (Search2.length() > 0) {
                    Search2 = Search2.substring(1);
                }
            }
        } else {
            return super.charTyped(event);
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY > 0) {
            wheelUp = (int) Math.max(1, scrollY);
            wheelDown = 0;
        } else if (scrollY < 0) {
            wheelDown = (int) Math.max(1, -scrollY);
            wheelUp = 0;
        }
        return true;
    }
}
