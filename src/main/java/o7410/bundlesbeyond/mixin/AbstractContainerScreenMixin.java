package o7410.bundlesbeyond.mixin;

import o7410.bundlesbeyond.BundleTooltipAdditions;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=1.21.10 {
import net.minecraft.client.input.KeyEvent;
//?}
//? if >=26.4 {
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.tags.ItemTags;
//?} else {
/*import java.util.List;
import net.minecraft.client.gui.BundleMouseActions;
import net.minecraft.client.gui.ItemSlotMouseAction;
import org.spongepowered.asm.mixin.Final;
*///?}
import net.minecraft.world.inventory.Slot;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    //? if >=26.4 {
    @Shadow @Nullable protected abstract SlotWidget getHoveredSlot();
    //?} else {
    /*@Shadow @Nullable protected Slot hoveredSlot;

    @Shadow @Final private List<ItemSlotMouseAction> itemSlotMouseActions;
    *///?}

    //? if <1.21.10 {
    /*@Inject(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;checkHotbarKeyPressed(II)Z"), cancellable = true)
    private void bundleItemSlotMouseActionKeyHandling(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
    *///?} else {
    @Inject(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;checkHotbarKeyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"), cancellable = true)
    private void bundleItemSlotMouseActionKeyHandling(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        int keyCode = input.key();
    //?}
        Slot slot = this.bundlesBeyond$getHoveredBundleSlot();
        if (slot != null && BundleTooltipAdditions.handleKeybindsInBundleGui(slot, keyCode)) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    @Nullable
    protected Slot bundlesBeyond$getHoveredBundleSlot() {
        //? if >=26.4 {
        SlotWidget hoveredSlotWidget = this.getHoveredSlot();
        if (hoveredSlotWidget == null || !hoveredSlotWidget.slot().hasItem()) return null;
        Slot slot = hoveredSlotWidget.slot();
        // Every SlotWidget has a BundleMouseActions, whose matches() is exactly this check
        return slot.getItem().is(ItemTags.BUNDLES) ? slot : null;
        //?} else {
        /*if (this.hoveredSlot == null || !this.hoveredSlot.hasItem()) return null;
        for (ItemSlotMouseAction itemSlotMouseAction : this.itemSlotMouseActions) {
            if (itemSlotMouseAction instanceof BundleMouseActions && itemSlotMouseAction.matches(this.hoveredSlot)) {
                return this.hoveredSlot;
            }
        }
        return null;
        *///?}
    }
}
