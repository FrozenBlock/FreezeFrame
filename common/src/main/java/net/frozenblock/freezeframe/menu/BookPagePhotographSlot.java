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

package net.frozenblock.freezeframe.menu;

import net.frozenblock.freezeframe.registry.FFItems;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BookPagePhotographSlot extends Slot {

	public BookPagePhotographSlot(Container container, int slot, int x, int y) {
		super(container, slot, x, y, Section.CONTAINER);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return stack.is(FFItems.PHOTOGRAPH.get());
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public boolean isHighlightable() {
		return false;
	}
}
