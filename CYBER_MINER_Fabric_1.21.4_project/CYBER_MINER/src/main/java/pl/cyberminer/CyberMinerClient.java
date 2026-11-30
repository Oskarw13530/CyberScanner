package pl.cyberminer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class CyberMinerClient implements ClientModInitializer {
    public static final String MOD_ID = "cyber_miner";
    public static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        MinerConfig.load();
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cyber_miner.open_gui",
                InputUtil.Type.KEYSYM,
                MinerConfig.activationKey,
                KeyBinding.MISC_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new MinerScreen());
                } else if (client.currentScreen instanceof MinerScreen) {
                    client.setScreen(null);
                }
            }
        });
    }

    public static MinecraftClient client() {
        return MinecraftClient.getInstance();
    }
}
