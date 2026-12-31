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

package net.frozenblock.freezeframe.client.gui.screens.inventory.book;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.frozenblock.freezeframe.FFConstants;
import net.frozenblock.freezeframe.client.gui.components.inventory.BookPagePhotographSlotWidget;
import net.frozenblock.freezeframe.menu.BookPagePhotographMenu;
import net.frozenblock.freezeframe.menu.BookPagePhotographSlot;
import net.frozenblock.freezeframe.registry.FFItems;
import net.frozenblock.freezeframe.util.BookPagePhotographHelper;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;
import org.jetbrains.annotations.Nullable;

@ClientOnly
public class BookPagePhotographScreen extends AbstractContainerScreen<BookPagePhotographMenu> {
	private static final Identifier INVENTORY_TEXTURE = FFConstants.id("textures/gui/container/book.png");
	private static final int BOOK_BOTTOM_Y = 73;
	private static final int IMAGE_WIDTH = 172;
	private static final int IMAGE_HEIGHT = 140;
	private static final int PHOTOGRAPH_PREVIEW_X_OFFSET = 41;
	private static final int PHOTOGRAPH_PREVIEW_Y_OFFSET = 2 + 33;
	private static final int INVENTORY_BG_X_OFFSET = -1;
	private static final int INVENTORY_BG_Y = BOOK_BOTTOM_Y + 7;
	private static final int INVENTORY_BOTTOM_Y = INVENTORY_BG_Y + 86;
	private static final int DONE_BUTTON_WIDTH = 48;
	private static final int DONE_BUTTON_WIDTH_HALF = DONE_BUTTON_WIDTH / 2;
	private static final int DONE_BUTTON_HEIGHT = 20;
	private static final int DONE_BUTTON_Y = INVENTORY_BOTTOM_Y + 9;
	public static final int PHOTO_TEXT_LINES = 3;
	public static final int DEFAULT_TEXT_LINES = 14;
	private BookEditScreen bookPreviewScreen;
	private List<FormattedCharSequence> cachedPageComponents = Collections.emptyList();

	public BookPagePhotographScreen(BookPagePhotographMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, IMAGE_WIDTH, IMAGE_HEIGHT);
	}

	@Override
	protected void init() {
		super.init();
		BookPagePhotographUiState.setSuppressBookEditorPhotoControls(true);
		this.bookPreviewScreen = this.createBookPreview();
		this.addRenderableWidget(
			Button.builder(Component.translatable("gui.done"), button -> this.onClose())
				.bounds(this.leftPos + (this.imageWidth / 2) - DONE_BUTTON_WIDTH_HALF, this.topPos + DONE_BUTTON_Y, DONE_BUTTON_WIDTH, DONE_BUTTON_HEIGHT)
				.build()
		);
	}

	@Override
	protected void updateSlotWidgets() {
		final List<SlotWidget> widgets = new ArrayList<>();
		for (Slot slot : this.menu.slots) {
			if (slot instanceof BookPagePhotographSlot) {
				widgets.add(new BookPagePhotographSlotWidget(slot, this.minecraft, this.leftPos + PHOTOGRAPH_PREVIEW_X_OFFSET, PHOTOGRAPH_PREVIEW_Y_OFFSET));
			} else {
				widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)));
			}
		}
		this.setSlotWidgets(widgets);
	}

	@Override
	public boolean isPauseScreen() {
		return true;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		this.visitText(graphics.textRenderer(GuiGraphicsExtractor.HoveredTextEffects.NONE));
	}

	private void visitText(final ActiveTextCollector collector) {
		if (this.bookPreviewScreen == null) return;

		final int left = this.bookPreviewScreen.page.getX() + 4;
		final int top = 4 + 28 + (134 - (PHOTO_TEXT_LINES * 9)) - 9;

		final int shownLines = Math.min(BookEditScreen.TEXT_HEIGHT / 9, this.cachedPageComponents.size());
		for (int i = 0; i < shownLines; i++) {
			final FormattedCharSequence component = this.cachedPageComponents.get(i);
			collector.accept(left, top + i * 9, component);
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		if (this.bookPreviewScreen != null) {
			BookPagePhotographUiState.setSuppressBookEditorPhotoControls(true);
			this.bookPreviewScreen.extractBackground(graphics);
			this.bookPreviewScreen.extractRenderState(graphics);
		}

		graphics.blit(
			GuiPipeline.TEXTURED,
			INVENTORY_TEXTURE,
			this.leftPos + INVENTORY_BG_X_OFFSET,
			this.topPos + INVENTORY_BG_Y,
			0F,
			0F,
			172,
			86,
			BACKGROUND_TEXTURE_WIDTH,
			BACKGROUND_TEXTURE_HEIGHT
		);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {}

	@Override
	public void onClose() {
		this.applyLocalBookPhotoUpdate();
		BookPagePhotographUiState.setSuppressBookEditorPhotoControls(false);
		super.onClose();
		this.reopenBookEditor();
	}

	@Override
	public void removed() {
		BookPagePhotographUiState.setSuppressBookEditorPhotoControls(false);
		super.removed();
	}

	@Override
	protected boolean hasClickedOutside(double mx, double my) {
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.minecraft.options.keyDrop.matches(event)) return true;
		return super.keyPressed(event);
	}

	@Nullable
	private BookEditScreen createBookPreview() {
		if (this.minecraft.player == null) return null;

		final ItemStack book = this.minecraft.player.getItemInHand(this.menu.getHand());
		if (!book.is(Items.WRITABLE_BOOK)) return null;

		final WritableBookContent content = this.ensurePageExists(book, this.targetPageIndex());
		if (content == null) return null;

		final BookEditScreen screen = new BookEditScreen(this.minecraft.player, book, this.menu.getHand(), content);
		screen.currentPage = this.targetPageIndex();
		screen.init(this.width, this.height);
		screen.updatePageContent();

		for (GuiEventListener child : screen.children()) {
			if (!(child instanceof AbstractWidget widget)) continue;
			widget.active = false;
			widget.setVisible(false);
		}

		final FormattedText pageText = ComponentUtils.mergeStyles(Component.literal(screen.page.getValue()), BookViewScreen.PAGE_TEXT_STYLE);
		this.cachedPageComponents = this.font.split(pageText, BookEditScreen.TEXT_WIDTH);

		return screen;
	}

	private boolean reopenBookEditor() {
		if (this.minecraft.player == null) return false;

		final ItemStack book = this.minecraft.player.getItemInHand(this.menu.getHand());
		if (!book.is(Items.WRITABLE_BOOK)) return false;

		final WritableBookContent content = this.ensurePageExists(book, this.targetPageIndex());
		if (content == null) return false;

		final BookEditScreen screen = new BookEditScreen(this.minecraft.player, book, this.menu.getHand(), content);
		screen.currentPage = this.targetPageIndex();
		this.minecraft.gui.setScreen(screen);
		return true;
	}

	private void applyLocalBookPhotoUpdate() {
		if (this.minecraft.player == null) return;

		final ItemStack book = this.minecraft.player.getItemInHand(this.menu.getHand());
		if (!book.is(Items.WRITABLE_BOOK)) return;

		this.ensurePageExists(book, this.targetPageIndex());
		final ItemStack slot = this.menu.getSlot(BookPagePhotographMenu.PHOTO_SLOT).getItem();
		if (slot.is(FFItems.PHOTOGRAPH.get())) {
			BookPagePhotographHelper.setPhoto(book, this.targetPageIndex(), slot.copyWithCount(1));
		} else {
			BookPagePhotographHelper.clearPhoto(book, this.targetPageIndex());
		}
	}

	private int targetPageIndex() {
		final int fallback = this.menu.getPageIndex();
		return BookPagePhotographUiState.resolveRequestedPage(this.menu.getHand(), fallback);
	}

	private WritableBookContent ensurePageExists(ItemStack book, int pageIndex) {
		final WritableBookContent content = book.get(DataComponents.WRITABLE_BOOK_CONTENT);
		if (content == null) return null;
		if (pageIndex < 0) return content;

		final List<Filterable<String>> pages = new ArrayList<>(content.pages());
		if (pageIndex < pages.size()) return content;

		while (pages.size() <= pageIndex) pages.add(Filterable.passThrough(""));
		final WritableBookContent updated = content.withReplacedPages(pages);
		book.set(DataComponents.WRITABLE_BOOK_CONTENT, updated);
		return updated;
	}
}
