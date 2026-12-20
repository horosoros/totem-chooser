package com.totemchooser.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.totemchooser.TotemSelection;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Every item render (inventory, hand, dropped, totem pop animation) asks the stack for its
 * ITEM_MODEL id. For the Totem of Undying we answer with the model the player picked.
 */
@Mixin(ItemModelManager.class)
public abstract class ItemModelManagerMixin {

	@WrapOperation(
		method = "update",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"
		)
	)
	private Object totemchooser$swapModel(ItemStack stack, ComponentType<?> type, Operation<Object> original) {
		Object result = original.call(stack, type);
		if (type == DataComponentTypes.ITEM_MODEL && stack.isOf(Items.TOTEM_OF_UNDYING)) {
			Identifier custom = TotemSelection.currentModel();
			if (custom != null) {
				return custom;
			}
		}
		return result;
	}
}
