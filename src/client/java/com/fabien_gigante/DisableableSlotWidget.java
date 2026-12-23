package com.fabien_gigante;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * SlotWidget dedicated to {@link DisableableSlot}, following the vanilla
 * {@code CrafterSlotWidget} pattern: disabled slots are rendered here instead of
 * through a global mixin on every SlotWidget of the game.
 */
public class DisableableSlotWidget extends SlotWidget {
	private static final Identifier SLOT_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/crafter/disabled_slot");
	private static final Tooltip TOGGLABLE_SLOT_TOOLTIP = Tooltip.create(Component.translatable("gui.togglable_slot"));

	private final DisableableSlot slot;

	public DisableableSlotWidget(DisableableSlot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos) {
		super(slot, minecraft, containerWidth, leftPos, topPos, defaultTooltipWithCustomEmpty(minecraft, TOGGLABLE_SLOT_TOOLTIP));
		this.slot = slot;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
		if (this.slot.isDisabled()) {
			this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
			graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_DISABLED_SPRITE, this.getX(), this.getY(), this.getWidth(), this.getHeight());
			this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
		} else {
			super.extractWidgetRenderState(graphics);
		}
		this.handleCursor(graphics);
	}

	// Same condition as CrafterSlotWidget: never on a disabled slot, and keep the empty-slot tooltip
	// only when not carrying an item and not spectator
	@Override
	protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
		if (!this.slot.isDisabled()
			&& (this.slot.hasItem()
				|| (!this.minecraft.player.isSpectator() && this.minecraft.player.containerMenu.getCarried().isEmpty())))
			super.extractTooltipForNextRenderPass(graphics);
	}

	@Override
	protected Component createNarrationContents() {
		return this.slot.isDisabled()
			? Component.translatable("narration.crafter_slot.disabled")
			: super.createNarrationContents();
	}

	@Override
	protected @Nullable Component createNarrationUsage() {
		String state = this.isFocused() ? "focused." : "hovered.";
		if (this.slot.isDisabled())
			return Component.translatable("narration.crafter_slot.usage." + state + "enable");
		if (!this.slot.hasItem() && this.minecraft.player.containerMenu.getCarried().isEmpty())
			return Component.translatable("narration.crafter_slot.usage." + state + "disable");
		return super.createNarrationUsage();
	}

	@Override
	protected void updateTooltipNarration(NarrationElementOutput output) {
		if (this.slot.hasItem()) super.updateTooltipNarration(output);
	}
}
