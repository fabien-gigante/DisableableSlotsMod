package com.fabien_gigante.mixin.lithium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.fabien_gigante.IDisableableSlots;

import net.caffeinemc.mods.lithium.common.hopper.HopperHelper;
import net.minecraft.world.Container;

@Mixin(HopperHelper.class)
public class HopperHelperMixin {
	// NOTE
	// - ordinals 1 and 2 are used to iterate the slots, and should be kept as is
	// - ordinal 0 is used to compute the signal strength and should be modified
	@Redirect(method = "determineComparatorUpdatePattern", 
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;getContainerSize()I", ordinal = 0))
	private static int capacity_0(Container inventory) { return IDisableableSlots.getCapacity(inventory); }
}
