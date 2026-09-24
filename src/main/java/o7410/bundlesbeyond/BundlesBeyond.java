package o7410.bundlesbeyond;

//? if fabric {
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
//~ if >=26.1 keybinding -> keymapping, KeyBinding -> KeyMapping
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?}
//? if neoforge {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
*///?}
//? if <1.21.10 {
//import net.minecraft.Util;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;

//? if neoforge {
/*@Mod(value = BundlesBeyond.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = BundlesBeyond.MOD_ID, value = Dist.CLIENT)
*///?}
public class BundlesBeyond/*? if fabric {*/ implements ClientModInitializer/*?}*/ {

    public static final String MOD_ID = "bundlesbeyond";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    //? if <1.21.10 {
    //public static final String KEY_CATEGORY = Util.makeDescriptionId("key.category", Identifier.fromNamespaceAndPath(MOD_ID, "bundles_beyond"));
    //?} else {
    public static final KeyMapping.Category KEY_CATEGORY = /*? if fabric {*/KeyMapping.Category.register/*?} else {*//*new KeyMapping.Category*//*?}*/(
            Identifier.fromNamespaceAndPath(MOD_ID, "bundles_beyond")
    );
    //?}

    public static final KeyMapping SCROLL_AXIS_KEY = new KeyMapping(
            "key." + MOD_ID + ".scroll_axis",
            InputConstants.UNKNOWN.getValue(),
            KEY_CATEGORY
    );
    public static final KeyMapping MOD_ENABLED_KEY = new KeyMapping(
            "key." + MOD_ID + ".mod_enabled",
            InputConstants.UNKNOWN.getValue(),
            KEY_CATEGORY
    );

    public static boolean isModEnabled() {
        return BundlesBeyondConfig.config().modEnabledState.isEnabled();
    }

    //? if fabric {
    @Override
    public void onInitializeClient() {
    //?} else {
    //public BundlesBeyond(ModContainer container) {
    //?}
        BundlesBeyondConfig.load();

        //? if fabric {
        //~ if >=26.1 KeyBinding -> KeyMapping
        registerKeybinds(KeyMappingHelper::registerKeyMapping);
        ClientCommandRegistrationCallback.EVENT.register(BundlesBeyondCommand::registerCommand);
        //?}

        //? if neoforge {
        //container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, modListScreen) -> new BundlesBeyondConfigScreen(modListScreen));
        //?}
    }

    private static void registerKeybinds(Consumer<KeyMapping> register) {
        register.accept(SCROLL_AXIS_KEY);
        register.accept(MOD_ENABLED_KEY);
    }

    //? if neoforge {
    /*@SubscribeEvent
    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        //? if >=1.21.10 {
        event.registerCategory(KEY_CATEGORY);
        //?}
        registerKeybinds(event::register);
    }

    @SubscribeEvent
    private static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        BundlesBeyondCommand.registerCommand(event.getDispatcher(), event.getBuildContext());
    }
    *///?}

    public static int getKeyCode(KeyMapping keyBinding) {
        //? if fabric {
        //~ if >=26.1 KeyBinding -> KeyMapping
        return KeyMappingHelper.getBoundKeyOf(keyBinding).getValue();
        //?} else {
        //return keyBinding.getKey().getValue();
        //?}
    }

    public static void sendBundleSelectedPacket(int slotId, int selectedIndex) {
        ClientPacketListener clientPacketListener = Minecraft.getInstance().getConnection();
        if (clientPacketListener == null) return;
        ServerboundSelectBundleItemPacket packet = new ServerboundSelectBundleItemPacket(slotId, selectedIndex);
        clientPacketListener.send(packet);
    }

    public static void displayActionbar(Player player, Component message) {
        //? if >=26.1
        player.sendOverlayMessage(message);
        //? else
        //player.displayClientMessage(message, true);
    }
}
