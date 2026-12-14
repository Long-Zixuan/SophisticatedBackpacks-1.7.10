package net.p3pp3rf1y.sophisticatedbackpacks.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.network.FilterToggleMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.PacketHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.network.RequestBackpackSyncMessage;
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
	private static final int CONTENT_LEFT = -16; // upgrade slot backgrounds sit to the left of the panel

	private final BackpackContainer backpackContainer;
	private float guiScale = 1.0F;
	private boolean syncRequested;

	public BackpackScreen(InventoryPlayer playerInventory, BackpackWrapper wrapper) {
		super(new BackpackContainer(playerInventory, wrapper));
		this.backpackContainer = (BackpackContainer) inventorySlots;
		this.xSize = backpackContainer.getPanelWidth();
		this.ySize = backpackContainer.getNumberOfRows() * 18 + 114;
	}

	@Override
	public void initGui() {
		super.initGui();
		// shrink the whole GUI if it would not fit the logical screen (large GUI scales)
		int contentWidth = xSize - CONTENT_LEFT + BackpackContainer.TAB_PANEL_GAP + BackpackContainer.TAB_PANEL_WIDTH;
		float scale = 1.0F;
		if (contentWidth > width) {
			scale = (float) width / contentWidth;
		}
		if (ySize > height) {
			scale = Math.min(scale, (float) height / ySize);
		}
		guiScale = Math.max(0.5F, scale);
		if (guiScale < 1.0F) {
			guiLeft = Math.round((width / guiScale - contentWidth) / 2.0F) - CONTENT_LEFT;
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

		// The 1.16 background is a 9-slice: top half of the slot area plus the bottom half including
		// the player inventory part, taken from the bottom edge of the texture.
		mc.getTextureManager().bindTexture(columns == 12 ? BACKGROUND_12 : BACKGROUND_9);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize,
				BackpackContainer.SLOT_BACKGROUND_Y + halfSlotsHeight);
		drawTexturedModalRect(guiLeft, guiTop + BackpackContainer.SLOT_BACKGROUND_Y + halfSlotsHeight,
				0, 256 - (PLAYER_INVENTORY_TEXTURE_HEIGHT + halfSlotsHeight), xSize,
				PLAYER_INVENTORY_TEXTURE_HEIGHT + halfSlotsHeight);

		// Backpack inventory slot backgrounds (slots_background.png has a slot grid in its top-left corner).
		mc.getTextureManager().bindTexture(SLOTS_BACKGROUND);
		int fullRows = backpackContainer.getBackpackSlotCount() / columns;
		int remaining = backpackContainer.getBackpackSlotCount() % columns;
		drawTexturedModalRect(guiLeft + BackpackContainer.SLOT_BACKGROUND_X, guiTop + BackpackContainer.SLOT_BACKGROUND_Y,
				0, 0, columns * 18, fullRows * 18);
		if (remaining > 0) {
			drawTexturedModalRect(guiLeft + BackpackContainer.SLOT_BACKGROUND_X,
					guiTop + BackpackContainer.SLOT_BACKGROUND_Y + fullRows * 18, 0, 0, remaining * 18, 18);
		}

		// Upgrade slot backgrounds (vertical column on the left side of the panel).
		for (int i = 0; i < backpackContainer.getUpgradeSlotCount(); i++) {
			drawTexturedModalRect(guiLeft + BackpackContainer.UPGRADE_SLOT_X - 1,
					guiTop + backpackContainer.getUpgradeSlotY(i) - 1, 0, 0, 18, 18);
		}

		// Upgrade settings area to the right of the main panel.
		int tabX = guiLeft + backpackContainer.getTabPanelX();
		drawRect(tabX, guiTop, tabX + BackpackContainer.TAB_PANEL_WIDTH, guiTop + ySize, 0xC0101010);

		if (backpackContainer.cookingSlotsVisible) {
			drawCookingProgress();
		}
		if (backpackContainer.openTank != null) {
			drawLevelBar(backpackContainer.tankFluidAmount, backpackContainer.tankCapacity, 0xFF3F7FD9, " mB");
		}
		if (backpackContainer.openBattery != null) {
			drawLevelBar(backpackContainer.batteryEnergy, backpackContainer.batteryMaxEnergy, 0xFFD93F3F, " FE");
		}
	}

	private void drawLevelBar(int amount, int capacity, int color, String unit) {
		int x = guiLeft + backpackContainer.getTabPanelX();
		int y = guiTop + 18;
		drawRect(x, y, x + 50, y + 4, 0xFF555555);
		int filled = capacity <= 0 ? 0 : Math.min(50, amount * 50 / capacity);
		if (filled > 0) {
			drawRect(x, y, x + filled, y + 4, color);
		}
		fontRendererObj.drawString(amount + "/" + capacity + unit, x, y + 8, 0xE0E0E0);
	}

	private void drawCookingProgress() {
		int barX = guiLeft + backpackContainer.getTabPanelX() + 18;
		int barY = guiTop + 36;
		int barWidth = 24;
		int barHeight = 5;
		drawRect(barX, barY, barX + barWidth, barY + barHeight, 0xFF555555);
		int filled = backpackContainer.cookTimeTotal <= 0 ? 0
				: (backpackContainer.cookTime * barWidth) / backpackContainer.cookTimeTotal;
		if (filled > 0) {
			drawRect(barX, barY, barX + filled, barY + barHeight, 0xFFFFFFFF);
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = backpackContainer.getWrapper().getInventoryName();
		fontRendererObj.drawString(name, 8, 6, 0x404040);
		fontRendererObj.drawString(StatCollector.translateToLocal("container.inventory"),
				backpackContainer.getPlayerInventoryX(), backpackContainer.getPlayerInventoryY() - 12, 0x404040);
		if (backpackContainer.filterSlotsVisible) {
			FilterLogic logic = backpackContainer.getOpenFilterLogic();
			if (logic != null) {
				int tabX = backpackContainer.getTabPanelX();
				fontRendererObj.drawString("Match Dur: " + (logic.isMatchDurability() ? "ON" : "OFF"), tabX, 100, 0xE0E0E0);
				fontRendererObj.drawString("Match NBT: " + (logic.isMatchNbt() ? "ON" : "OFF"), tabX, 114, 0xE0E0E0);
			}
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		int mx = (int) (mouseX / guiScale);
		int my = (int) (mouseY / guiScale);
		super.mouseClicked(mx, my, button);
		if (button == 0 && backpackContainer.filterSlotsVisible) {
			int tabX = guiLeft + backpackContainer.getTabPanelX();
			if (mx >= tabX && mx <= tabX + 80 && my >= guiTop + 100 && my <= guiTop + 112) {
				toggleFilterFlag(0);
			} else if (mx >= tabX && mx <= tabX + 80 && my >= guiTop + 114 && my <= guiTop + 126) {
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
