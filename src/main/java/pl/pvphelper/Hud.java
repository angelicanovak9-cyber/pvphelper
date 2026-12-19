package pl.pvphelper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public final class Hud {
    private static final int GREEN = 0xFF40FF40;
    private static final int RED = 0xFFFF2020;
    private static final int GRAY = 0xFF606060;
    private static final int BLACK = 0xFF000000;

    private Hud() {}

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.enabled || mc.player == null || mc.options.hudHidden || mc.currentScreen != null) return;

        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;

        if (Config.dot) {
            int c = Logic.attack ? RED : GRAY;
            ctx.fill(cx - 3, cy - 18, cx + 4, cy - 11, BLACK);
            ctx.fill(cx - 2, cy - 17, cx + 3, cy - 12, c);
        }

        if (Config.arrows) {
            if (Logic.fwd) arrow(ctx, cx, cy - 32, 0);
            if (Logic.back) arrow(ctx, cx, cy + 28, 2);
            if (Logic.left) arrow(ctx, cx - 28, cy, 3);
            if (Logic.right) arrow(ctx, cx + 28, cy, 1);
        }
    }

    /** dir: 0 = gora, 1 = prawo, 2 = dol, 3 = lewo */
    private static void arrow(DrawContext ctx, int x, int y, int dir) {
        for (int i = 0; i < 6; i++) {
            switch (dir) {
                case 0 -> ctx.fill(x - i, y - 5 + i, x + i + 1, y - 4 + i, GREEN);
                case 2 -> ctx.fill(x - i, y + 4 - i, x + i + 1, y + 5 - i, GREEN);
                case 3 -> ctx.fill(x - 5 + i, y - i, x - 4 + i, y + i + 1, GREEN);
                case 1 -> ctx.fill(x + 4 - i, y - i, x + 5 - i, y + i + 1, GREEN);
            }
        }
    }
}
