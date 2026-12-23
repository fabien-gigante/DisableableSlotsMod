package com.fabien_gigante.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.fabien_gigante.DisableableSlot;
import com.fabien_gigante.IDisableableSlots;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements IDisableableSlots {
	private static final Component DISABLED_SLOT_TOOLTIP  = Component.translatable("gui.togglable_slot");

    @Shadow
    protected T menu;
    @Shadow
    protected int leftPos, topPos;
	@Shadow
	protected abstract SlotWidget getHoveredSlot();
	protected Player player;

	private AbstractContainerScreenMixin() { super(null); }

    @Shadow
    abstract protected void handleSlotStateChanged(int slotId, int handlerId, boolean newState);     
	
	@Inject(method="<init>(Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;II)V", at=@At(value="TAIL"))
	private void _init(T menu, Inventory inventory, Component title, int imageWidth, int imageHeight, CallbackInfo ci) {
		this.player = inventory.player;
	}

	@Inject(method="slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at=@At(value="HEAD"))
	private void onSlotClick(SlotWidget slotWidget, int slotId, int button, ContainerInput input, CallbackInfo ci) {
		Slot slot = slotWidget.slot();
		if (slot instanceof DisableableSlot && !slot.hasItem() && !this.player.isSpectator()) {
			switch (input) {
				case PICKUP:
					if (this.isSlotDisabled(slotId)) this.enableSlot(slotId);
					else if (this.menu.getCarried().isEmpty()) this.disableSlot(slotId);
					break;
				case SWAP:
					ItemStack itemStack = this.player.getInventory().getItem(button);
					if (this.isSlotDisabled(slotId) && !itemStack.isEmpty()) this.enableSlot(slotId);
					break;
				default:
			}
		}
	}	

	public boolean isSlotEnabled(int id) {
         return !(this.menu instanceof IDisableableSlots slots) || slots.isSlotEnabled(id); 
    }

	public void setSlotEnabled(int id, boolean enabled) {
        if (!(this.menu instanceof IDisableableSlots slots)) return;
		slots.setSlotEnabled(id, enabled);
		handleSlotStateChanged(id, this.menu.containerId, enabled);
		float f = enabled ? 1.0F : 0.75F;
		this.player.playSound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 0.4F, f);
	}

	@Inject(method="extractRenderState", at=@At(value="TAIL"))
	private void extractRenderState(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		SlotWidget hoveredWidget = this.getHoveredSlot();
		if (hoveredWidget != null && hoveredWidget.slot() instanceof DisableableSlot slot && !isSlotDisabled(slot.index)
			&& this.menu.getCarried().isEmpty() && !slot.hasItem() && !this.player.isSpectator())
				graphics.setTooltipForNextFrame(this.font, DISABLED_SLOT_TOOLTIP, graphics.mouseX(), graphics.mouseY());
	}
}
