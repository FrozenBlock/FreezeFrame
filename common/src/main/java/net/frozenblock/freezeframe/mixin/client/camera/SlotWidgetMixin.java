/*
 * Copyright 2026 FrozenBlock
 * This file is part of Freeze Frame.
 *
 * This program is free software; you can modify it under
 * the terms of version 1 of the FrozenBlock Modding Oasis License
 * as published by FrozenBlock Modding Oasis.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * FrozenBlock Modding Oasis License for more details.
 *
 * You should have received a copy of the FrozenBlock Modding Oasis License
 * along with this program; if not, see <https://github.com/FrozenBlock/Licenses>.
 */

package net.frozenblock.freezeframe.mixin.client.camera;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.frozenblock.freezeframe.client.gui.CameraMouseActions;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ItemSlotMouseAction;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@ClientOnly
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {

	@Shadow
	@Final
	private Slot slot;
	@Shadow
	@Final
	protected Minecraft minecraft;

	@Unique
	private CameraMouseActions freezeFrame$cameraMouseActions;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void freezeFrame$createCameraMouseActions(CallbackInfo info) {
		this.freezeFrame$cameraMouseActions = new CameraMouseActions(this.minecraft);
	}

	@ModifyExpressionValue(
		method = {"mouseScrolled", "clickSlot", "onStopHovering"},
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;itemSlotMouseAction:Lnet/minecraft/client/gui/ItemSlotMouseAction;",
			opcode = Opcodes.GETFIELD
		)
	)
	private ItemSlotMouseAction freezeFrame$useCameraMouseActions(ItemSlotMouseAction original) {
		return this.freezeFrame$cameraMouseActions.matches(this.slot) ? this.freezeFrame$cameraMouseActions : original;
	}
}
