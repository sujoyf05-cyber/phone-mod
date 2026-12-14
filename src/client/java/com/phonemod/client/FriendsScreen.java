package com.phonemod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Contacts app: add friends by real Minecraft username. */
public class FriendsScreen extends Screen {
    private final Screen parent;
    private EditBox input;

    public FriendsScreen(Screen parent) {
        super(Component.literal("Contacts"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        input = new EditBox(this.font, cx - 90, 40, 120, 20, Component.literal("Username"));
        input.setMaxLength(16);
        input.setHint(Component.literal("Minecraft username"));
        this.addRenderableWidget(input);
        this.setInitialFocus(input);

        this.addRenderableWidget(Button.builder(Component.literal("Add"), b -> {
            if (FriendStore.add(input.getValue())) input.setValue("");
        }).bounds(cx + 36, 40, 54, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Back"), b ->
                Minecraft.getInstance().setScreen(parent)).bounds(cx - 40, this.height - 30, 80, 20).build());

        rebuildRemoveButtons();
    }

    private void rebuildRemoveButtons() {
        // remove buttons are drawn in render(); clicks handled in mouseClicked below
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int cx = this.width / 2;
        g.drawCenteredString(this.font, "Contacts", cx, 20, 0xFFFFFFFF);
        List<String> friends = FriendStore.all();
        int y = 75;
        for (String f : friends) {
            g.drawString(this.font, f, cx - 90, y, 0xFFFFFFFF, false);
            g.drawString(this.font, "[x]", cx + 70, y, 0xFFFF5555, false);
            y += 14;
        }
        if (friends.isEmpty()) {
            g.drawCenteredString(this.font, "No friends yet", cx, 75, 0xFFAAAAAA);
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        int cx = this.width / 2;
        double mx = event.x(), my = event.y();
        int y = 75;
        for (String f : List.copyOf(FriendStore.all())) {
            if (mx >= cx + 70 && mx <= cx + 90 && my >= y - 2 && my <= y + 10) {
                FriendStore.remove(f);
                return true;
            }
            y += 14;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
