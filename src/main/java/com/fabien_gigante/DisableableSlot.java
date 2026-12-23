package com.fabien_gigante;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class DisableableSlot extends Slot {
	protected final IDisableableSlots menu;

	public DisableableSlot(Container inventory, int index, int x, int y, Slot.Section section, IDisableableSlots handler) {
		super(inventory, index, x, y, section);
		this.menu = handler;
	}

	// Vanilla naming (CrafterSlot#isDisabled)
	public boolean isDisabled() {
		return this.menu.isSlotDisabled(this.index);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return !this.isDisabled() && super.mayPlace(stack);
	}    
}
