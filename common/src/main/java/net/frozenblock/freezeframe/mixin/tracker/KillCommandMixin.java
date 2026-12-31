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

import com.llamalad7.mixinextras.sugar.Local;
import java.util.Collection;
import net.frozenblock.freezeframe.FFConstants;
import net.frozenblock.freezeframe.config.FFConfig;
import net.frozenblock.freezeframe.item.photograph.PhotographTracker;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.KillCommand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KillCommand.class)
public class KillCommandMixin {

	@Inject(
		method = "kill",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;kill(Lnet/minecraft/server/level/ServerLevel;)V"
		)
	)
	private static void freezeFrame$incrementOnKillItemFrame(
		CommandSourceStack source, Collection<? extends Entity> victims, CallbackInfoReturnable<Integer> info,
		@Local(name = "entity") Entity entity
	) {
		if (entity instanceof ItemFrame itemFrame && !itemFrame.getItem().isEmpty() && FFConfig.PHOTOGRAPH_TRACKER.get()) {
			PhotographTracker.incrementOnItemStackDeletion(source.getLevel(), itemFrame.getItem().copy());
			if (FFConstants.UNSTABLE_LOGGING) FFConstants.log("incrementOnKillItemFrame - KillCommand", true);
		}
	}
}
