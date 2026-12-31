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

package net.frozenblock.freezeframe.mixin.neoforge.client.screenshot;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.frozenblock.freezeframe.client.screenshot.FFScreenshotUtil;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@ClientOnly
@Mixin(LevelExtractor.class)
public class LevelExtractorViewBlockingStateMixin {

	@ModifyExpressionValue(
		method = "getViewBlockingStateAndPos",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/player/LocalPlayer;noPhysics:Z",
			opcode = Opcodes.GETFIELD
		)
	)
	private static boolean freezeFrame$fixNoPhysicsCheck(boolean original) {
		if (FFScreenshotUtil.screenshottingAndTripod()) return false;
		return original;
	}
}
