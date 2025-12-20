package fish.cartcounter;

import fish.cartcounter.config.CartCounterConfig;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

public class CartCounter implements ClientModInitializer {
    public static final String MOD_ID = "cartcounter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding toggleKeybind;
    private static KeyBinding configKeybind;
    public static CartCounterConfig config;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Cart Counter mod initialized!");

        config = me.fzzyhmstrs.fzzy_config.api.ConfigApi.registerAndLoadConfig(
                (Supplier<CartCounterConfig>) CartCounterConfig::new,
                me.fzzyhmstrs.fzzy_config.api.RegisterType.CLIENT
        );

        toggleKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cartcounter.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                "category.cartcounter"
        ));

        configKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cartcounter.config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F9,
                "category.cartcounter"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKeybind.wasPressed()) {
                boolean newValue = !config.display.enabled.get();
                config.display.enabled = new ValidatedBoolean(newValue);
                config.save();

                if (client.player != null && config.keybinds.showToggleMessage.get()) {
                    client.player.sendMessage(
                            net.minecraft.text.Text.literal("Cart Counter: " + (newValue ? "§aON" : "§cOFF")),
                            true
                    );
                }
            }

            while (configKeybind.wasPressed()) {
                if (client.currentScreen == null) {
                    me.fzzyhmstrs.fzzy_config.api.ConfigApi.INSTANCE.openScreen("cartcounter:config");
                }
            }
        });
    }
}