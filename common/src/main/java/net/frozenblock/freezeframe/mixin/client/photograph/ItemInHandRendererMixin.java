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

package net.frozenblock.freezeframe.mixin.client.photograph;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.frozenblock.freezeframe.client.photograph.PhotographRenderer;
import net.frozenblock.freezeframe.component.Photograph;
import net.frozenblock.freezeframe.registry.FFDataComponents;
import net.frozenblock.freezeframe.registry.FFItems;
import net.mehvahdjukaar.candlelight.api.ClientOnly;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@ClientOnly
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class ItemInHandRendererMixin {

	@Shadow
	protected abstract void submitPlayerArm(
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		float inverseArmHeight,
		float attackValue,
		InteractionHand hand,
		HumanoidArm arm,
		PlayerRenderState playerState
	);

	@Inject(
		method = "submitArmWithItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z",
			ordinal = 0
		),
		cancellable = true
	)
	private void freezeFrame$renderArmWithItem(
		PlayerRenderState playerState,
		FirstPersonHandsAndItemsRenderState state,
		float partialTicks,
		float xRot,
		InteractionHand hand,
		float attack,
		ItemStack itemStack,
		float inverseArmHeight,
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		CallbackInfo info,
		@Local(name = "arm") HumanoidArm arm
	) {
		if (!itemStack.is(FFItems.PHOTOGRAPH.get())) return;

		final Photograph photograph = itemStack.get(FFDataComponents.PHOTOGRAPH.get());
		if (photograph == null) return;

		this.freezeFrame$submitPhotographInHand(poseStack, submitNodeCollector, lightCoords, inverseArmHeight, attack, hand, arm, photograph.id(), playerState);

		info.cancel();
	}

	@Unique
	private void freezeFrame$submitPhotographInHand(
		PoseStack poseStack,
		SubmitNodeCollector collector,
		int lightCoords,
		float inverseArmHeight,
		float attackValue,
		InteractionHand hand,
		HumanoidArm arm,
		Identifier photographId,
		PlayerRenderState playerState
	) {
		AvatarRenderState avatarRenderState = playerState.avatarRenderState;
		if (avatarRenderState == null) return;

		poseStack.pushPose();

		final float invert = arm == HumanoidArm.RIGHT ? 1F : -1F;
		poseStack.translate(invert * 0.125F, -0.125F, 0F);
		if (!avatarRenderState.isInvisible) {
			poseStack.pushPose();
			poseStack.rotate(Axis.ZP.rotationDegrees(invert * 10F));
			this.submitPlayerArm(poseStack, collector, lightCoords, inverseArmHeight, attackValue, hand, arm, playerState);
			poseStack.popPose();
		}

		poseStack.pushPose();
		poseStack.translate(invert * 0.51F, -0.08F + inverseArmHeight * -1.2F, -0.75F);

		final LivingEntity.SwingDescription currentSwing = avatarRenderState.currentSwing;
		if (currentSwing != null && currentSwing.hand() == hand) {
			switch (currentSwing.animation().type()) {
				case WHACK -> {
					final float sqrtAttackValue = Mth.sqrt(attackValue);
					final float xSwing = Mth.sin(sqrtAttackValue * Mth.PI);
					final float xSwingPosition = -0.5F * xSwing;
					final float ySwingPosition = 0.4F * Mth.sin(sqrtAttackValue * (Mth.PI * 2F));
					final float zSwingPosition = -0.3F * Mth.sin(attackValue * Mth.PI);
					poseStack.translate(invert * xSwingPosition, ySwingPosition - 0.3F * xSwing, zSwingPosition);
					poseStack.rotate(Axis.XP.rotationDegrees(xSwing * -45F));
					poseStack.rotate(Axis.YP.rotationDegrees(invert * xSwing * -30F));
				}
				case STAB -> SpearAnimations.firstPersonAttack(attackValue, poseStack, (int) invert, -0.3D, true);
				case NONE -> {}
			}
		}

		this.freezeFrame$renderPhotograph(poseStack, collector, lightCoords, photographId);
		poseStack.popPose();

		poseStack.popPose();
	}

	@Unique
	private void freezeFrame$renderPhotograph(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, Identifier photographId) {
		poseStack.rotate(Axis.YP.rotationDegrees(180F));
		poseStack.scale(0.38F, 0.38F, 0.38F);
		PhotographRenderer.submit(poseStack, collector, photographId, lightCoords, PhotographRenderer.FrameType.FRAME_FULL, PhotographRenderer.FrameType.NONE);
	}
}
