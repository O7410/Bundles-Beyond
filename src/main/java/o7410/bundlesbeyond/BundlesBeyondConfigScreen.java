package o7410.bundlesbeyond;

import com.google.common.base.Supplier;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
//? if <1.21.10 {
//import net.minecraft.client.gui.navigation.CommonInputs;
 //?} else {
import net.minecraft.client.input.KeyEvent;
//?}
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=1.21.8 {
//import net.minecraft.client.renderer.RenderPipelines;
//?} else {
//import net.minecraft.client.renderer.RenderType;
 //?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import o7410.bundlesbeyond.mixin.AbstractSliderButtonAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

import static o7410.bundlesbeyond.BundlesBeyondConfig.config;

public class BundlesBeyondConfigScreen extends Screen {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BundlesBeyond.MOD_ID, "textures/gui/config.png");
    private static final int BACKGROUND_WIDTH = 222;
    private static final int BACKGROUND_HEIGHT = 170;
    private static final Component FAILED_TO_RELOAD_TEXT = Component.literal("Failed to reload").withStyle(ChatFormatting.RED);
    private static final Component FAILED_TO_SAVE_TEXT = Component.literal("Failed to save").withStyle(ChatFormatting.RED);

    @Nullable private final Screen parentScreen;
    private ModEnabledStateButton[] modEnabledStateButtons;
    private ScrollModeButton[] scrollModeButtons;
    private StringWidget failedToReload;
    private StringWidget failedToSave;

    public BundlesBeyondConfigScreen(@Nullable Screen parentScreen) {
        super(Component.literal("Bundles Beyond config"));
        this.parentScreen = parentScreen;
    }

    @Override
    //? if >=26.4 {
    public void extractBackground(GuiGraphicsExtractor context) {
        super.extractBackground(context);
    //?} else {
    /*//~ if >=26.1 render -> extract
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        //~ if >=26.1 render -> extract
        super.extractBackground(context, mouseX, mouseY, delta);
    *///?}

        context.blit(
                //? if >=26.4 {
                GuiPipeline.TEXTURED,
                //?} else if >=1.21.8 {
                //RenderPipelines.GUI_TEXTURED,
                //?} else {
                //RenderType::guiTextured,
                //?}
                TEXTURE,
                (this.width - BACKGROUND_WIDTH) / 2,
                (this.height - BACKGROUND_HEIGHT) / 2,
                0.0F, 0.0F,
                BACKGROUND_WIDTH, BACKGROUND_HEIGHT,
                256, 256
        );
        //~ if >=26.1 '.drawString' -> '.text'
        context.text(
                this.font,
                "Mod Enabled State",
                (this.width - BACKGROUND_WIDTH) / 2 + 7,
                (this.height + BACKGROUND_HEIGHT) / 2 - 40,
                0xFFFFFFFF
        );
        //~ if >=26.1 drawCenteredString -> centeredText
        context.centeredText(
                this.font,
                "Scroll Mode",
                this.width / 2,
                (this.height - BACKGROUND_HEIGHT) / 2 + 5,
                0xFFFFFFFF
        );
        //~ if >=26.1 '.drawString' -> '.text'
        context.text(
                this.font,
                Component.literal("Made by 7410"),
                (this.width + BACKGROUND_WIDTH) / 2 - this.font.width("Made by 7410") - 10,
                (this.height + BACKGROUND_HEIGHT) / 2 - 40,
                0xFFFFFFFF
        );
    }

    @Override
    protected void init() {
        super.init();

        this.addRenderableWidget(
                Button.builder(Component.literal("Reload"), this::reloadConfig)
                        .bounds((this.width + BACKGROUND_WIDTH) / 2 - 49, (this.height + BACKGROUND_HEIGHT) / 2 - 30, 40, 20)
                        .tooltip(Tooltip.create(Component.literal("Reload config")))
                        .build());

        addModEnabledStateButtons();
        addScrollModeButtons();
        addFailedTextWidgets();

        this.addRenderableWidget(
                new SlotSizeSlider((this.width - BACKGROUND_WIDTH) / 2 + 116, (this.height - BACKGROUND_HEIGHT) / 2 + 63,
                        97, 20, config().slotSize));

        addBooleanButton("Reverse View", () -> config().reverseView, value -> config().reverseView = value,
                "Items start at top left, last items in the bottom right",
                (this.width - BACKGROUND_WIDTH) / 2 + 116, (this.height - BACKGROUND_HEIGHT) / 2 + 85, 96, 20);
        addBooleanButton("Container Slots", () -> config().containerSlots, value -> config().containerSlots = value,
                "Changes the texture of the bundle slot to the texture of the vanilla slot from containers",
                (this.width - BACKGROUND_WIDTH) / 2 + 7, (this.height - BACKGROUND_HEIGHT) / 2 + 63, 107, 20);
        addBooleanButton("Use Movement Keys", () -> config().useMovementKeys, value -> config().useMovementKeys = value,
                "Allow using the movement keys to move the selected slot",
                (this.width - BACKGROUND_WIDTH) / 2 + 7, (this.height - BACKGROUND_HEIGHT) / 2 + 107, 123, 20);
        addBooleanButton("Use Arrow Keys", () -> config().useArrowKeys, value -> config().useArrowKeys = value,
                "Allow using the arrow keys to move the selected slot",
                (this.width - BACKGROUND_WIDTH) / 2 + 7, (this.height - BACKGROUND_HEIGHT) / 2 + 85, 107, 20);
        addBooleanButton("Use Space", () -> config().useSpace, value -> config().useSpace = value,
                "Allow using the space key to put in and take out items in the bundle",
                (this.width - BACKGROUND_WIDTH) / 2 + 132, (this.height - BACKGROUND_HEIGHT) / 2 + 107, 81, 20);

        updateButtons();
    }

    private void addBooleanButton(String name, Supplier<Boolean> supplier, Consumer<Boolean> setter, String text, int x, int y, int width, int height) {
        Supplier<Component> labelSupplier = () -> Component.literal(name + ": " + (supplier.get() ? "ON" : "OFF"));
        Button.OnPress onPress = button -> {
            setter.accept(!supplier.get());
            button.setMessage(labelSupplier.get());
            BundlesBeyondConfig.save();
        };
        this.addRenderableWidget(Button.builder(labelSupplier.get(), onPress)
                .bounds(x, y, width, height)
                .tooltip(Tooltip.create(Component.literal(text)))
                .build());
    }

    private void addFailedTextWidgets() {
        this.failedToReload = new StringWidget(
                (this.width + BACKGROUND_WIDTH) / 2 - this.font.width(FAILED_TO_RELOAD_TEXT) - 10,
                (this.height + BACKGROUND_HEIGHT) / 2 - 40,
                this.font.width(FAILED_TO_RELOAD_TEXT),
                9,
                FAILED_TO_RELOAD_TEXT,
                this.font
        );
        this.failedToReload.setTooltip(Tooltip.create(Component.literal("See log for details")));
        setVisible(this.failedToReload, false);
        this.addRenderableWidget(this.failedToReload);

        this.failedToSave = new StringWidget(
                (this.width + BACKGROUND_WIDTH) / 2 - this.font.width(FAILED_TO_SAVE_TEXT) - 10,
                (this.height + BACKGROUND_HEIGHT) / 2 - 40,
                this.font.width(FAILED_TO_SAVE_TEXT),
                9,
                FAILED_TO_SAVE_TEXT,
                this.font
        );
        this.failedToSave.setTooltip(Tooltip.create(Component.literal("See log for details")));
        setVisible(this.failedToSave, false);
        this.addRenderableWidget(this.failedToSave);
    }

    private void addScrollModeButtons() {
        int topY = (this.height - BACKGROUND_HEIGHT) / 2;
        int leftX = (this.width - BACKGROUND_WIDTH) / 2;
        ScrollModeButton scrollModeVanillaButton = this.addRenderableWidget(
                new ScrollModeButton(ScrollMode.VANILLA,
                        leftX + 7, topY + 15, 62, 20));

        ScrollModeButton scrollModeHorizontalButton = this.addRenderableWidget(
                new ScrollModeButton(ScrollMode.HORIZONTAL,
                        leftX + 71, topY + 15, 70, 20));

        ScrollModeButton scrollModeVerticalButton = this.addRenderableWidget(
                new ScrollModeButton(ScrollMode.VERTICAL,
                        leftX + 143, topY + 15, 70, 20));

        ScrollModeButton scrollModeHoldForHorizontalButton = this.addRenderableWidget(
                new ScrollModeButton(ScrollMode.HOLD_FOR_HORIZONTAL,
                        leftX + 110, topY + 38, 103, 20));

        ScrollModeButton scrollModeHoldForVerticalButton = this.addRenderableWidget(
                new ScrollModeButton(ScrollMode.HOLD_FOR_VERTICAL,
                        leftX + 7, topY + 38, 101, 20));

        this.scrollModeButtons = new ScrollModeButton[] {
                scrollModeVanillaButton,
                scrollModeHorizontalButton,
                scrollModeVerticalButton,
                scrollModeHoldForHorizontalButton,
                scrollModeHoldForVerticalButton
        };
    }

    private void addModEnabledStateButtons() {
        int bottomY = (this.height + BACKGROUND_HEIGHT) / 2;
        int leftX = (this.width - BACKGROUND_WIDTH) / 2;
        ModEnabledStateButton modEnabledStateOnButton = this.addRenderableWidget(
                new ModEnabledStateButton(ModEnabledState.ON,
                        leftX + 7, bottomY - 30, 34, 20));

        ModEnabledStateButton modEnabledStateOffButton = this.addRenderableWidget(
                new ModEnabledStateButton(ModEnabledState.OFF,
                        leftX + 44, bottomY - 30, 34, 20));

        ModEnabledStateButton modEnabledStateHoldKeyButton = this.addRenderableWidget(
                new ModEnabledStateButton(ModEnabledState.HOLD_KEY,
                        leftX + 81, bottomY - 30, 71, 20));

        this.modEnabledStateButtons = new ModEnabledStateButton[] {
                modEnabledStateOnButton,
                modEnabledStateOffButton,
                modEnabledStateHoldKeyButton
        };
    }

    @Override
    public void onClose() {
        //~ if >=26.2 setScreen -> 'gui.setScreen'
        this.minecraft.gui.setScreen(this.parentScreen);
    }

    private void reloadConfig(Button button) {
        boolean failed = !BundlesBeyondConfig.load();
        setVisible(this.failedToReload, failed);
        if (failed) {
            setVisible(this.failedToSave, false);
        }
        this.updateButtons();
    }

    private void save() {
        boolean failed = !BundlesBeyondConfig.save();
        setVisible(this.failedToSave, failed);
        if (failed) {
            setVisible(this.failedToReload, false);
        }
    }

    private static void setVisible(StringWidget widget, boolean visible) {
        //? if >=26.4 {
        widget.setVisible(visible);
        //?} else {
        //widget.visible = visible;
        //?}
    }

    private void updateButtons() {
        BundlesBeyondConfig config = config();

        for (ModEnabledStateButton modEnabledStateButton : modEnabledStateButtons) {
            modEnabledStateButton.active = config.modEnabledState != modEnabledStateButton.modEnabledState;
        }

        for (ScrollModeButton scrollModeButton : scrollModeButtons) {
            scrollModeButton.active = config.scrollMode != scrollModeButton.scrollMode;
        }
    }

    private class ScrollModeButton extends Button/*? if >=1.21.11 {*/.Plain/*?}*/ {
        public final ScrollMode scrollMode;

        public ScrollModeButton(ScrollMode scrollMode, int x, int y, int width, int height) {
            this(scrollMode, scrollMode.getShortNameComponent(), scrollMode.getDescriptionComponent(), x, y, width, height);
        }

        public ScrollModeButton(ScrollMode scrollMode, Component message, Component description, int x, int y, int width, int height) {
            super(x, y, width, height, message, button -> {
                config().scrollMode = scrollMode;
                save();
                updateButtons();
            }, DEFAULT_NARRATION);
            this.setTooltip(Tooltip.create(description));
            this.scrollMode = scrollMode;
        }
    }

    private class ModEnabledStateButton extends Button/*? if >=1.21.11 {*/.Plain/*?}*/ {
        public final ModEnabledState modEnabledState;

        public ModEnabledStateButton(ModEnabledState modEnabledState, int x, int y, int width, int height) {
            super(x, y, width, height, modEnabledState.getShortNameComponent(), button -> {
                config().modEnabledState = modEnabledState;
                save();
                updateButtons();
            }, DEFAULT_NARRATION);
            this.setTooltip(Tooltip.create(modEnabledState.getDescriptionComponent()));
            this.modEnabledState = modEnabledState;
        }
    }

    private class SlotSizeSlider extends AbstractSliderButton {
        private static final int MIN_VALUE = 18;
        private static final int MAX_VALUE = 24;

        public SlotSizeSlider(int x, int y, int width, int height, int slotSize) {
            super(x, y, width, height, Component.empty(), calculateValue(slotSize));
            this.setTooltip(Tooltip.create(Component.literal("Makes the items in the bundle closer together")));
            updateMessage();
        }

        private int calculateSlotSize() {
            return (int) Math.round((this.value * (MAX_VALUE - MIN_VALUE) + MIN_VALUE) / 2) * 2;
        }

        private static double calculateValue(int slotSize) {
            return (double) (slotSize - MIN_VALUE) / (MAX_VALUE - MIN_VALUE);
        }

        @Override
        protected void updateMessage() {
            int slotSize = calculateSlotSize();
            this.setMessage(Component.literal("Slot Size: " + (slotSize != 24 ? slotSize : "Vanilla")));
        }

        @Override
        protected void applyValue() {
            int slotSize = calculateSlotSize();
            BundlesBeyondConfig config = config();
            if (config.slotSize != slotSize) {
                config.slotSize = slotSize;
                save();
            }
        }

        @Override
        //? if <1.21.10 {
        //public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        //?} else {
        public boolean keyPressed(KeyEvent input) {
            int keyCode = input.key();
        //?}
            AbstractSliderButtonAccessor self = (AbstractSliderButtonAccessor) this;
            //? if <1.21.10 {
            //if (CommonInputs.selected(keyCode)) {
            //?} else {
            if (input.isSelection()) {
            //?}
                self.setCanChangeValue(!self.getCanChangeValue());
                return true;
            }
            if (self.getCanChangeValue()) {
                boolean pressedLeft = keyCode == InputConstants.KEY_LEFT;
                if (pressedLeft || keyCode == InputConstants.KEY_RIGHT) {
                    int offset = pressedLeft ? -1 : 1;

                    this.value = calculateValue(Math.clamp(calculateSlotSize() + offset, MIN_VALUE, MAX_VALUE));
                    this.applyValue();
                    this.updateMessage();

                    return true;
                }
            }

            return false;
        }
    }
}
