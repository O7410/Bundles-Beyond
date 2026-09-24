package o7410.bundlesbeyond;

import com.google.gson.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//?} else {
//import net.neoforged.fml.loading.FMLPaths;
//?}

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;

public class BundlesBeyondConfig {
    private static final Path CONFIG_PATH =
            //? if fabric {
            FabricLoader.getInstance().getConfigDir()
            //?} else {
            //FMLPaths.CONFIGDIR.get()
            //?}
            .resolve("bundles_beyond.json");
    private static final Gson GSON = new GsonBuilder()
            //? if >=1.21.4
            .setStrictness(Strictness.STRICT)
            .setPrettyPrinting()
            .create();

    private static final Codec<Integer> BUNDLE_SLOT_SIZE_CODEC = Codec.INT.comapFlatMap(
            integer -> integer >= 18 && integer <= 24 && integer % 2 == 0 ?
                    DataResult.success(integer) :
                    DataResult.error(() -> "slotSize must be one of 18/20/22/24, found " + integer),
            Function.identity()
    );
    private static final Codec<BundlesBeyondConfig> CODEC = RecordCodecBuilder.create(instance -> {
        BundlesBeyondConfig defaults = new BundlesBeyondConfig();
        return instance.group(
                ScrollMode.CODEC.optionalFieldOf("scrollMode", defaults.scrollMode).forGetter(config -> config.scrollMode),
                ModEnabledState.CODEC.optionalFieldOf("modEnabledState", defaults.modEnabledState).forGetter(config -> config.modEnabledState),
                BUNDLE_SLOT_SIZE_CODEC.optionalFieldOf("slotSize", defaults.slotSize).forGetter(config -> config.slotSize),
                Codec.BOOL.optionalFieldOf("containerSlots", defaults.containerSlots).forGetter(config -> config.containerSlots),
                Codec.BOOL.optionalFieldOf("reverseView", defaults.containerSlots).forGetter(config -> config.reverseView),
                Codec.BOOL.optionalFieldOf("useMovementKeys", defaults.useMovementKeys).forGetter(config -> config.useMovementKeys),
                Codec.BOOL.optionalFieldOf("useArrowKeys", defaults.useArrowKeys).forGetter(config -> config.useArrowKeys),
                Codec.BOOL.optionalFieldOf("useSpace", defaults.useSpace).forGetter(config -> config.useSpace)
        ).apply(instance, (
                scrollMode,
                modEnabledState,
                slotSize,
                containerSlots,
                reverseView,
                useMovementKeys,
                useArrowKeys,
                useSpace
        ) -> {
            BundlesBeyondConfig config = new BundlesBeyondConfig();
            config.scrollMode = scrollMode;
            config.modEnabledState = modEnabledState;
            config.slotSize = slotSize;
            config.containerSlots = containerSlots;
            config.reverseView = reverseView;
            config.useMovementKeys = useMovementKeys;
            config.useArrowKeys = useArrowKeys;
            config.useSpace = useSpace;
            return config;
        });
    });

    private static BundlesBeyondConfig instance = new BundlesBeyondConfig();

    public ScrollMode scrollMode = ScrollMode.VANILLA;
    public ModEnabledState modEnabledState = ModEnabledState.ON;
    public int slotSize = 24;
    public boolean containerSlots = false;
    public boolean reverseView = false;
    public boolean useMovementKeys = true;
    public boolean useArrowKeys = true;
    public boolean useSpace = true;

    public static BundlesBeyondConfig config() {
        return instance;
    }

    public static boolean save() {
        try (BufferedWriter writer = Files.newBufferedWriter(CONFIG_PATH)) {
            BundlesBeyond.LOGGER.info("Writing config to file");
            GSON.toJson(toJson(), writer);
            return true;
        } catch (IOException | JsonIOException | SecurityException e) {
            BundlesBeyond.LOGGER.error("Error writing config to file: {}", e.toString());
            return false;
        }
    }

    @SuppressWarnings("LoggingSimilarMessage")
    public static boolean load() {
        try {
            if (!Files.exists(CONFIG_PATH)) {
                BundlesBeyond.LOGGER.info("Creating config file in '{}'", CONFIG_PATH);
                save();
                return true;
            }
            BundlesBeyond.LOGGER.info("Reading config from file");
            try (BufferedReader reader = Files.newBufferedReader(CONFIG_PATH)) {
                JsonObject rawConfig;
                try {
                    rawConfig = GSON.fromJson(reader, JsonObject.class);
                } catch (JsonSyntaxException e) {
                    BundlesBeyond.LOGGER.error("Error reading config from file: {}", e.toString());
                    save();
                    return false;
                }
                if (rawConfig.has("scrollAxisKeybindMode")) {
                    BundlesBeyond.LOGGER.info("Migrating old config");
                    migrateOldConfig(rawConfig);
                }
                BundlesBeyondConfig config = fromJson(rawConfig);
                if (config == null) {
                    return false;
                }
                instance = config;
                return true;
            } catch (IOException | JsonIOException e) {
                BundlesBeyond.LOGGER.error("Error reading config from file: {}", e.toString());
                return false;
            }
        } catch (SecurityException e) {
            BundlesBeyond.LOGGER.error("Error reading config from file: {}", e.toString());
            return false;
        }
    }

    private static BundlesBeyondConfig fromJson(JsonObject jsonObject) {
        return CODEC.parse(JsonOps.INSTANCE, jsonObject).resultOrPartial(BundlesBeyond.LOGGER::error).orElse(null);
    }

    private static JsonObject toJson() {
        return CODEC.encodeStart(JsonOps.INSTANCE, instance).getOrThrow().getAsJsonObject();
    }

    private static void migrateOldConfig(JsonObject config) {
        if (config.has("scrollAxisKeybindMode")) {
            String oldScrollMode = config.get("scrollAxisKeybindMode").getAsString();

            if ("toggle".equals(oldScrollMode)) {
                boolean isHorizontal = config.has("scrollingToggledHorizontal")
                        && config.get("scrollingToggledHorizontal").getAsBoolean();

                config.addProperty("scrollMode", isHorizontal ? "horizontal" : "vertical");
            }

            config.remove("scrollAxisKeybindMode");
            config.remove("scrollingToggledHorizontal");
        }

        if (config.has("modEnabledKeyModeOnToggle") && !config.get("modEnabledKeyModeOnToggle").getAsBoolean()) {
            config.addProperty("modEnabledState", "hold_key");
        } else {
            boolean isOn = config.has("modEnabledWhenOnToggle")
                    && config.get("modEnabledWhenOnToggle").getAsBoolean();

            config.addProperty("modEnabledState", isOn ? "on" : "off");
        }

        config.remove("modEnabledKeyModeOnToggle");
        config.remove("modEnabledWhenOnToggle");
    }

}
