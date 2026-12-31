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

package net.frozenblock.freezeframe.registry;

import net.frozenblock.freezeframe.FFConstants;
import net.frozenblock.freezeframe.client.gui.screens.inventory.DevelopingTableScreen;
import net.frozenblock.freezeframe.client.gui.screens.inventory.book.BookPagePhotographScreen;
import net.frozenblock.freezeframe.menu.BookPagePhotographMenu;
import net.frozenblock.freezeframe.menu.DevelopingTableMenu;
import net.frozenblock.lib.platform.api.registry.DeferredRegister;
import net.frozenblock.lib.platform.client.ClientRegistryHelper;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;

@ClientOnly
public final class FFMenuScreens {

	static {
		final DeferredRegister<ScreenConstructor<?, ?>> register = ClientRegistryHelper.createDeferredRegister(
			ClientRegistries.MENU_SCREEN,
			FFConstants.MOD_ID
		);

		register.register("developing_table", () -> (ScreenConstructor<DevelopingTableMenu, DevelopingTableScreen>) DevelopingTableScreen::new);
		register.register("book_page_photograph", () -> (ScreenConstructor<BookPagePhotographMenu, BookPagePhotographScreen>) BookPagePhotographScreen::new);

		register.register();
	}

	public static void init() {}

	private FFMenuScreens() {}
}
