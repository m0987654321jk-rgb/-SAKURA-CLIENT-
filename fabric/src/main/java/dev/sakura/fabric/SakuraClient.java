package dev.sakura.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import dev.sakura.fabric.modules.BuiltinModules;
import dev.sakura.fabric.modules.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class SakuraClient implements ClientModInitializer {
    private static KeyMapping openGuiKey;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath("sakura", "main")
            );

    @Override
    public void onInitializeClient() {
        BuiltinModules.registerAll();

        openGuiKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key.sakura.open_gui",
                        InputConstants.Type.KEYBOARD,
                        344,
                        CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.gui.screen() instanceof SakuraScreen) {
                    client.gui.setScreen(null);
                } else if (client.player != null) {
                    client.gui.setScreen(new SakuraScreen());
                }
            }
        });
    }
}
