package o7410.bundlesbeyond.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=26.4
import net.minecraft.client.gui.components.inventory.SlotWidget;
//~ if >=26.1 'ClickType' -> 'ContainerInput'
import net.minecraft.world.inventory.ContainerInput;
//? if <26.4
//import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    //? if >=26.4 {
    @Invoker
    void callSlotClicked(SlotWidget slot, int slotId, int button, ContainerInput actionType);

    @Invoker
    SlotWidget callGetHoveredSlot();
    //?} else {
    /*@Invoker
    //~ if >=26.1 'ClickType' -> 'ContainerInput'
    void callSlotClicked(Slot slot, int slotId, int button, ContainerInput actionType);
    *///?}
}
