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

package net.frozenblock.freezeframe.client;

import net.frozenblock.freezeframe.FFConstants;
import net.frozenblock.freezeframe.client.renderer.entity.DiscCameraRenderer;
import net.frozenblock.freezeframe.client.renderer.entity.TripodCameraRenderer;
import net.frozenblock.freezeframe.entity.DiscCamera;
import net.frozenblock.freezeframe.entity.TripodCamera;
import net.frozenblock.lib.platform.api.registry.DeferredRegister;
import net.frozenblock.lib.platform.client.ClientRegistryHelper;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

@ClientOnly
public final class FFEntityRenderers {

	static {
		final DeferredRegister<EntityRendererProvider<?>> register = ClientRegistryHelper.createDeferredRegister(
			ClientRegistries.ENTITY_RENDERER,
			FFConstants.MOD_ID
		);

		register.register("camera", () -> (EntityRendererProvider<TripodCamera>) TripodCameraRenderer::new);
		register.register("disc_camera", () -> (EntityRendererProvider<DiscCamera>) DiscCameraRenderer::new);

		register.register();
	}

	public static void init() {}

	private FFEntityRenderers() {}
}
