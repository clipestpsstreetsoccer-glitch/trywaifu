package dev.zynex.npcs;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class PraiaMod implements ModInitializer {
    public static final String ID = "praianpcs";
    public static final Identifier OPEN = new Identifier(ID, "open");
    public static final Identifier ACTION = new Identifier(ID, "action");
    public static final int TALK = 0, OUTFIT = 1, CLOSE = 2;

    public record Def(String id, String name, int primary, int secondary, String extras) {}
    public static final Def[] DEFS = {
        new Def("morgana", "Morgana", 0x2b1c28, 0x6d3f8f, "hat"),
        new Def("cecilia", "Cecília", 0x3a2228, 0xd97fa6, "bow,buns"),
        new Def("mia", "Mia", 0x17131a, 0xe4d8e6, "ears"),
        new Def("violeta", "Violeta", 0x4a2560, 0x8d8793, "bow,buns"),
        new Def("ambar", "Âmbar", 0x35201f, 0xb98a55, "buns,bow"),
        new Def("lili", "Lili", 0xe5a8c4, 0xd9799f, "bow,buns"),
        new Def("luna", "Luna", 0xd3c6de, 0xe8e0ee, "buns,bow"),
        new Def("scarlet", "Scarlet", 0x1d1520, 0x8e1d30, "buns,bow"),
        new Def("nina", "Nina", 0x9a1fb0, 0xb83fc0, "buns,bow")
    };
    public static final Map<String, EntityType<NpcEntity>> TYPES = new LinkedHashMap<>();

    public static Def def(EntityType<?> type) {
        String path = Registries.ENTITY_TYPE.getId(type).getPath();
        for (Def d : DEFS) if (d.id().equals(path)) return d;
        return DEFS[0];
    }

    @Override
    public void onInitialize() {
        for (Def d : DEFS) {
            EntityType<NpcEntity> type = Registry.register(Registries.ENTITY_TYPE, new Identifier(ID, d.id()),
                FabricEntityTypeBuilder.<NpcEntity>create(SpawnGroup.MISC, NpcEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.8f)).build());
            TYPES.put(d.id(), type);
            FabricDefaultAttributeRegistry.register(type, NpcEntity.attributes());
            Item egg = Registry.register(Registries.ITEM, new Identifier(ID, d.id() + "_spawn_egg"),
                new SpawnEggItem(type, d.primary(), d.secondary(), new Item.Settings()));
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(group -> group.add(egg));
        }
        ServerPlayNetworking.registerGlobalReceiver(ACTION, (server, player, handler, buf, sender) -> {
            int entityId = buf.readVarInt();
            int action = buf.readVarInt();
            server.execute(() -> {
                Entity e = player.getWorld().getEntityById(entityId);
                if (e instanceof NpcEntity npc) npc.handle(player, action);
            });
        });
    }
}
