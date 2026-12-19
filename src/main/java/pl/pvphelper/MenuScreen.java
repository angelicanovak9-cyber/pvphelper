package pl.pvphelper;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private final ButtonWidget[] modeButtons = new ButtonWidget[Mode.values().length];
    private ButtonWidget enabledBtn, arrowsBtn, dotBtn;

    public MenuScreen() {
        super(Text.literal("PvP Helper"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 60;

        enabledBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            Config.enabled = !Config.enabled;
            refresh();
        }).dimensions(cx - 130, y, 260, 20).build());

        Mode[] modes = Mode.values();
        int w = 62;
        int gap = 4;
        int total = modes.length * w + (modes.length - 1) * gap;
        int x0 = cx - total / 2;
        for (int i = 0; i < modes.length; i++) {
            final Mode m = modes[i];
            modeButtons[i] = addDrawableChild(ButtonWidget.builder(Text.literal(m.label), b -> {
                Config.mode = m;
                refresh();
            }).dimensions(x0 + i * (w + gap), y + 30, w, 20).build());
        }

        arrowsBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            Config.arrows = !Config.arrows;
            refresh();
        }).dimensions(cx - 130, y + 80, 128, 20).build());

        dotBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            Config.dot = !Config.dot;
            refresh();
        }).dimensions(cx + 2, y + 80, 128, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(cx - 130, y + 110, 260, 20).build());

        refresh();
    }

    private void refresh() {
        enabledBtn.setMessage(Text.literal("Mod: " + (Config.enabled ? "WŁĄCZONY" : "WYŁĄCZONY")));
        arrowsBtn.setMessage(Text.literal("Strzałki: " + (Config.arrows ? "TAK" : "NIE")));
        dotBtn.setMessage(Text.literal("Kropka: " + (Config.dot ? "TAK" : "NIE")));
        Mode[] modes = Mode.values();
        for (int i = 0; i < modes.length; i++) {
            boolean sel = modes[i] == Config.mode;
            modeButtons[i].setMessage(Text.literal(sel ? "§a[" + modes[i].label + "]" : modes[i].label));
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int y = this.height / 2 - 60;
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, y - 20, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(Config.mode.description), cx, y + 56, 0xAAAAAA);
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }
}
