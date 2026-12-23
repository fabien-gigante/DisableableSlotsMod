package com.fabien_gigante;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * SlotWidget dedicated to {@link DisableableSlot}, following the vanilla
 * {@code CrafterSlotWidget} pattern: disabled slots are rendered here instead of
 * through a global mixin on every SlotWidget of the game.
 */
public class DisableableSlotWidget extends SlotWidget {
	private static final Identifier DISABLED_SLOT_SPRITE = Identifier.withDefaultNamespace("container/crafter/disabled_slot");
	private static final Tooltip TOGGLABLE_SLOT_TOOLTIP = Tooltip.create(Component.translatable("gui.togglable_slot"));

	private final DisableableSlot disableableSlot;

	public DisableableSlotWidget(DisableableSlot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos) {
		super(slot, minecraft, containerWidth, leftPos, topPos, defaultTooltipWithCustomEmpty(minecraft, TOGGLABLE_SLOT_TOOLTIP));
		this.disableableSlot = slot;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
		if (this.disableableSlot.isDisabled()) {
			this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
			graphics.blitSprite(GuiPipeline.TEXTURED, DISABLED_SLOT_SPRITE, this.getX(), this.getY(), this.getWidth(), this.getHeight());
			this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
		} else {
			super.extractWidgetRenderState(graphics);
		}
		this.handleCursor(graphics);
	}

	@Override
	protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
		if (!this.disableableSlot.isDisabled() && !this.disableableSlot.hasItem()
			&& !this.minecraft.player.isSpectator() && this.minecraft.player.containerMenu.getCarried().isEmpty())
			super.extractTooltipForNextRenderPass(graphics);
	}
}
