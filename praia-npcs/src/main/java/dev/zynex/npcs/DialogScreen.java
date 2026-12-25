package dev.zynex.npcs;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

public class DialogScreen extends Screen {
    public final int entityId;
    private String line;
    private int friendship;
    private boolean beach;

    public DialogScreen(int entityId, Text name, String line, int friendship, boolean beach) {
        super(name);
        this.entityId = entityId;
        this.line = line;
        this.friendship = friendship;
        this.beach = beach;
    }

    public void update(String line, int friendship, boolean beach) {
        this.line = line;
        this.friendship = friendship;
        this.beach = beach;
        clearAndInit();
    }

    @Override
    protected void init() {
        int x = width - 130;
        int y = height / 2 - 34;
        button("Conversar", PraiaMod.TALK, x, y);
        button(beach ? "Roupa normal" : "Look de praia", PraiaMod.OUTFIT, x, y + 24);
        addDrawableChild(ButtonWidget.builder(Text.literal("Fechar"), b -> close())
            .dimensions(x, y + 48, 110, 20).build());
    }

    private void button(String label, int action, int x, int y) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> sendAction(action))
            .dimensions(x, y, 110, 20).build());
    }

    private void sendAction(int action) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(entityId);
        buf.writeVarInt(action);
        ClientPlayNetworking.send(PraiaMod.ACTION, buf);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(20, height - 70, width - 20, height - 20, 0xB0000000);
        context.drawTextWithShadow(textRenderer, title, 30, height - 62, 0xFFFFAAD4);
        context.drawTextWithShadow(textRenderer, line, 30, height - 46, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Amizade: " + friendship, 30, height - 32, 0xFFAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void removed() {
        if (ClientPlayNetworking.canSend(PraiaMod.ACTION)) sendAction(PraiaMod.CLOSE);
    }

    @Override
    public boolean shouldPause() { return false; }
}
