package pl.cyberminer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MinerScreen extends Screen {
    private enum Page { DASHBOARD, GENERATORS, SECURITY, SETTINGS }
    private Page page = Page.DASHBOARD;
    private boolean waitingForKey = false;

    private static final int BG = 0xFF130D20;
    private static final int PANEL = 0xFF21182E;
    private static final int PANEL_ACTIVE = 0xFF59347C;
    private static final int PURPLE = 0xFF9B5DE5;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFB8ADC5;
    private static final int GREEN = 0xFF22C55E;
    private static final int RED = 0xFFEF4444;
    private static final int GRAY = 0xFF777777;

    private int panelX, panelY, panelW, panelH;

    public MinerScreen() {
        super(Text.literal("CYBER MINER"));
    }

    @Override
    protected void init() {
        panelW = Math.min(760, this.width - 32);
        panelH = Math.min(440, this.height - 32);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xB9000000);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        border(ctx, panelX, panelY, panelW, panelH, 0xFF493064);

        text(ctx, "CYBER MINER", panelX + 20, panelY + 16, WHITE, 2);
        pill(ctx, panelX + panelW - 104, panelY + 16, 82, 22,
                MinerConfig.systemEnabled ? GREEN : RED,
                MinerConfig.systemEnabled ? "ONLINE" : "OFFLINE");
        ctx.fill(panelX + 16, panelY + 48, panelX + panelW - 16, panelY + 49, 0xFF493064);

        int sideX = panelX + 16;
        int sideY = panelY + 64;
        int sideW = 150;
        String[] names = {"Dashboard", "Generatory", "Bezpieczeństwo", "Ustawienia"};
        Page[] pages = Page.values();
        for (int i = 0; i < names.length; i++) {
            int y = sideY + i * 42;
            boolean active = page == pages[i];
            rounded(ctx, sideX, y, sideW, 34, active ? PANEL_ACTIVE : PANEL, 7);
            text(ctx, names[i], sideX + 12, y + 11, active ? WHITE : MUTED, 1);
        }

        int contentX = sideX + sideW + 20;
        int contentW = panelX + panelW - 20 - contentX;
        int contentY = sideY;
        switch (page) {
            case DASHBOARD -> drawDashboard(ctx, contentX, contentY, contentW);
            case GENERATORS -> drawGenerators(ctx, contentX, contentY, contentW);
            case SECURITY -> drawSecurity(ctx, contentX, contentY, contentW);
            case SETTINGS -> drawSettings(ctx, contentX, contentY, contentW);
        }

        ctx.fill(panelX + 16, panelY + panelH - 30, panelX + panelW - 16, panelY + panelH - 29, 0xFF493064);
        centered(ctx, "CYBER MINER v1.0  •  FABRIC 1.21.4", panelX + panelW / 2,
                panelY + panelH - 20, 0xFFA99BB9);
        if (waitingForKey) {
            rounded(ctx, panelX + panelW / 2 - 150, panelY + panelH / 2 - 35, 300, 70, PANEL_ACTIVE, 10);
            centered(ctx, "NACIŚNIJ NOWY KLAWISZ", panelX + panelW / 2, panelY + panelH / 2 - 5, WHITE);
            centered(ctx, "ESC — anuluj", panelX + panelW / 2, panelY + panelH / 2 + 14, MUTED);
        }
    }

    private void drawDashboard(DrawContext ctx, int x, int y, int w) {
        text(ctx, "Dashboard", x, y, WHITE, 2);
        card(ctx, x, y + 34, w, 76, "STATUS BOTA");
        text(ctx, MinerConfig.systemEnabled ? "ON" : "OFF", x + 16, y + 65,
                MinerConfig.systemEnabled ? GREEN : RED, 2);
        int gap = 10;
        int cardW = (w - gap) / 2;
        card(ctx, x, y + 122, cardW, 76, "ZDOBYTE BLOKI");
        text(ctx, "0", x + 16, y + 153, WHITE, 2);
        card(ctx, x + cardW + gap, y + 122, cardW, 76, "ODWIEDZONE GENERATORY");
        text(ctx, "0", x + cardW + gap + 16, y + 153, WHITE, 2);
        card(ctx, x, y + 210, w, 70, "LICZBA UCIECZEK");
        text(ctx, "0", x + 16, y + 240, WHITE, 2);
        text(ctx, "Statystyki zostaną podłączone w kolejnych etapach.", x, y + 294, MUTED, 1);
    }

    private void drawGenerators(DrawContext ctx, int x, int y, int w) {
        text(ctx, "Generatory", x, y, WHITE, 2);
        text(ctx, "Wybierz, które generatory bot ma obsługiwać.", x, y + 25, MUTED, 1);
        String[] labels = {"Dąb #1", "Brzoza #2", "Akacja #3", "Ciemny dąb #4"};
        for (int i = 0; i < labels.length; i++) {
            int cy = y + 52 + i * 58;
            card(ctx, x, cy, w, 48, labels[i]);
            drawToggle(ctx, x + w - 66, cy + 14, MinerConfig.generators[i]);
        }
        text(ctx, "Lista demonstracyjna — wykrywanie dodamy później.", x, y + 300, MUTED, 1);
    }

    private void drawSecurity(DrawContext ctx, int x, int y, int w) {
        text(ctx, "Bezpieczeństwo", x, y, WHITE, 2);
        card(ctx, x, y + 34, w, 132, "AUTOMATYCZNA UCIECZKA");
        int barX = x + 18;
        int barY = y + 99;
        int hpTextW = 58;
        int barW = w - 36 - hpTextW - 12;
        int knobX = barX + Math.round((barW - 1) * (MinerConfig.escapeHp - 1) / 19.0f);
        ctx.fill(barX, barY - 4, barX + barW, barY + 4, GRAY);
        ctx.fill(barX, barY - 4, knobX, barY + 4, GREEN);
        // Kulka nakłada się na ciągły pasek — kolor paska przechodzi pod kulką.
        ctx.fill(knobX - 8, barY - 8, knobX + 8, barY + 8, WHITE);
        ctx.fill(knobX - 7, barY - 7, knobX + 7, barY + 7, 0xFFFFFFFF);
        text(ctx, "/20 HP", barX + barW + 12, barY - 5, WHITE, 1);
        text(ctx, "Próg ucieczki: " + MinerConfig.escapeHp + " HP", x + 18, y + 125, MUTED, 1);

        int cy = y + 174;
        card(ctx, x, cy, w, 158, "OPCJE LECZENIA");
        option(ctx, x + 16, cy + 38, w - 32, "Automatyczne leczenie", "Leczenie po ucieczce", MinerConfig.autoHeal);
        option(ctx, x + 16, cy + 78, w - 32, "Złote jabłka", "Automatyczne używanie", MinerConfig.goldenApples);
        option(ctx, x + 16, cy + 118, w - 32, "Powrót po leczeniu", "Wznowienie kopania", MinerConfig.returnAfterHeal);
    }

    private void drawSettings(DrawContext ctx, int x, int y, int w) {
        text(ctx, "Ustawienia", x, y, WHITE, 2);
        card(ctx, x, y + 34, w, 118, "GŁÓWNY SYSTEM");
        text(ctx, "Aktywacja bota", x + 16, y + 73, WHITE, 1);
        text(ctx, "Włącz lub wyłącz cały system CYBER MINER.", x + 16, y + 91, MUTED, 0);
        drawToggle(ctx, x + w - 66, y + 76, MinerConfig.systemEnabled);

        card(ctx, x, y + 166, w, 116, "KLAWISZ AKTYWACJI");
        text(ctx, "Aktualny klawisz:", x + 16, y + 205, MUTED, 1);
        String keyName = InputUtil.fromKeyCode(MinerConfig.activationKey, 0).getLocalizedText().getString();
        rounded(ctx, x + 16, y + 224, 62, 34, PANEL_ACTIVE, 6);
        centered(ctx, keyName, x + 47, y + 235, WHITE);
        rounded(ctx, x + 90, y + 224, Math.max(130, w - 110), 34, PURPLE, 6);
        centered(ctx, waitingForKey ? "NACIŚNIJ KLAWISZ..." : "Zmień klawisz", x + 90 + Math.max(130, w - 110) / 2, y + 235, WHITE);
    }

    private void card(DrawContext ctx, int x, int y, int w, int h, String title) {
        rounded(ctx, x, y, w, h, PANEL, 8);
        text(ctx, title, x + 14, y + 12, MUTED, 0);
    }

    private void option(DrawContext ctx, int x, int y, int w, String title, String subtitle, boolean on) {
        text(ctx, title, x, y, WHITE, 1);
        text(ctx, subtitle, x, y + 16, MUTED, 0);
        drawToggle(ctx, x + w - 54, y + 2, on);
    }

    private void drawToggle(DrawContext ctx, int x, int y, boolean on) {
        rounded(ctx, x, y, 48, 22, on ? 0xFF176B43 : 0xFF7F2929, 11);
        int knobX = on ? x + 28 : x + 4;
        ctx.fill(knobX, y + 4, knobX + 14, y + 18, WHITE);
    }

    private void pill(DrawContext ctx, int x, int y, int w, int h, int color, String label) {
        rounded(ctx, x, y, w, h, 0xFF21182E, 10);
        centered(ctx, label, x + w / 2, y + 7, color);
    }

    private void rounded(DrawContext ctx, int x, int y, int w, int h, int color, int radius) {
        ctx.fill(x + radius, y, x + w - radius, y + h, color);
        ctx.fill(x, y + radius, x + w, y + h - radius, color);
        ctx.fill(x + radius / 2, y + radius / 2, x + w - radius / 2, y + h - radius / 2, color);
    }

    private void border(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    private void text(DrawContext ctx, String value, int x, int y, int color, int scale) {
        ctx.drawText(textRenderer, value, x, y, color, false);
    }

    private void centered(DrawContext ctx, String value, int centerX, int y, int color) {
        ctx.drawText(textRenderer, value, centerX - textRenderer.getWidth(value) / 2, y, color, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int sideX = panelX + 16;
        int sideY = panelY + 64;
        if (mouseX >= sideX && mouseX <= sideX + 150) {
            int index = (int) ((mouseY - sideY) / 42);
            if (index >= 0 && index < 4) {
                page = Page.values()[index];
                waitingForKey = false;
                return true;
            }
        }
        int x = sideX + 170;
        int w = panelX + panelW - 20 - x;
        int y = sideY;

        if (page == Page.SECURITY) {
            int barX = x + 18;
            int barY = y + 99;
            int barW = w - 36 - 58 - 12;
            if (mouseX >= barX - 10 && mouseX <= barX + barW + 10 &&
                    mouseY >= barY - 15 && mouseY <= barY + 15) {
                setHpFromMouse(mouseX, barX, barW);
                return true;
            }
            int cy = y + 174;
            if (toggleHit(mouseX, mouseY, x + w - 70, cy + 36)) { MinerConfig.autoHeal = !MinerConfig.autoHeal; MinerConfig.save(); return true; }
            if (toggleHit(mouseX, mouseY, x + w - 70, cy + 76)) { MinerConfig.goldenApples = !MinerConfig.goldenApples; MinerConfig.save(); return true; }
            if (toggleHit(mouseX, mouseY, x + w - 70, cy + 116)) { MinerConfig.returnAfterHeal = !MinerConfig.returnAfterHeal; MinerConfig.save(); return true; }
        } else if (page == Page.GENERATORS) {
            for (int i = 0; i < 4; i++) {
                int cy = y + 52 + i * 58;
                if (toggleHit(mouseX, mouseY, x + w - 70, cy + 10)) {
                    MinerConfig.generators[i] = !MinerConfig.generators[i];
                    MinerConfig.save();
                    return true;
                }
            }
        } else if (page == Page.SETTINGS) {
            if (toggleHit(mouseX, mouseY, x + w - 70, y + 70)) {
                MinerConfig.systemEnabled = !MinerConfig.systemEnabled;
                MinerConfig.save();
                return true;
            }
            if (mouseX >= x + 80 && mouseX <= x + w && mouseY >= y + 220 && mouseY <= y + 265) {
                waitingForKey = true;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean toggleHit(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + 58 && my >= y && my <= y + 32;
    }

    private void setHpFromMouse(double mouseX, int barX, int barW) {
        float t = (float) ((mouseX - barX) / barW);
        MinerConfig.escapeHp = Math.max(1, Math.min(20, Math.round(t * 19) + 1));
        MinerConfig.save();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (page == Page.SECURITY && button == 0) {
            int x = panelX + 16 + 170;
            int w = panelX + panelW - 20 - x;
            setHpFromMouse(mouseX, x + 18, w - 36 - 58 - 12);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingForKey = false;
                return true;
            }
            MinerConfig.activationKey = keyCode;
            CyberMinerClient.openGuiKey.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
            net.minecraft.client.option.KeyBinding.updateKeysByCode();
            MinerConfig.save();
            waitingForKey = false;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        waitingForKey = false;
        if (client != null) client.setScreen(null);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
