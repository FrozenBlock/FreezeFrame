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
import net.frozenblock.freezeframe.client.renderer.item.properties.conditional.CanTakePhoto;
import net.frozenblock.freezeframe.client.renderer.item.properties.conditional.InMainHand;
import net.frozenblock.freezeframe.client.renderer.item.properties.conditional.IsUsingItemFixed;
import net.frozenblock.lib.platform.api.registry.DeferredRegister;
import net.frozenblock.lib.platform.client.ClientRegistryHelper;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;

@ClientOnly
public final class FFConditionalItemModelPropertyTypes {

	static {
		final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> register = ClientRegistryHelper.createDeferredRegister(
			ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE,
			FFConstants.MOD_ID
		);

		register.register("can_take_photo", () -> CanTakePhoto.MAP_CODEC);
		register.register("in_main_hand", () -> InMainHand.MAP_CODEC);
		register.register("using_item_fixed", () -> IsUsingItemFixed.MAP_CODEC);

		register.register();
	}

	public static void init() {}

	private FFConditionalItemModelPropertyTypes() {}
}
