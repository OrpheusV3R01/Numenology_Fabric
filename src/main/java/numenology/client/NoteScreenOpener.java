package numenology.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

import numenology.client.screen.NoteWritingScreen;

/**
 * Безопасная клиентская прослойка для открытия экрана записок.
 */
public class NoteScreenOpener {

    public static void openSuspected() {
        MinecraftClient client = MinecraftClient.getInstance();

        // Защита от повторного открытия (инструменты в обеих руках)
        if (client.currentScreen instanceof NoteWritingScreen) return;

        client.setScreen(new NoteWritingScreen(NoteWritingScreen.Mode.SUSPECTED, null));
    }

    public static void open(NoteWritingScreen.Mode mode, Screen parent) {
        MinecraftClient client = MinecraftClient.getInstance();
        client.setScreen(new NoteWritingScreen(mode, parent));
    }
}
