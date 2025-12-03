package fish.cartcounter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CartCounter implements ClientModInitializer {
    public static final String MOD_ID = "cartcounter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding toggleKeybind;
    public static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Cart Counter mod initialized!");

        toggleKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cartcounter.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                "category.cartcounter"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKeybind.wasPressed()) {
                enabled = !enabled;
                }
            })
       ;
    }
}
