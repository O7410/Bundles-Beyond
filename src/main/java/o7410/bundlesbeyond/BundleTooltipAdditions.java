package o7410.bundlesbeyond;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractContainerMenu;
//~ if >=26.1 'ClickType' -> 'ContainerInput'
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import o7410.bundlesbeyond.mixin.AbstractContainerScreenAccessor;
/*? if <26.3 {*//*import org.lwjgl.glfw.GLFW;*//*?}*/

import static o7410.bundlesbeyond.BundlesBeyondConfig.config;

public class BundleTooltipAdditions {

    public static boolean handleKeybindsInBundleGui(Slot slot, int keyCode) {
        ItemStack stack = slot.getItem();
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) return false;
        BundlesBeyondConfig config = config();
        if (config.modEnabledState != ModEnabledState.HOLD_KEY && keyCode == BundlesBeyond.getKeyCode(BundlesBeyond.MOD_ENABLED_KEY)) {
            config.modEnabledState = config.modEnabledState == ModEnabledState.ON ? ModEnabledState.OFF : ModEnabledState.ON;
            BundlesBeyondConfig.save();
            BundlesBeyond.displayActionbar(player, Component.literal("Bundles Beyond " + (config.modEnabledState == ModEnabledState.ON ? "enabled" : "disabled")));
            //~ if >=26.1 getSelectedItem -> getSelectedItemIndex
            int selectedIndex = BundleItem.getSelectedItemIndex(stack);
            if (config.modEnabledState == ModEnabledState.ON) return true;
            int shownStacksWhenDisabled = BundleItem.getNumberOfItemsToShow(stack);
            if (selectedIndex >= shownStacksWhenDisabled) {
                selectedIndex = -1;
                BundleItem.toggleSelectedItem(stack, selectedIndex);
                BundlesBeyond.sendBundleSelectedPacket(slot.index, selectedIndex);
            }
            return true;
        }
        if (config.useSpace && keyCode == InputConstants.KEY_SPACE) {
            //~ if >=26.2 screen -> 'gui.screen()'
            if (client.gui.screen() instanceof AbstractContainerScreen<?> handledScreen) {
                AbstractContainerMenu currentScreenHandler = player.containerMenu;
                int button = currentScreenHandler.getCarried().isEmpty() ? 1 : 0; // right : left
                AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) handledScreen;
                //? if >=26.4 {
                // slot always comes from the hovered slot widget (see AbstractContainerScreenMixin)
                accessor.callSlotClicked(accessor.callGetHoveredSlot(), slot.index, button, ContainerInput.PICKUP);
                //?} else {
                /*//~ if >=26.1 ClickType -> ContainerInput
                accessor.callSlotClicked(slot, slot.index, button, ContainerInput.PICKUP);
                *///?}
            }
            return true;
        }

        if (!BundlesBeyond.isModEnabled()) return false;

        switch (keyCode) {
            case InputConstants.KEY_EQUALS, InputConstants.KEY_ADD -> {
                if (config.slotSize < 24) {
                    config.slotSize += 2;
                    String message = "Slot size is now: " + config.slotSize + (config.slotSize == 24 ? " (Vanilla)" : "");
                    BundlesBeyond.displayActionbar(player, Component.literal(message));
                    BundlesBeyondConfig.save();
                }
            }
            case InputConstants.KEY_MINUS, /*? if <26.3 {*//*GLFW.GLFW_KEY_KP_SUBTRACT *//*?} else {*/333/*?}*/ -> {
                if (config.slotSize > 18) {
                    config.slotSize -= 2;
                    String message = "Slot size is now: " + config.slotSize + (config.slotSize == 24 ? " (Vanilla)" : "");
                    BundlesBeyond.displayActionbar(player, Component.literal(message));
                    BundlesBeyondConfig.save();
                }
            }
        }

        if ((config.scrollMode == ScrollMode.HORIZONTAL || config.scrollMode == ScrollMode.VERTICAL) &&
                keyCode == BundlesBeyond.getKeyCode(BundlesBeyond.SCROLL_AXIS_KEY)) {
            config.scrollMode = config.scrollMode == ScrollMode.HORIZONTAL ? ScrollMode.VERTICAL : ScrollMode.HORIZONTAL;
            BundlesBeyondConfig.save();
            BundlesBeyond.displayActionbar(player, Component.literal("Now scrolling " + (config.scrollMode == ScrollMode.HORIZONTAL ? "horizontally" : "vertically")));
            return true;
        }

        //~ if >=26.1 getSelectedItem -> getSelectedItemIndex
        int selectedIndex = BundleItem.getSelectedItemIndex(stack);
        int size = BundleItem.getNumberOfItemsToShow(stack);
        if (size == 0) return false;
        int width = BundleTooltipAdditions.getModifiedBundleTooltipColumns(size);
        int height = BundleTooltipAdditions.getModifiedBundleTooltipRows(size, width);
        Options gameOptions = client.options;
        int forwardCode = BundlesBeyond.getKeyCode(gameOptions.keyUp);
        int leftCode = BundlesBeyond.getKeyCode(gameOptions.keyLeft);
        int backCode = BundlesBeyond.getKeyCode(gameOptions.keyDown);
        int rightCode = BundlesBeyond.getKeyCode(gameOptions.keyRight);
        boolean isUp = (keyCode == forwardCode && config.useMovementKeys) || (keyCode == InputConstants.KEY_UP && config.useArrowKeys);
        boolean isDown = (keyCode == backCode && config.useMovementKeys) || (keyCode == InputConstants.KEY_DOWN && config.useArrowKeys);
        boolean isLeft = (keyCode == leftCode && config.useMovementKeys) || (keyCode == InputConstants.KEY_LEFT && config.useArrowKeys);
        boolean isRight = (keyCode == rightCode && config.useMovementKeys) || (keyCode == InputConstants.KEY_RIGHT && config.useArrowKeys);
        if (isUp || isDown) {
            selectedIndex = BundleTooltipAdditions.offsetVertical(size, width, height, selectedIndex, isDown ? 1 : -1);
        } else if (isLeft || isRight) {
            selectedIndex = BundleTooltipAdditions.offsetHorizontal(size, width, height, selectedIndex, isRight ? 1 : -1);
        } else {
            return false;
        }
        if (selectedIndex == -1) return false;

        BundleItem.toggleSelectedItem(stack, selectedIndex);
        BundlesBeyond.sendBundleSelectedPacket(slot.index, selectedIndex);
        return true;
    }

    public static int offsetVertical(int size, int width, int height, int selectedIndex, int offset) {
        if (config().reverseView) offset = -offset;
        int defaultSelectedIndex = config().reverseView ? size - 1 : 0;

        if (height == 1) {
            return selectedIndex == -1 ? defaultSelectedIndex : -1;
        }

        if (selectedIndex == -1) {
            selectedIndex = defaultSelectedIndex;
        }

        int emptySlotsAtTheStart = width * height - size;
        int gridIndex = selectedIndex + emptySlotsAtTheStart;
        int gridX = gridIndex % width;
        int gridY = gridIndex / width;

        gridY += offset;

        if (gridY < 0) {
            gridY += height;
        }

        if (gridY >= height) {
            gridY -= height;
        }

        if (gridY == 0 && gridX < emptySlotsAtTheStart) {
            if (height == 2) return -1;
            gridY += offset;
            if (gridY < 0) {
                gridY += height;
            }
        }
        gridIndex = gridY * width + gridX;
        selectedIndex = gridIndex - emptySlotsAtTheStart;

        return selectedIndex;
    }

    public static int offsetHorizontal(int size, int width, int height, int selectedIndex, int offset) {
        if (size == 1) {
            return selectedIndex == -1 ? 0 : -1;
        }

        if (config().reverseView) {
            if (selectedIndex == -1) {
                selectedIndex = size - 1;
                if (offset > 0) return selectedIndex;
            }
            offset = -offset;
        }

        int emptySlotsAtTheStart = width * height - size;
        int gridIndex = selectedIndex + emptySlotsAtTheStart;
        int gridX = gridIndex % width;

        boolean isFirstRow = selectedIndex < (width - emptySlotsAtTheStart);

        int thisRowWidth = isFirstRow ? (width - emptySlotsAtTheStart) : width;
        if (thisRowWidth == 1) {
            return selectedIndex == 0 ? -1 : 0;
        }
        int indexInRow = isFirstRow ? selectedIndex : gridX;

        indexInRow += offset;

        if (indexInRow < 0) {
            indexInRow = thisRowWidth - 1;
        }

        if (indexInRow >= thisRowWidth) {
            indexInRow = 0;
        }

        gridX = isFirstRow ? indexInRow + emptySlotsAtTheStart : indexInRow;

        gridIndex = gridIndex / width * width + gridX;
        selectedIndex = gridIndex - emptySlotsAtTheStart;

        return selectedIndex;
    }

    public static int getModifiedBundleTooltipColumns(int size) {
        return Math.max(4, Mth.ceil(Math.sqrt(size)));
    }

    public static int getModifiedBundleTooltipColumnsPixels(int size) {
        return getModifiedBundleTooltipColumns(size) * config().slotSize;
    }

    public static int getModifiedBundleTooltipRows(int size, int columns) {
        return Mth.positiveCeilDiv(size, columns);
    }
}
