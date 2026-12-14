package com.phonemod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** The phone home screen with app icons. */
public class PhoneScreen extends Screen {
    private static final int PHONE_W = 150;
    private static final int PHONE_H = 280;

    private record App(String name, int color) {}

    private static final App[] APPS = {
            new App("Phone", 0xFF34C759),
            new App("Contacts", 0xFF8E8E93),
            new App("FaceTime", 0xFF30D158),
            new App("Camera", 0xFF636366),
            new App("YouTube", 0xFFFF0000),
            new App("Instagram", 0xFFC13584),
    };

    private String toast = "";
    private long toastUntil = 0;

    public PhoneScreen() {
        super(Component.literal("Phone"));
    }

    private int left() { return (this.width - PHONE_W) / 2; }
    private int top() { return (this.height - PHONE_H) / 2; }

    private int iconX(int i) { return left() + 12 + (i % 3) * 46; }
    private int iconY(int i) { return top() + 40 + (i / 3) * 60; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int l = left(), t = top();
        // phone body + screen
        g.fill(l - 4, t - 4, l + PHONE_W + 4, t + PHONE_H + 4, 0xFF111111);
        g.fill(l, t, l + PHONE_W, t + PHONE_H, 0xFF1C2B4A);
        g.drawString(this.font, "6:29", l + 8, t + 6, 0xFFFFFFFF, false);

        for (int i = 0; i < APPS.length; i++) {
            int x = iconX(i), y = iconY(i);
            g.fill(x, y, x + 36, y + 36, APPS[i].color());
            String n = APPS[i].name();
            int tw = this.font.width(n);
            g.drawString(this.font, n, x + 18 - tw / 2, y + 40, 0xFFFFFFFF, false);
        }

        if (System.currentTimeMillis() < toastUntil) {
            g.drawCenteredString(this.font, toast, this.width / 2, t + PHONE_H - 20, 0xFFFFFF55);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        for (int i = 0; i < APPS.length; i++) {
            int x = iconX(i), y = iconY(i);
            if (mx >= x && mx <= x + 36 && my >= y && my <= y + 36) {
                openApp(APPS[i].name());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void openApp(String name) {
        if (name.equals("Contacts")) {
            Minecraft.getInstance().setScreen(new FriendsScreen(this));
        } else {
            toast = name + " - coming soon";
            toastUntil = System.currentTimeMillis() + 2000;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
