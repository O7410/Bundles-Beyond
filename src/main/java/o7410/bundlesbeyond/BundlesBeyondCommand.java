package o7410.bundlesbeyond;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
//? if >=1.21.10 {
import net.minecraft.client.gui.screens.ChatScreen;
//?}
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
//? if >=26.4 {
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
//?}
import net.minecraft.commands.arguments.StringRepresentableArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

//? if fabric {
//~ if <26.1 ClientCommands -> ClientCommandManager {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
//~}
//?} else {
/*import static net.minecraft.commands.Commands.literal;
import static net.minecraft.commands.Commands.argument;
*///?}
import static com.mojang.brigadier.arguments.BoolArgumentType.bool;
import static o7410.bundlesbeyond.BundlesBeyondConfig.config;

public class BundlesBeyondCommand {

    private static <T extends Enum<T> & StringRepresentable> ArgumentType<T> enumArgument(Codec<T> codec, Supplier<T[]> values) {
        //? if >=26.4 {
        return new StringRepresentableArgument<T>(codec, values) {
            @Override
            public SerializableArgument.Type<? extends StringRepresentableArgument<T>> type() {
                return SerializableArgument.singletonType(this);
            }
        }.toBrigadier();
        //?} else {
        //return new StringRepresentableArgument<>(codec, values) {};
        //?}
    }

    private static SuggestionProvider<FabricClientCommandSource> suggestions(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggester) {
        //? if >=26.4 {
        return new SerializableCustomSuggestion() {
            @Override
            public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
                return suggester.apply(builder);
            }

            // NeoForge reads this when merging client commands into the server's command tree
            @Override
            public SerializableCustomSuggestion.Type<? extends SerializableCustomSuggestion> type() {
                return SerializableCustomSuggestion.singletonType(this);
            }
        }.toBrigadier();
        //?} else {
        /*return (context, builder) -> suggester.apply(builder);
        *///?}
    }

    public static void registerCommand(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
        dispatcher.register(literal("bundlesbeyond")
                .executes(BundlesBeyondCommand::configScreen)

                .then(literal("mod_enabled_state")
                        .executes(simpleGet(() ->
                                Component.literal("Bundles Beyond enabled state is currently: ")
                                        .append(config().modEnabledState.getShortNameComponent())))
                        .then(argument("state", enumArgument(ModEnabledState.CODEC, ModEnabledState::values))
                                .suggests(suggestions(BundlesBeyondCommand::getModEnabledStateSuggestions))
                                .executes(BundlesBeyondCommand::setModEnabledState)))

                .then(literal("scroll_mode")
                        .executes(simpleGet(() ->
                                Component.literal("Scroll mode is currently: ")
                                        .append(config().scrollMode.getShortNameComponent())))
                        .then(argument("mode", enumArgument(ScrollMode.CODEC, ScrollMode::values))
                                .suggests(suggestions(BundlesBeyondCommand::getScrollModeSuggestions))
                                .executes(BundlesBeyondCommand::setScrollMode)))

                .then(literal("slot_size")
                        .executes(simpleGet(() -> {
                            int slotSize = config().slotSize;
                            return Component.literal("Slot size is currently: " + slotSize + (slotSize == 24 ? " (Vanilla)" : ""));
                        }))
                        .then(argument("size", IntegerArgumentType.integer(18))
                                .suggests(suggestions(BundlesBeyondCommand::getSlotSizeSuggestions))
                                .executes(BundlesBeyondCommand::setSlotSize)))

                .then(literal("reverse_view")
                        .executes(simpleGet(() ->
                                Component.literal("Reverse view is currently: " + (config().reverseView ? "ON" : "OFF"))))
                        .then(argument("value", bool())
                                .executes(BundlesBeyondCommand::setReverseView)))

                .then(literal("container_slots")
                        .executes(simpleGet(() ->
                                Component.literal("Container slots are currently: " + (config().containerSlots ? "ON" : "OFF"))))
                        .then(argument("value", bool())
                                .executes(BundlesBeyondCommand::setContainerSlots)))

                .then(literal("use_movement_keys")
                        .executes(simpleGet(() ->
                                Component.literal("Use movement keys is currently: " + (config().containerSlots ? "ON" : "OFF"))))
                        .then(argument("value", bool())
                                .executes(BundlesBeyondCommand::setUseMovementKeys)))

                .then(literal("use_arrow_keys")
                        .executes(simpleGet(() ->
                                Component.literal("Use arrow keys is currently: " + (config().useArrowKeys ? "ON" : "OFF"))))
                        .then(argument("value", bool())
                                .executes(BundlesBeyondCommand::setUseArrowKeys)))

                .then(literal("use_space")
                        .executes(simpleGet(() ->
                                Component.literal("Use space is currently: " + (config().useSpace ? "ON" : "OFF"))))
                        .then(argument("value", bool())
                                .executes(BundlesBeyondCommand::setUseSpace)))

                .then(literal("reloadconfig")
                        .executes(BundlesBeyondCommand::reloadConfig))
        );
    }

    private static void sendFeedback(CommandContext<FabricClientCommandSource> context, Component text) {
        var source = context.getSource();
        //? if fabric
        source.sendFeedback(text);
        //? if neoforge
        //source.sendSuccess(() -> text, false);
    }

    private static void sendError(CommandContext<FabricClientCommandSource> context, Component text) {
        var source = context.getSource();
        //? if fabric
        source.sendError(text);
        //? if neoforge
        //source.sendFailure(text);
    }

    private static Command<FabricClientCommandSource> simpleGet(Supplier<Component> reply) {
        return context -> {
            sendFeedback(context, reply.get());
            return 0;
        };
    }

    private static void saveConfig(CommandContext<FabricClientCommandSource> context) {
        if (!BundlesBeyondConfig.save()) {
            sendError(context, Component.literal("Failed to save Bundles Beyond config"));
        }
    }

    private static int configScreen(CommandContext<FabricClientCommandSource> context) {
        Minecraft client = Minecraft.getInstance();
        //? if >=1.21.10 {
        //~ if >=26.2 screen -> 'gui.screen()'
        if (client.gui.screen() instanceof ChatScreen chatScreen) {
            chatScreen.insertText("", true);
        }
        //?}
        client.setLastInputType(InputType.NONE);
        //~ if >=26.2 setScreen -> 'gui.setScreen'
        client.gui.setScreen(new BundlesBeyondConfigScreen(null));
        return 0;
    }

    private static int reloadConfig(CommandContext<FabricClientCommandSource> context) {
        if (BundlesBeyondConfig.load()) {
            sendFeedback(context, Component.literal("Reloaded Bundles Beyond config"));
        } else {
            sendError(context, Component.literal("Failed to reload Bundles Beyond config"));
        }
        return 0;
    }

    private static CompletableFuture<Suggestions> getModEnabledStateSuggestions(SuggestionsBuilder builder) {
        for (ModEnabledState state : ModEnabledState.values()) {
            builder.suggest(state.id, state.getDescriptionComponent());
        }
        return builder.buildFuture();
    }

    private static int setModEnabledState(CommandContext<FabricClientCommandSource> context) {
        ModEnabledState newModEnabledState = context.getArgument("state", ModEnabledState.class);
        sendFeedback(context, Component.literal("Bundles Beyond enabled state is now: ").append(newModEnabledState.getShortNameComponent()));
        BundlesBeyondConfig config = config();
        if (config.modEnabledState != newModEnabledState) {
            config.modEnabledState = newModEnabledState;
            saveConfig(context);
        }
        return 0;
    }

    private static CompletableFuture<Suggestions> getScrollModeSuggestions(SuggestionsBuilder builder) {
        for (ScrollMode scrollMode : ScrollMode.values()) {
            builder.suggest(scrollMode.id, scrollMode.getDescriptionComponent());
        }
        return builder.buildFuture();
    }

    private static int setScrollMode(CommandContext<FabricClientCommandSource> context) {
        ScrollMode newMode = context.getArgument("mode", ScrollMode.class);
        sendFeedback(context, Component.literal("Scroll mode is now: ").append(newMode.getShortNameComponent()));
        BundlesBeyondConfig config = config();
        if (config.scrollMode != newMode) {
            config.scrollMode = newMode;
            saveConfig(context);
        }
        return 0;
    }

    private static CompletableFuture<Suggestions> getSlotSizeSuggestions(SuggestionsBuilder builder) {
        builder.suggest(24);
        return builder.buildFuture();
    }

    private static int setSlotSize(CommandContext<FabricClientCommandSource> context) {
        int slotSize = IntegerArgumentType.getInteger(context, "size");
        sendFeedback(context, Component.literal("Slot size is now: " + slotSize + (slotSize == 24 ? " (Vanilla)" : "")));
        BundlesBeyondConfig config = config();
        if (config.slotSize != slotSize) {
            config.slotSize = slotSize;
            saveConfig(context);
        }
        return 0;
    }

    private static int setReverseView(CommandContext<FabricClientCommandSource> context) {
        boolean reverseView = BoolArgumentType.getBool(context, "value");
        sendFeedback(context, Component.literal("Reverse view is now: " + (reverseView ? "ON" : "OFF")));
        BundlesBeyondConfig config = config();
        if (config.reverseView != reverseView) {
            config.reverseView = reverseView;
            saveConfig(context);
        }
        return 0;
    }

    private static int setContainerSlots(CommandContext<FabricClientCommandSource> context) {
        boolean containerSlots = BoolArgumentType.getBool(context, "value");
        sendFeedback(context, Component.literal("Container slots are now: " + (containerSlots ? "ON" : "OFF")));
        BundlesBeyondConfig config = config();
        if (config.containerSlots != containerSlots) {
            config.containerSlots = containerSlots;
            saveConfig(context);
        }
        return 0;
    }

    private static int setUseMovementKeys(CommandContext<FabricClientCommandSource> context) {
        boolean useMovementKeys = BoolArgumentType.getBool(context, "value");
        sendFeedback(context, Component.literal("Use movement keys is now: " + (useMovementKeys ? "ON" : "OFF")));
        BundlesBeyondConfig config = config();
        if (config.useMovementKeys != useMovementKeys) {
            config.useMovementKeys = useMovementKeys;
            saveConfig(context);
        }
        return 0;
    }

    private static int setUseArrowKeys(CommandContext<FabricClientCommandSource> context) {
        boolean useArrowKeys = BoolArgumentType.getBool(context, "value");
        sendFeedback(context, Component.literal("Use arrow keys is now: " + (useArrowKeys ? "ON" : "OFF")));
        BundlesBeyondConfig config = config();
        if (config.useArrowKeys != useArrowKeys) {
            config.useArrowKeys = useArrowKeys;
            saveConfig(context);
        }
        return 0;
    }

    private static int setUseSpace(CommandContext<FabricClientCommandSource> context) {
        boolean useSpace = BoolArgumentType.getBool(context, "value");
        sendFeedback(context, Component.literal("Use space is now: " + (useSpace ? "ON" : "OFF")));
        BundlesBeyondConfig config = config();
        if (config.useArrowKeys != useSpace) {
            config.useArrowKeys = useSpace;
            saveConfig(context);
        }
        return 0;
    }
}
