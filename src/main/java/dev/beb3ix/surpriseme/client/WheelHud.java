package dev.beb3ix.surpriseme.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Locale;

public final class WheelHud {
    private static final long SPIN_DURATION_NS = 4_000_000_000L;
    private static final long DISPLAY_DURATION_NS = 5_800_000_000L;
    private static final int TOTAL_WEIGHT = 96;

    private static final List<WheelOption> OPTIONS = List.of(
            new WheelOption("random_item", "Предмет", 25, 0xFF55D6A4),
            new WheelOption("random_mob", "Моб", 25, 0xFFFFB454),
            new WheelOption("random_effect", "Эффект", 25, 0xFF67B7FF),
            new WheelOption("time_change", "Время", 12, 0xFFB58BFF),
            new WheelOption("random_teleport", "Телепорт", 8, 0xFFFF7F91),
            new WheelOption("unexpected_death", "Смерть", 1, 0xFFFF5555)
    );

    private static String selectedId;
    private static long startedAtNanos;

    private WheelHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.BOSS_BAR,
                Identifier.fromNamespaceAndPath("surprise_me", "event_wheel_hud"),
                WheelHud::render
        );
    }

    public static void start(String eventId) {
        selectedId = eventId;
        startedAtNanos = System.nanoTime();
    }

    private static void render(GuiGraphicsExtractor graphics,
                               net.minecraft.client.DeltaTracker deltaTracker) {
        if (selectedId == null) return;

        long elapsed = System.nanoTime() - startedAtNanos;
        if (elapsed >= DISPLAY_DURATION_NS) {
            selectedId = null;
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.font == null) return;

        float progress = Math.min(1.0F, elapsed / (float) SPIN_DURATION_NS);
        float eased = 1.0F - (float) Math.pow(1.0F - progress, 4.0);
        int width = graphics.guiWidth();

        int panelX = width - 224;
        int panelY = 12;
        int panelWidth = 212;
        int panelHeight = 126;

        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xD916202C);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 2, 0xFF8C6BFF);
        graphics.text(minecraft.font, "SURPRISE ME", panelX + 10, panelY + 7, 0xFFFFFFFF);
        graphics.text(minecraft.font,
                progress < 1.0F ? "КОЛЕСО ВРАЩАЕТСЯ..." : "ВЫПАЛО СОБЫТИЕ",
                panelX + 10, panelY + 19, progress < 1.0F ? 0xFFB9C5D6 : 0xFF8CFFB0);

        int centerX = panelX + 54;
        int centerY = panelY + 78;
        int radius = 34;
        graphics.fill(centerX - 40, centerY - 40, centerX + 40, centerY + 40, 0x663B4A5E);

        int selectedIndex = indexOf(selectedId);
        double step = (Math.PI * 2.0) / OPTIONS.size();
        double targetRotation = Math.PI * 2.0 * 6.0
                - (selectedIndex < 0 ? 0 : selectedIndex * step);
        double rotation = eased * targetRotation;

        for (int i = 0; i < OPTIONS.size(); i++) {
            WheelOption option = OPTIONS.get(i);
            double angle = -Math.PI / 2.0 + i * step + rotation;
            int dotX = centerX + (int) Math.round(Math.cos(angle) * radius);
            int dotY = centerY + (int) Math.round(Math.sin(angle) * radius);
            int dotSize = progress >= 1.0F && i == selectedIndex ? 11 : 7;
            int half = dotSize / 2;
            graphics.fill(dotX - half, dotY - half, dotX + half + 1, dotY + half + 1,
                    option.color);
        }

        // Fixed pointer at the top of the wheel.
        graphics.fill(centerX - 2, centerY - radius - 8,
                centerX + 3, centerY - radius - 1, 0xFFFFFFFF);
        graphics.fill(centerX - 1, centerY - 2, centerX + 2, centerY + 2, 0xFFFFFFFF);

        int listX = panelX + 108;
        int listY = panelY + 34;
        for (int i = 0; i < OPTIONS.size(); i++) {
            WheelOption option = OPTIONS.get(i);
            int rowY = listY + i * 13;
            boolean selected = progress >= 1.0F && i == selectedIndex;
            if (selected) {
                graphics.fill(listX - 4, rowY - 2, panelX + panelWidth - 7,
                        rowY + 10, 0x6655D6A4);
            }
            graphics.fill(listX, rowY + 1, listX + 5, rowY + 6, option.color);
            graphics.text(minecraft.font, option.name, listX + 9, rowY,
                    selected ? 0xFFFFFFFF : 0xFFD8E0EA);
            String chance = String.format(Locale.ROOT, "%.2f%%",
                    option.weight * 100.0 / TOTAL_WEIGHT);
            int chanceX = panelX + panelWidth - 8 - minecraft.font.width(chance);
            graphics.text(minecraft.font, chance, chanceX, rowY, 0xFFB9C5D6);
        }

        if (progress >= 1.0F && selectedIndex >= 0) {
            graphics.text(minecraft.font, OPTIONS.get(selectedIndex).name,
                    panelX + 10, panelY + 111, 0xFFFFFFFF);
        }
    }

    private static int indexOf(String id) {
        for (int i = 0; i < OPTIONS.size(); i++) {
            if (OPTIONS.get(i).id.equals(id)) return i;
        }
        return -1;
    }

    private record WheelOption(String id, String name, int weight, int color) {}
}
