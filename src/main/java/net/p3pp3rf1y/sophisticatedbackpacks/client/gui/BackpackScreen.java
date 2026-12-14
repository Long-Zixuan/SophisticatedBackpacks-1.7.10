package net.p3pp3rf1y.sophisticatedbackpacks.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.StatCollector;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.network.FilterToggleMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.PacketHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.filter.FilterLogic;
import org.lwjgl.opengl.GL11;

public class BackpackScreen extends GuiContainer {
	private final BackpackContainer backpackContainer;

	public BackpackScreen(InventoryPlayer playerInventory, BackpackWrapper wrapper) {
		super(new BackpackContainer(playerInventory, wrapper));
		this.backpackContainer = (BackpackContainer) inventorySlots;
		int columns = backpackContainer.getColumns();
		int rows = (int) Math.ceil((double) wrapper.getSizeInventory() / columns);
		this.xSize = BackpackContainer.MAIN_SLOT_X + columns * 18 + BackpackContainer.TAB_PANEL_GAP
				+ BackpackContainer.TAB_PANEL_WIDTH + 8;
		this.ySize = 18 + rows * 18 + 14 + 4 * 18 + 4;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xC0101010);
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
		int cookX = backpackContainer.getTabPanelX();
		int barX = guiLeft + cookX + 18;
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
		int columns = backpackContainer.getColumns();
		int rows = (int) Math.ceil((double) backpackContainer.getBackpackSlotCount() / columns);
		int playerY = 18 + rows * 18 + 14;
		fontRendererObj.drawString(StatCollector.translateToLocal("container.inventory"),
				BackpackContainer.MAIN_SLOT_X, playerY - 11, 0x404040);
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
		super.mouseClicked(mouseX, mouseY, button);
		if (button == 0 && backpackContainer.filterSlotsVisible) {
			int tabX = guiLeft + backpackContainer.getTabPanelX();
			if (mouseX >= tabX && mouseX <= tabX + 80 && mouseY >= guiTop + 100 && mouseY <= guiTop + 112) {
				toggleFilterFlag(0);
			} else if (mouseX >= tabX && mouseX <= tabX + 80 && mouseY >= guiTop + 114 && mouseY <= guiTop + 126) {
				toggleFilterFlag(1);
			}
		}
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
