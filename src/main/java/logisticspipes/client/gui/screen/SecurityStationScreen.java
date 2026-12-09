package logisticspipes.client.gui.screen;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import logisticspipes.LPConstants;
import logisticspipes.LogisticsPipes;
import logisticspipes.Translations;
import logisticspipes.client.gui.popup.GuiEditCCAccessTable;
import logisticspipes.client.gui.popup.GuiSecurityStationPopup;
import logisticspipes.interfaces.PlayerListReceiver;
import logisticspipes.network.to_server.channel.RequestChannelManagerMessage;
import logisticspipes.network.to_server.security.OpenSecurityPlayerMessage;
import logisticspipes.network.to_server.security.RequestPlayerListMessage;
import logisticspipes.network.to_server.security.RequestSecurityStationCCIdsMessage;
import logisticspipes.network.to_server.security.SecurityCardActionMessage;
import logisticspipes.network.to_server.security.SetSecurityStationAuthorizedMessage;
import logisticspipes.network.to_server.security.ToggleSecurityStationFlagMessage;
import logisticspipes.security.ClientAuthorizations;
import logisticspipes.security.SecurityPermissions;
import logisticspipes.utils.Color;
import logisticspipes.utils.gui.GuiCheckBox;
import logisticspipes.utils.gui.InputBar;
import logisticspipes.utils.gui.LPGuiGraphics;
import logisticspipes.utils.gui.SmallGuiButton;
import logisticspipes.world.inventory.SecurityStationMenu;
import logisticspipes.world.level.block.entity.LogisticsSecurityBlockEntity;
import logisticspipes.world.level.block.entity.LogisticsSecurityBlockEntity.CardAction;
import logisticspipes.world.level.block.entity.LogisticsSecurityBlockEntity.SecurityFlag;

public class SecurityStationScreen extends LogisticsBaseGuiScreen<SecurityStationMenu> implements PlayerListReceiver {

    //Player name:
    protected static final int searchWidth = 250;
    protected final String title = "Request items";
    private final LogisticsSecurityBlockEntity tile;
    private final List<String> players = new LinkedList<>();
    protected int lastClickedX = 0;
    protected int lastClickedY = 0;
    protected int lastClickedK = 0;
    protected boolean clickWasButton = false;
    private int addition;
    private boolean authorized;
    private InputBar searchBar;
    private SmallGuiButton btnMinusMinus;
    private SmallGuiButton btnMinus;
    private SmallGuiButton btnPlus;
    private SmallGuiButton btnPlusPlus;
    private SmallGuiButton btnOpen;
    private GuiCheckBox checkAllowCC;
    private SmallGuiButton btnEditTable;
    private SmallGuiButton btnAuthorize;
    private SmallGuiButton btnDeauthorize;
    private GuiCheckBox checkAutoDestroy;
    private SmallGuiButton btnChannelManager;

    public SecurityStationScreen(SecurityStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 280, 260, 0, 0);
        this.tile = menu.getBlockEntity();
        authorized = ClientAuthorizations.isAuthorized(tile.getSecId());
    }

    @Override
    public void init() {
        super.init();
        btnMinusMinus = new SmallGuiButton(0, leftPos + 10, topPos + 179, 30, 20, "--");
        btnMinusMinus.setPressListener(b -> ClientPacketDistributor.sendToServer(
            new SecurityCardActionMessage(tile.getBlockPos(), CardAction.CLEAR)));
        addRenderableWidget(btnMinusMinus);
        btnMinusMinus.visible = false;
        btnMinus = new SmallGuiButton(1, leftPos + 10, topPos + 139, 30, 20, "-");
        btnMinus.setPressListener(b -> ClientPacketDistributor.sendToServer(
            new SecurityCardActionMessage(tile.getBlockPos(), CardAction.TAKE_ONE)));
        addRenderableWidget(btnMinus);
        btnPlus = new SmallGuiButton(2, leftPos + 45, topPos + 139, 30, 20, "+");
        btnPlus.setPressListener(b -> ClientPacketDistributor.sendToServer(
            new SecurityCardActionMessage(tile.getBlockPos(), CardAction.GIVE_ONE)));
        addRenderableWidget(btnPlus);
        btnPlusPlus = new SmallGuiButton(3, leftPos + 140, topPos + 179, 30, 20, "++");
        btnPlusPlus.setPressListener(b -> ClientPacketDistributor.sendToServer(
            new SecurityCardActionMessage(tile.getBlockPos(), CardAction.GIVE_STACK)));
        addRenderableWidget(btnPlusPlus);
        btnPlusPlus.visible = false;
        btnOpen = new SmallGuiButton(4, leftPos + 241, topPos + 217, 30, 10,
            Component.translatable(Translations.Screen.OPEN));
        btnOpen.setPressListener(b -> {
            if (!searchBar.getValue().isEmpty()) {
                ClientPacketDistributor.sendToServer(
                    new OpenSecurityPlayerMessage(tile.getBlockPos(), searchBar.getValue()));
            }
        });
        addRenderableWidget(btnOpen);
        checkAllowCC = new GuiCheckBox(5, leftPos + 160, topPos + 42, 16, 16, tile.allowCC);
        checkAllowCC.setPressListener(b -> {
            tile.allowCC = !tile.allowCC;
            refreshCheckBoxes();
            ClientPacketDistributor.sendToServer(
                new ToggleSecurityStationFlagMessage(tile.getBlockPos(), SecurityFlag.ALLOW_CC));
        });
        addRenderableWidget(checkAllowCC);
        btnEditTable = new SmallGuiButton(6, leftPos + 162, topPos + 60, 60, 10,
            Component.translatable(Translations.Screen.SECURITY_STATION_EDIT_TABLE));
        btnEditTable.setPressListener(b -> {
            setSubGui(new GuiEditCCAccessTable(tile));
            ClientPacketDistributor.sendToServer(new RequestSecurityStationCCIdsMessage(tile.getBlockPos()));
        });
        addRenderableWidget(btnEditTable);
        if (!showCCSettings()) {
            checkAllowCC.visible = false;
            btnEditTable.visible = false;
        }
        btnAuthorize = new SmallGuiButton(7, leftPos + 55, topPos + 95, 70, 20,
            Component.translatable(Translations.Screen.SECURITY_STATION_AUTHORIZE));
        btnAuthorize.setPressListener(b -> {
            ClientPacketDistributor.sendToServer(
                new SetSecurityStationAuthorizedMessage(tile.getBlockPos(), true));
            authorized = true;
        });
        addRenderableWidget(btnAuthorize);
        btnDeauthorize = new SmallGuiButton(8, leftPos + 175, topPos + 95, 70, 20,
            Component.translatable(Translations.Screen.SECURITY_STATION_DEAUTHORIZE));
        btnDeauthorize.setPressListener(b -> {
            ClientPacketDistributor.sendToServer(
                new SetSecurityStationAuthorizedMessage(tile.getBlockPos(), false));
            authorized = false;
        });
        addRenderableWidget(btnDeauthorize);
        checkAutoDestroy = new GuiCheckBox(9, leftPos + 160, topPos + 74, 16, 16, tile.allowAutoDestroy);
        checkAutoDestroy.setPressListener(b -> {
            tile.allowAutoDestroy = !tile.allowAutoDestroy;
            refreshCheckBoxes();
            ClientPacketDistributor.sendToServer(
                new ToggleSecurityStationFlagMessage(tile.getBlockPos(), SecurityFlag.AUTO_DESTROY));
        });
        addRenderableWidget(checkAutoDestroy);
        btnChannelManager = new SmallGuiButton(10, leftPos + 177, topPos + 230, 95, 20,
            Component.translatable(Translations.Screen.SECURITY_STATION_CHANNEL_MANAGER));
        btnChannelManager.setPressListener(
            b -> ClientPacketDistributor.sendToServer(new RequestChannelManagerMessage(tile.getBlockPos())));
        addRenderableWidget(btnChannelManager);
        if (searchBar == null) {
            searchBar = new InputBar(this.font, this, leftPos + 180, bottom - 120, right - 8 + addition - leftPos - 180,
                17);
            lastClickedX = -10000000;
            lastClickedY = -10000000;
        }
        searchBar.reposition(leftPos + 180, bottom - 120, right - 8 + addition - leftPos - 180, 17);
        addRenderableWidget(searchBar);
        ClientPacketDistributor.sendToServer(new RequestPlayerListMessage());
    }

    @Override
    public void closeGui() throws IOException {
        super.closeGui();
    }

    @Override
    protected void extractGuiBackground(GuiGraphicsExtractor guiGraphics, int var2, int var3, float var1) {
        LPGuiGraphics.drawGuiBackGround(guiGraphics, leftPos, topPos, right, bottom, 0.0f, true);
        LPGuiGraphics.drawPlayerInventoryBackground(guiGraphics, leftPos + 11, topPos + 176);
        LPGuiGraphics.drawSlotBackground(guiGraphics, leftPos + 81, topPos + 140);

        addition = (minecraft.font.width(searchBar.getValue()) - 82);
        if (addition < 0) {
            addition = 0;
        }

        // Click detection for player list (drawing happens in extractLabels)
        int pos = bottom - 95;
        for (String player : players) {
            if (player.contains(searchBar.getValue())) {
                pos += 11;
            }
            if (leftPos + 180 < lastClickedX && lastClickedX < leftPos + 280 && pos - 11 < lastClickedY
                && lastClickedY < pos) {
                lastClickedX = -10000000;
                lastClickedY = -10000000;
                searchBar.setValue(player);
            }
            if (pos > bottom - 12) {
                break;
            }
        }

        if (authorized) {
            guiGraphics.fill(leftPos + 127, topPos + 101, leftPos + 147, topPos + 108, Color.getValue(Color.GREEN));
        } else {
            guiGraphics.fill(leftPos + 153, topPos + 101, leftPos + 173, topPos + 108, Color.getValue(Color.RED));
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractLabels(guiGraphics, mouseX, mouseY);
        guiGraphics.text(font, Component.translatable(Translations.Screen.SECURITY_STATION_TITLE), 105, 10,
            0xFF404040, false);
        guiGraphics.text(font, tile.getSecId() == null ? "null" : tile.getSecId().toString(), 32, 25, 0xFF404040,
            false);
        if (showCCSettings()) {
            guiGraphics.text(font,
                Component.translatable(Translations.Screen.SECURITY_STATION_ALLOW_CC_ACCESS).append(":"),
                10, 46, 0xFF404040, false);
            guiGraphics.text(font,
                Component.translatable(Translations.Screen.SECURITY_STATION_EXCLUDED_IDS).append(":"),
                10, 61, 0xFF404040, false);
        }
        guiGraphics.text(font, Component.translatable(Translations.Screen.SECURITY_STATION_PIPE_REMOVE).append(":"),
            10, 78, 0xFF404040, false);
        guiGraphics.text(font, Component.translatable(Translations.Screen.SECURITY_STATION_PLAYER).append(":"),
            180, 127, 0xFF404040, false);
        guiGraphics.text(font, Component.translatable(Translations.Screen.SECURITY_STATION_SECURITY_CARDS).append(":"),
            10, 127, 0xFF404040, false);
        guiGraphics.text(font, Component.translatable(Translations.Screen.INVENTORY).append(":"), 10, 163,
            0xFF404040, false);

        int pos = bottom - topPos - 95;
        for (String player : players) {
            if (player.contains(searchBar.getValue())) {
                guiGraphics.text(font, player, 180, pos, 0xFF404040, false);
                pos += 11;
            }
            if (pos > bottom - topPos - 12) {
                guiGraphics.text(font, "...", 180, pos - 5, 0xFF404040, false);
                break;
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double i = event.x();
        double j = event.y();
        int k = event.button();
        if ((i >= leftPos + 5 && i < right - 5 + addition && j >= topPos + 5 && j < bottom - 5)
            && !searchBar.isFocused()) {
            lastClickedX = (int) i;
            lastClickedY = (int) j;
            lastClickedK = k;
        }
        if (searchBar.handleClick(i, j, k)) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        char c = (char) event.codepoint();
        int i = 0 /* CharacterEvent carries no modifiers in 26.1.2 */;
        if (searchBar.isFocused()) {
            if ((c == 13) || (i == 1) || (i == 28)) {
                searchBar.setFocused(false);
                return true;
            }
            if (searchBar.handleKey(c, i)) {
                return true;
            }
        }
        return super.charTyped(event);
    }

    @Override
    public void receivePlayerList(List<String> list) {
        players.clear();
        players.addAll(list);
    }

    public void handlePlayerSecurityOpen(String playerName, Optional<UUID> playerId, SecurityPermissions permissions) {
        searchBar.setValue("");
        setSubGui(new GuiSecurityStationPopup(playerName, playerId, permissions, tile));
    }

    public void refreshCheckBoxes() {
        checkAllowCC.setState(tile.allowCC);
        checkAutoDestroy.setState(tile.allowAutoDestroy);
    }

    /** The CC settings only matter when CC: Tweaked is there to ask for them, or in DEBUG. */
    private static boolean showCCSettings() {
        return ModList.get().isLoaded(LPConstants.COMPUTERCRAFT_MOD_ID) || LogisticsPipes.isDEBUG();
    }
}
