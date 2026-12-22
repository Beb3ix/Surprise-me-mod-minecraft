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
    private static final long TICK_DURATION_NS = 50_000_000L;
    private static final int TOTAL_WEIGHT = 96;

    private static final List<WheelOption> OPTIONS = List.of(
            new WheelOption("random_item", "Предмет", 25, 0xFF55D6A4),
            new WheelOption("random_mob", "Моб", 25, 0xFFFFB454),
            new WheelOption("random_effect", "Эффект", 25, 0xFF67B7FF),
            new WheelOption("time_change", "Время", 12, 0xFFB58BFF),
            new WheelOption("random_teleport", "Телепорт", 8, 0xFFFF7F91),
            new WheelOption("unexpected_death", "Смерть", 1, 0xFFFF626E)
    );

    private static String selectedId;
    private static long startedAtNanos;
    private static long nextSpinAtNanos;
    private static boolean spinning;

    private WheelHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.BOSS_BAR,
                Identifier.fromNamespaceAndPath("surprise_me", "event_wheel_hud"),
                WheelHud::render
        );
    }

    public static void start(String eventId, int ticksUntilNextSpin) {
        selectedId = eventId;
        startedAtNanos = System.nanoTime();
        nextSpinAtNanos = startedAtNanos + Math.max(0, ticksUntilNextSpin) * TICK_DURATION_NS;
        spinning = true;
    }

    private static void render(GuiGraphicsExtractor graphics,
                               net.minecraft.client.DeltaTracker deltaTracker) {
        if (selectedId == null) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.font == null) return;

        long now = System.nanoTime();
        long elapsed = Math.max(0L, now - startedAtNanos);
        float progress = spinning
                ? Math.min(1.0F, elapsed / (float) SPIN_DURATION_NS)
                : 1.0F;
        if (spinning && progress >= 1.0F) spinning = false;

        float eased = 1.0F - (float) Math.pow(1.0F - progress, 4.0);
        int screenWidth = graphics.guiWidth();

        // A taller layout reserves separate rows for the result and countdown.
        int panelWidth = Math.min(224, screenWidth - 12);
        int panelHeight = 154;
        int panelX = screenWidth - panelWidth - 6;
        int panelY = 8;

        graphics.fill(panelX - 2, panelY + 2, panelX + panelWidth + 2,
                panelY + panelHeight + 4, 0x55000000);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xEF111A28);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 3, 0xFF9B79FF);
        graphics.fill(panelX, panelY + 3, panelX + 3, panelY + panelHeight - 3, 0xFF55D6A4);

        graphics.text(minecraft.font, "SURPRISE ME", panelX + 10, panelY + 7, 0xFFFFFFFF);
        graphics.text(minecraft.font,
                spinning ? "КОЛЕСО ВРАЩАЕТСЯ" : "ПОСЛЕДНИЙ РЕЗУЛЬТАТ",
                panelX + 10, panelY + 20, spinning ? 0xFFB9C5D6 : 0xFF8CFFB0);
        graphics.fill(panelX + 9, panelY + 33, panelX + panelWidth - 8,
                panelY + 34, 0x553F5268);

        int centerX = panelX + 48;
        int centerY = panelY + 88;
        int radius = 27;
        int selectedIndex = indexOf(selectedId);
        double step = (Math.PI * 2.0) / OPTIONS.size();
        double targetRotation = Math.PI * 2.0 * 6.0
                - (selectedIndex < 0 ? 0 : selectedIndex * step);
        double rotation = eased * targetRotation;

        // Circular wheel body, replacing the square-looking center in the old HUD.
        drawDisc(graphics, centerX, centerY, 35, 0xFF263449);
        drawRing(graphics, centerX, centerY, 35, 0xFF60728C, 1);
        drawRing(graphics, centerX, centerY, 31, 0x665F7897, 1);
        drawDisc(graphics, centerX, centerY, 19, 0xFF111A28);
        drawRing(graphics, centerX, centerY, 19, 0xFF9B79FF, 1);

        for (int i = 0; i < OPTIONS.size(); i++) {
            WheelOption option = OPTIONS.get(i);
            double angle = -Math.PI / 2.0 + i * step + rotation;
            int dotX = centerX + (int) Math.round(Math.cos(angle) * radius);
            int dotY = centerY + (int) Math.round(Math.sin(angle) * radius);
            boolean selected = !spinning && i == selectedIndex;
            int dotSize = selected ? 10 : 7;
            int half = dotSize / 2;
            if (selected) drawDisc(graphics, dotX, dotY, 7, 0x6655D6A4);
            graphics.fill(dotX - half, dotY - half, dotX + half + 1, dotY + half + 1,
                    option.color);
        }

        // Fixed pointer and polished central hub.
        graphics.fill(centerX - 3, centerY - radius - 9, centerX + 4,
                centerY - radius - 2, 0xFFFFFFFF);
        drawDisc(graphics, centerX, centerY, 6, 0xFF9B79FF);
        drawDisc(graphics, centerX, centerY, 3, 0xFFFFFFFF);

        int listX = panelX + 94;
        int listY = panelY + 39;
        for (int i = 0; i < OPTIONS.size(); i++) {
            WheelOption option = OPTIONS.get(i);
            int rowY = listY + i * 12;
            boolean selected = !spinning && i == selectedIndex;
            if (selected) {
                graphics.fill(listX - 5, rowY - 2, panelX + panelWidth - 8,
                        rowY + 10, 0x6655D6A4);
            }
            graphics.fill(listX, rowY + 1, listX + 6, rowY + 7, option.color);
            graphics.text(minecraft.font, option.name, listX + 10, rowY,
                    selected ? 0xFFFFFFFF : 0xFFD8E0EA);
            String chance = String.format(Locale.ROOT, "%.2f%%",
                    option.weight * 100.0 / TOTAL_WEIGHT);
            int chanceX = panelX + panelWidth - 8 - minecraft.font.width(chance);
            graphics.text(minecraft.font, chance, chanceX, rowY,
                    selected ? 0xFFFFFFFF : 0xFFB9C5D6);
        }

        int footerY = panelY + 127;
        String resultText = !spinning && selectedIndex >= 0
                ? "ВЫПАЛО: " + OPTIONS.get(selectedIndex).name
                : "ОЖИДАНИЕ РЕЗУЛЬТАТА";
        graphics.text(minecraft.font, resultText, panelX + 10, footerY, 0xFF8CFFB0);

        long remainingNs = Math.max(0L, nextSpinAtNanos - now);
        long remainingSeconds = (remainingNs + 999_999_999L) / 1_000_000_000L;
        String timer = remainingNs == 0L
                ? "СЛЕДУЮЩИЙ ПРОКРУТ: СКОРО"
                : "СЛЕДУЮЩИЙ ПРОКРУТ: " + formatTime(remainingSeconds);
        graphics.fill(panelX + 9, panelY + 142, panelX + panelWidth - 8,
                panelY + 143, 0x553F5268);
        graphics.text(minecraft.font, timer, panelX + 10, panelY + 144, 0xFFB9C5D6);
    }

    private static String formatTime(long seconds) {
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    private static void drawDisc(GuiGraphicsExtractor graphics, int centerX, int centerY,
                                 int radius, int color) {
        for (int y = -radius; y <= radius; y++) {
            int halfWidth = (int) Math.floor(Math.sqrt(radius * radius - y * y));
            graphics.fill(centerX - halfWidth, centerY + y,
                    centerX + halfWidth + 1, centerY + y + 1, color);
        }
    }

    private static void drawRing(GuiGraphicsExtractor graphics, int centerX, int centerY,
                                 int radius, int color, int thickness) {
        for (int angle = 0; angle < 360; angle += 3) {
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
