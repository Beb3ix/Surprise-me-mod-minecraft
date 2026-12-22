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
    private static final int TOTAL_WEIGHT = 96;

    private static final List<WheelOption> OPTIONS = List.of(
            new WheelOption("random_item", "Предмет", 25, 0xFF55D6A4),
            new WheelOption("random_mob", "Моб", 25, 0xFFFFB454),
            new WheelOption("random_effect", "Эффект", 25, 0xFF67B7FF),
            new WheelOption("time_change", "Время", 12, 0xFFB58BFF),
            new WheelOption("random_teleport", "Телепорт", 8, 0xFFFF7F91),
            new WheelOption("unexpected_death", "Смерть", 1, 0xFFFF626E)
    );

    // Keep the last result visible indefinitely. A new server payload starts
    // the next spin and replaces the previous result.
    private static String selectedId;
    private static long startedAtNanos;
    private static boolean spinning;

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
        spinning = true;
    }

    private static void render(GuiGraphicsExtractor graphics,
                               net.minecraft.client.DeltaTracker deltaTracker) {
        if (selectedId == null) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.font == null) return;

        long elapsed = Math.max(0L, System.nanoTime() - startedAtNanos);
        float progress = spinning
                ? Math.min(1.0F, elapsed / (float) SPIN_DURATION_NS)
                : 1.0F;
        if (spinning && progress >= 1.0F) spinning = false;

        float eased = 1.0F - (float) Math.pow(1.0F - progress, 4.0);
        int screenWidth = graphics.guiWidth();

        // Slightly smaller than the previous panel while retaining readable text.
        int panelWidth = 202;
        int panelHeight = 116;
        int panelX = screenWidth - panelWidth - 10;
        int panelY = 10;

        // Layered frame, subtle shadow, dark glass-like surface and accent.
        graphics.fill(panelX - 2, panelY + 2, panelX + panelWidth + 2,
                panelY + panelHeight + 4, 0x55000000);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xE8111928);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 2, 0xFF9B79FF);
        graphics.fill(panelX, panelY + 2, panelX + 3, panelY + panelHeight - 2, 0xFF55D6A4);
        graphics.fill(panelX + 3, panelY + 29, panelX + panelWidth - 7,
                panelY + 30, 0x553F5268);

        graphics.text(minecraft.font, "SURPRISE ME", panelX + 9, panelY + 6, 0xFFFFFFFF);
        graphics.text(minecraft.font,
                spinning ? "СЛУЧАЙНЫЙ ВЫБОР..." : "РЕЗУЛЬТАТ СОХРАНЁН",
                panelX + 9, panelY + 18, spinning ? 0xFFB9C5D6 : 0xFF8CFFB0);

        int centerX = panelX + 49;
        int centerY = panelY + 76;
        int radius = 27;
        int selectedIndex = indexOf(selectedId);
        double step = (Math.PI * 2.0) / OPTIONS.size();
        double targetRotation = Math.PI * 2.0 * 6.0
                - (selectedIndex < 0 ? 0 : selectedIndex * step);
        double rotation = eased * targetRotation;

        // Soft halo and three concentric rings give the wheel depth.
        drawRing(graphics, centerX, centerY, 34, 0x334D6688, 2);
        drawRing(graphics, centerX, centerY, 31, 0x667B8DA8, 1);
        graphics.fill(centerX - 20, centerY - 20, centerX + 20, centerY + 20, 0xFF202D40);
        graphics.fill(centerX - 15, centerY - 15, centerX + 15, centerY + 15, 0xFF111A28);

        for (int i = 0; i < OPTIONS.size(); i++) {
            WheelOption option = OPTIONS.get(i);
            double angle = -Math.PI / 2.0 + i * step + rotation;
            int dotX = centerX + (int) Math.round(Math.cos(angle) * radius);
            int dotY = centerY + (int) Math.round(Math.sin(angle) * radius);
            boolean selected = !spinning && i == selectedIndex;
            int dotSize = selected ? 9 : 6;
            int half = dotSize / 2;
            if (selected) {
                graphics.fill(dotX - 6, dotY - 6, dotX + 7, dotY + 7, 0x6655D6A4);
            }
            graphics.fill(dotX - half, dotY - half, dotX + half + 1, dotY + half + 1,
                    option.color);
        }

        // Fixed pointer and center hub.
        graphics.fill(centerX - 2, centerY - radius - 7,
                centerX + 3, centerY - radius - 1, 0xFFFFFFFF);
        graphics.fill(centerX - 3, centerY - 3, centerX + 4, centerY + 4, 0xFFFFFFFF);
        graphics.fill(centerX - 1, centerY - 1, centerX + 2, centerY + 2, 0xFF9B79FF);

        int listX = panelX + 91;
        int listY = panelY + 35;
        for (int i = 0; i < OPTIONS.size(); i++) {
            WheelOption option = OPTIONS.get(i);
            int rowY = listY + i * 11;
            boolean selected = !spinning && i == selectedIndex;
            if (selected) {
                graphics.fill(listX - 4, rowY - 1, panelX + panelWidth - 7,
                        rowY + 9, 0x554FD39C);
            }
            graphics.fill(listX, rowY + 1, listX + 5, rowY + 6, option.color);
            graphics.text(minecraft.font, option.name, listX + 9, rowY,
                    selected ? 0xFFFFFFFF : 0xFFD8E0EA);
            String chance = String.format(Locale.ROOT, "%.2f%%",
                    option.weight * 100.0 / TOTAL_WEIGHT);
            int chanceX = panelX + panelWidth - 8 - minecraft.font.width(chance);
            graphics.text(minecraft.font, chance, chanceX, rowY, 0xFFB9C5D6);
        }

        if (!spinning && selectedIndex >= 0) {
            graphics.text(minecraft.font, "ВЫПАЛО: " + OPTIONS.get(selectedIndex).name,
                    panelX + 9, panelY + 101, 0xFF8CFFB0);
        } else {
            graphics.text(minecraft.font, "ОЖИДАНИЕ РЕЗУЛЬТАТА",
                    panelX + 9, panelY + 101, 0xFF8FA2B8);
        }
    }

    private static void drawRing(GuiGraphicsExtractor graphics, int centerX, int centerY,
                                 int radius, int color, int thickness) {
        // Pixel-drawn circular outline, compatible with the HUD extractor API.
        for (int angle = 0; angle < 360; angle += 5) {
            double radians = Math.toRadians(angle);
            int x = centerX + (int) Math.round(Math.cos(radians) * radius);
            int y = centerY + (int) Math.round(Math.sin(radians) * radius);
            graphics.fill(x, y, x + thickness, y + thickness, color);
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
