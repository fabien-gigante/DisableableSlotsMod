package com.fabien_gigante.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.fabien_gigante.DisableableSlot;
import com.fabien_gigante.IDisableableSlots;
import com.mojang.blaze3d.platform.cursor.CursorTypes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
	private static final Identifier DISABLED_SLOT_TEXTURE = Identifier.withDefaultNamespace("container/crafter/disabled_slot");

	@Shadow public abstract Slot slot();

	@Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
	private void extractDisabledSlot(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.slot() instanceof DisableableSlot slot) {
			AbstractWidget widget = (AbstractWidget) (Object) this;
			int x = widget.getX(), y = widget.getY();
			int left = x - 2, top = y - 2;
			int mouseX = graphics.mouseX(), mouseY = graphics.mouseY();
			if (mouseX > left && mouseY > top && mouseX < left + 19 && mouseY < top + 19)
				graphics.requestCursor(CursorTypes.POINTING_HAND);
			if (Minecraft.getInstance().gui.screen() instanceof IDisableableSlots screen && screen.isSlotDisabled(slot.index)) {
				graphics.blitSprite(GuiPipeline.TEXTURED, DISABLED_SLOT_TEXTURE, x - 1, y - 1, 18, 18);
				ci.cancel();
			}
		}
	}
}
