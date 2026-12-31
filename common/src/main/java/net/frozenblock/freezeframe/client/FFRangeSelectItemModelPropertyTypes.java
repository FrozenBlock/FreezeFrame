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

import com.mojang.serialization.MapCodec;
import net.frozenblock.freezeframe.FFConstants;
import net.frozenblock.freezeframe.client.renderer.item.properties.numeric.CameraFullness;
import net.frozenblock.freezeframe.client.renderer.item.properties.numeric.FilmFullness;
import net.frozenblock.lib.platform.api.registry.DeferredRegister;
import net.frozenblock.lib.platform.client.ClientRegistryHelper;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;

@ClientOnly
public final class FFRangeSelectItemModelPropertyTypes {

	static {
		final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> register = ClientRegistryHelper.createDeferredRegister(
			ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE,
			FFConstants.MOD_ID
		);

		register.register("camera_fullness", () -> CameraFullness.MAP_CODEC);
		register.register("film_fullness", () -> FilmFullness.MAP_CODEC);

		register.register();
	}

	public static void init() {}

	private FFRangeSelectItemModelPropertyTypes() {}
}
