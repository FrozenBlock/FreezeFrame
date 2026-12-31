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

package net.frozenblock.freezeframe.mixin.tracker;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.frozenblock.freezeframe.FFConstants;
import net.frozenblock.freezeframe.config.FFConfig;
import net.frozenblock.freezeframe.item.photograph.PhotographTracker;
import net.frozenblock.freezeframe.networking.packet.ChangeItemStackSizePacket;
import net.frozenblock.lib.network.api.ClientNetworkingHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {

	@Shadow
	@Final
	public static int QUICKCRAFT_TYPE_CLONE;

	@Shadow
	private int quickcraftType;

	@Unique
	private static void freezeFrame$incrementOnItemStackSizeChange(Player player, ItemStack stack, int delta) {
		if (!player.level().isClientSide()) {
			PhotographTracker.incrementOnItemStackSizeChange(player.level(), stack, delta);
		} else if (player.containerMenu.containerId == InventoryMenu.CONTAINER_ID) {
			// The server never sees clicks in the creative inventory.
			ClientNetworkingHelper.sendToServer(new ChangeItemStackSizePacket(stack, delta));
		}
	}

	@WrapOperation(
		method = "doClick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/inventory/Slot;setByPlayer(Lnet/minecraft/world/item/ItemStack;)V",
			ordinal = 0
		),
		slice = @Slice(
			from = @At(
				value = "INVOKE",
				target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;getQuickCraftPlaceCount(IILnet/minecraft/world/item/ItemStack;)I"
			)
		)
	)
	public void freezeFrame$onDragCloneQuickCraft(
		Slot instance, ItemStack itemStack, Operation<Void> original,
		@Local(argsOnly = true) Player player
	) {
		if (this.quickcraftType == QUICKCRAFT_TYPE_CLONE && FFConfig.PHOTOGRAPH_TRACKER.get()) {
			final int increaseCount = itemStack.getCount() - instance.getItem().getCount();
			if (increaseCount > 0) {
				freezeFrame$incrementOnItemStackSizeChange(player, itemStack.copy(), increaseCount);
				if (FFConstants.UNSTABLE_LOGGING) FFConstants.log("onDragCloneQuickCraft - AbstractContainerMenu", true);
			}
		}
		original.call(instance, itemStack);
	}

	@WrapOperation(
		method = "doClick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemStack;setCount(I)V",
			ordinal = 0
		),
		slice = @Slice(
			from = @At(
				value = "INVOKE",
				target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;getQuickCraftPlaceCount(IILnet/minecraft/world/item/ItemStack;)I"
			)
		)
	)
	public void freezeFrame$onDragCloneQuickCraftCarried(
		ItemStack instance, int count, Operation<Void> original,
		@Local(argsOnly = true) Player player
	) {
		if (this.quickcraftType == QUICKCRAFT_TYPE_CLONE && FFConfig.PHOTOGRAPH_TRACKER.get()) {
			freezeFrame$incrementOnItemStackSizeChange(player, instance.copy(), Math.max(count, 0) - instance.getCount());
			if (FFConstants.UNSTABLE_LOGGING) FFConstants.log("onDragCloneQuickCraft (Adjust Against Carried) - AbstractContainerMenu", true);
		}
		original.call(instance, count);
	}

	@ModifyExpressionValue(
		method = "doClick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/inventory/Slot;safeClone(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;",
			ordinal = 0
		),
		slice = @Slice(
			from = @At(
				value = "FIELD",
				target = "Lnet/minecraft/world/inventory/ContainerInput;CLONE:Lnet/minecraft/world/inventory/ContainerInput;",
				opcode = Opcodes.GETSTATIC,
				ordinal = 0
			)
		)
	)
	public ItemStack freezeframe$onSafeClone(
		ItemStack original,
		@Local(argsOnly = true) Player player
	) {
		if (FFConfig.PHOTOGRAPH_TRACKER.get()) {
			freezeFrame$incrementOnItemStackSizeChange(player, original.copy(), original.getCount());
			if (FFConstants.UNSTABLE_LOGGING) FFConstants.log("onSafeClone - AbstractContainerMenu", true);
		}
		return original;
	}
}
