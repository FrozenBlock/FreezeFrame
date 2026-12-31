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

package net.frozenblock.freezeframe.client.gui.components.inventory;

import net.frozenblock.freezeframe.FFConstants;
import net.frozenblock.freezeframe.client.photograph.PhotographRenderer;
import net.frozenblock.freezeframe.component.Photograph;
import net.frozenblock.freezeframe.registry.FFDataComponents;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

@ClientOnly
public class BookPagePhotographSlotWidget extends SlotWidget {
	private static final Identifier HOLDER_BACK_SPRITE = FFConstants.id("container/book/photograph_holder_back");
	private static final Identifier HOLDER_BACK_EMPTY_SPRITE = FFConstants.id("container/book/photograph_holder_back_empty");
	private static final Identifier HOLDER_FRONT_SPRITE = FFConstants.id("container/book/photograph_holder_front");
	private static final Identifier HIGHLIGHT_BACK_SPRITE = FFConstants.id("container/book/photograph_highlight_back");
	private static final Identifier HIGHLIGHT_FRONT_SPRITE = FFConstants.id("container/book/photograph_highlight_front");
	private static final int BORDER = 1;
	private static final int PHOTOGRAPH_SIZE = 84;
	private static final int HOLDER_SIZE = 98;
	private static final int HOLDER_OFFSET = -7;

	public BookPagePhotographSlotWidget(Slot slot, Minecraft minecraft, int x, int y) {
		super(slot, minecraft, 0, 0, 0, defaultTooltip(minecraft));
		this.setRectangle(PHOTOGRAPH_SIZE + BORDER * 2, PHOTOGRAPH_SIZE + BORDER * 2, x - BORDER, y - BORDER);
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
		final int x = this.getX() + BORDER;
		final int y = this.getY() + BORDER;
		final Photograph photograph = this.getPhotograph();

		this.extractHolder(graphics, photograph != null ? HOLDER_BACK_SPRITE : HOLDER_BACK_EMPTY_SPRITE);
		if (photograph != null) PhotographRenderer.blit(0, 0, x, y, graphics, photograph.id(), PHOTOGRAPH_SIZE, PhotographRenderer.FrameType.FRAME);
		this.extractHolder(graphics, HOLDER_FRONT_SPRITE);

		if (photograph == null) this.extractSlotHighlight(graphics, HIGHLIGHT_BACK_SPRITE);
		this.extractSlotHighlight(graphics, HIGHLIGHT_FRONT_SPRITE);
	}

	@Override
	protected void extractSlotHighlight(GuiGraphicsExtractor graphics, Identifier highlightSprite) {
		if (!this.isHovered() && !(this.isFocused() && this.minecraft.getLastInputType().isKeyboard())) return;
		graphics.blitSprite(GuiPipeline.TEXTURED, highlightSprite, this.getX() + BORDER, this.getY() + BORDER, PHOTOGRAPH_SIZE, PHOTOGRAPH_SIZE);
	}

	private void extractHolder(GuiGraphicsExtractor graphics, Identifier sprite) {
		graphics.blitSprite(
			GuiPipeline.TEXTURED,
			sprite,
			this.getX() + BORDER + HOLDER_OFFSET,
			this.getY() + BORDER + HOLDER_OFFSET,
			HOLDER_SIZE,
			HOLDER_SIZE
		);
	}

	@Nullable
	private Photograph getPhotograph() {
		return this.slot().getItem().get(FFDataComponents.PHOTOGRAPH.get());
	}
}
