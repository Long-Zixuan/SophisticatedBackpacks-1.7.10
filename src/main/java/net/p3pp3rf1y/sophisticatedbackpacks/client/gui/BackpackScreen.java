package net.p3pp3rf1y.sophisticatedbackpacks.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.network.FilterToggleMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.PacketHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.network.RequestBackpackSyncMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.ToggleTabMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.filter.FilterLogic;
import org.lwjgl.opengl.GL11;

public class BackpackScreen extends GuiContainer {
	private static final ResourceLocation BACKGROUND_9 =
			new ResourceLocation("sophisticatedbackpacks", "textures/gui/backpack_background_9.png");
	private static final ResourceLocation BACKGROUND_12 =
			new ResourceLocation("sophisticatedbackpacks", "textures/gui/backpack_background_12.png");
	private static final ResourceLocation SLOTS_BACKGROUND =
			new ResourceLocation("sophisticatedbackpacks", "textures/gui/slots_background.png");
	private static final int PLAYER_INVENTORY_TEXTURE_HEIGHT = 97;

	private final BackpackContainer backpackContainer;
	private float guiScale = 1.0F;
	private boolean syncRequested;

	public BackpackScreen(InventoryPlayer playerInventory, BackpackWrapper wrapper) {
		super(new BackpackContainer(playerInventory, wrapper));
		this.backpackContainer = (BackpackContainer) inventorySlots;
		this.xSize = backpackContainer.getContentWidth();
		this.ySize = backpackContainer.getNumberOfRows() * 18 + 114;
	}

	@Override
	public void initGui() {
		super.initGui();
		// shrink the whole GUI if it would not fit the logical screen (large GUI scales)
		float scale = 1.0F;
		if (xSize > width) {
			scale = (float) width / xSize;
		}
		if (ySize > height) {
			scale = Math.min(scale, (float) height / ySize);
		}
		guiScale = Math.max(0.5F, scale);
		if (guiScale < 1.0F) {
			guiLeft = Math.round((width / guiScale - xSize) / 2.0F);
			guiTop = Math.round((height / guiScale - ySize) / 2.0F);
		}
		if (!syncRequested) {
			syncRequested = true;
			// ask the server for the current container contents so a reopened GUI never shows stale data
			PacketHandler.CHANNEL.sendToServer(new RequestBackpackSyncMessage());
		}
	}

	@Override
	public void drawDefaultBackground() {
		if (guiScale < 1.0F) {
			return; // drawn unscaled in drawScreen
		}
		super.drawDefaultBackground();
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		if (guiScale < 1.0F) {
			if (mc.theWorld != null) {
				drawGradientRect(0, 0, width, height, -1072689136, -804253680);
			}
			GL11.glPushMatrix();
			GL11.glScalef(guiScale, guiScale, 1.0F);
			super.drawScreen((int) (mouseX / guiScale), (int) (mouseY / guiScale), partialTicks);
			GL11.glPopMatrix();
		} else {
			super.drawScreen(mouseX, mouseY, partialTicks);
		}
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		int columns = backpackContainer.getColumns();
		int rows = backpackContainer.getNumberOfRows();
		int halfSlotsHeight = (18 * rows) / 2;
		int panelLeft = guiLeft + BackpackContainer.CONTENT_LEFT;

		// The 1.16 background is a 9-slice: top half of the slot area plus the bottom half including
		// the player inventory part, taken from the bottom edge of the texture.
		mc.getTextureManager().bindTexture(columns == 12 ? BACKGROUND_12 : BACKGROUND_9);
		drawTexturedModalRect(panelLeft, guiTop, 0, 0, backpackContainer.getPanelWidth(),
				BackpackContainer.SLOT_BACKGROUND_Y + halfSlotsHeight);
		drawTexturedModalRect(panelLeft, guiTop + BackpackContainer.SLOT_BACKGROUND_Y + halfSlotsHeight,
				0, 256 - (PLAYER_INVENTORY_TEXTURE_HEIGHT + halfSlotsHeight), backpackContainer.getPanelWidth(),
				PLAYER_INVENTORY_TEXTURE_HEIGHT + halfSlotsHeight);

		// backpack inventory slot backgrounds
		mc.getTextureManager().bindTexture(SLOTS_BACKGROUND);
		int fullRows = backpackContainer.getBackpackSlotCount() / columns;
		int remaining = backpackContainer.getBackpackSlotCount() % columns;
		drawTexturedModalRect(guiLeft + BackpackContainer.SLOT_BACKGROUND_X, guiTop + BackpackContainer.SLOT_BACKGROUND_Y,
				0, 0, columns * 18, fullRows * 18);
		if (remaining > 0) {
			drawTexturedModalRect(guiLeft + BackpackContainer.SLOT_BACKGROUND_X,
					guiTop + BackpackContainer.SLOT_BACKGROUND_Y + fullRows * 18, 0, 0, remaining * 18, 18);
		}

		// upgrade slot backgrounds (column on the left side of the panel)
		for (int i = 0; i < backpackContainer.getUpgradeSlotCount(); i++) {
			drawTexturedModalRect(guiLeft + BackpackContainer.UPGRADE_SLOT_X - 1,
					guiTop + backpackContainer.getUpgradeSlotY(i) - 1, 0, 0, 18, 18);
		}

		// 1.16 style settings tabs: vertical column on the right side of the panel
		drawUpgradeTabs();
		// item icons leave lighting/depth enabled; reset so the slot backgrounds below draw correctly
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);

		// slot backgrounds of the open tab content
		mc.getTextureManager().bindTexture(SLOTS_BACKGROUND);
		for (int i = backpackContainer.getTabSlotsStart(); i < backpackContainer.inventorySlots.size(); i++) {
			Slot slot = (Slot) backpackContainer.inventorySlots.get(i);
			if (slot.xDisplayPosition > -1000 && slot.yDisplayPosition > -1000) {
				drawTexturedModalRect(guiLeft + slot.xDisplayPosition - 1, guiTop + slot.yDisplayPosition - 1,
						0, 0, 18, 18);
			}
		}

		drawTabContent();
	}

	private void drawUpgradeTabs() {
		int tabX = guiLeft + backpackContainer.getTabPanelX();
		int openTab = backpackContainer.getWrapper().getOpenTabId();
		int tabCount = backpackContainer.getUpgradeSlotCount();
		// Closed tabs first so the expanded panel of the open tab is drawn on top of them instead of
		// the other way round (buttons must not show up above the upgrade content).
		for (int i = 0; i < tabCount; i++) {
			if (i != openTab && backpackContainer.hasSettingsUpgrade(i)) {
				drawSingleTab(i, tabX, false);
			}
		}
		if (openTab >= 0 && openTab < tabCount && backpackContainer.hasSettingsUpgrade(openTab)) {
			drawSingleTab(openTab, tabX, true);
		}
	}

	private void drawSingleTab(int slot, int tabX, boolean open) {
		int tabY = guiTop + backpackContainer.getTabY(backpackContainer.getTabIndexForSlot(slot));
		int w = open ? Math.max(BackpackContainer.TAB_WIDTH, backpackContainer.getOpenTabWidth())
				: BackpackContainer.TAB_WIDTH;
		int h = open ? Math.max(BackpackContainer.TAB_HEIGHT, backpackContainer.getOpenTabHeight())
				: BackpackContainer.TAB_HEIGHT;
		drawTabRect(tabX, tabY, w, h, open);
		ItemStack upgrade = backpackContainer.getWrapper().getUpgradeInventory().getStackInSlot(slot);
		if (upgrade != null) {
			RenderItem.getInstance().renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), upgrade,
					tabX + 2, tabY + 4);
		}
	}

	private void drawTabRect(int x, int y, int w, int h, boolean open) {
		// The item icons are rendered with depth test / lighting enabled at a higher z-level; disable them
		// here so the panel fill actually covers previously drawn tab icons instead of being depth-culled.
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDisable(GL11.GL_LIGHTING);
		drawRect(x, y, x + w, y + h, open ? 0xFFD4D4D4 : 0xFFC6C6C6);
		drawRect(x, y, x + w, y + 1, 0xFF555555);
		drawRect(x, y + h - 1, x + w, y + h, 0xFF555555);
		drawRect(x, y, x + 1, y + h, 0xFF555555);
	}

	private void drawTabContent() {
		int tabX = guiLeft + backpackContainer.getTabPanelX();
		int tabY = guiTop + backpackContainer.getOpenTabY();
		if (backpackContainer.cookingSlotsVisible) {
			int barX = tabX + 3 + 19;
			int barY = tabY + 24 + 18;
			drawRect(barX, barY, barX + 22, barY + 4, 0xFF555555);
			int filled = backpackContainer.cookTimeTotal <= 0 ? 0
					: Math.min(22, backpackContainer.cookTime * 22 / backpackContainer.cookTimeTotal);
			if (filled > 0) {
				drawRect(barX, barY, barX + filled, barY + 4, 0xFFFFFFFF);
			}
		}
		if (backpackContainer.openTank != null) {
			drawLevelBar(tabX + 3, tabY + 24, backpackContainer.tankFluidAmount, backpackContainer.tankCapacity,
					0xFF3F7FD9, " mB");
		}
		if (backpackContainer.openBattery != null) {
			drawLevelBar(tabX + 3, tabY + 24, backpackContainer.batteryEnergy, backpackContainer.batteryMaxEnergy,
					0xFFD93F3F, " FE");
		}
	}

	private void drawLevelBar(int x, int y, int amount, int capacity, int color, String unit) {
		drawRect(x, y, x + 50, y + 4, 0xFF555555);
		int filled = capacity <= 0 ? 0 : Math.min(50, amount * 50 / capacity);
		if (filled > 0) {
			drawRect(x, y, x + filled, y + 4, color);
		}
		fontRendererObj.drawString(amount + "/" + capacity + unit, x, y + 8, 0x404040);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = backpackContainer.getWrapper().getInventoryName();
		fontRendererObj.drawString(name, BackpackContainer.CONTENT_LEFT + 8, 6, 0x404040);
		fontRendererObj.drawString(StatCollector.translateToLocal("container.inventory"),
				backpackContainer.getPlayerInventoryX(), backpackContainer.getPlayerInventoryY() - 12, 0x404040);
		if (backpackContainer.filterSlotsVisible) {
			FilterLogic logic = backpackContainer.getOpenFilterLogic();
			if (logic != null) {
				int x = backpackContainer.getTabPanelX() + 4;
				int y = backpackContainer.getFilterTogglesY();
				fontRendererObj.drawString("Dur: " + (logic.isMatchDurability() ? "ON" : "OFF"), x, y, 0x404040);
				fontRendererObj.drawString("NBT: " + (logic.isMatchNbt() ? "ON" : "OFF"), x, y + 12, 0x404040);
			}
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		int mx = (int) (mouseX / guiScale);
		int my = (int) (mouseY / guiScale);
		super.mouseClicked(mx, my, button);
		if (button != 0) {
			return;
		}
		int tabX = guiLeft + backpackContainer.getTabPanelX();
		int openTab = backpackContainer.getWrapper().getOpenTabId();
		for (int i = 0; i < backpackContainer.getUpgradeSlotCount(); i++) {
			if (!backpackContainer.hasSettingsUpgrade(i)) {
				continue;
			}
			int tabY = guiTop + backpackContainer.getTabY(backpackContainer.getTabIndexForSlot(i));
			if (mx >= tabX && mx < tabX + BackpackContainer.TAB_WIDTH && my >= tabY
					&& my < tabY + BackpackContainer.TAB_HEIGHT) {
				boolean opening = openTab != i;
				backpackContainer.toggleOpenTab(i);
				PacketHandler.CHANNEL.sendToServer(new ToggleTabMessage(i));
				if (opening) {
					return;
				}
				return;
			}
		}
		if (backpackContainer.filterSlotsVisible) {
			int fx = tabX + 4;
			int fy = guiTop + backpackContainer.getFilterTogglesY();
			if (mx >= fx && mx <= fx + 60 && my >= fy && my < fy + 10) {
				toggleFilterFlag(0);
			} else if (mx >= fx && mx <= fx + 60 && my >= fy + 12 && my < fy + 22) {
				toggleFilterFlag(1);
			}
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
		super.mouseMovedOrUp((int) (mouseX / guiScale), (int) (mouseY / guiScale), button);
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
		super.mouseClickMove((int) (mouseX / guiScale), (int) (mouseY / guiScale), clickedMouseButton, timeSinceLastClick);
	}

	private void toggleFilterFlag(int flag) {
		FilterLogic logic = backpackContainer.getOpenFilterLogic();
		if (logic == null) {
			return;
		}
		if (flag == 0) {
			logic.setMatchDurability(!logic.isMatchDurability());
		} else {
			logic.setMatchNbt(!logic.isMatchNbt());
		}
		int slot = backpackContainer.getWrapper().getOpenTabId();
		PacketHandler.CHANNEL.sendToServer(new FilterToggleMessage(slot, flag));
	}
}
