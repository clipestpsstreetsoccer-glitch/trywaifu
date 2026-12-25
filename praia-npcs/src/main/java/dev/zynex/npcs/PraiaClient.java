package dev.zynex.npcs;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class PraiaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(NpcModel.LAYER, NpcModel::data);
        PraiaMod.TYPES.values().forEach(t -> EntityRendererRegistry.register(t, NpcRenderer::new));
        ClientPlayNetworking.registerGlobalReceiver(PraiaMod.OPEN, (client, handler, buf, sender) -> {
            int id = buf.readVarInt();
            String line = buf.readString();
            int friendship = buf.readVarInt();
            boolean beach = buf.readBoolean();
            client.execute(() -> {
                if (client.world == null || client.player == null) return;
                Entity npc = client.world.getEntityById(id);
                if (npc == null) return;
                if (client.currentScreen instanceof DialogScreen s && s.entityId == id) {
                    s.update(line, friendship, beach);
                    return;
                }
                Vec3d d = npc.getEyePos().subtract(client.player.getEyePos());
                client.player.setYaw((float) (MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0f);
                client.player.setPitch((float) -(MathHelper.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * 180.0 / Math.PI));
                client.player.setVelocity(Vec3d.ZERO);
                client.setScreen(new DialogScreen(id, npc.getDisplayName(), line, friendship, beach));
            });
        });
    }
}
