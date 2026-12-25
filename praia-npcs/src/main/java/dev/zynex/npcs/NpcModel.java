package dev.zynex.npcs;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class NpcModel extends BipedEntityModel<NpcEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(new Identifier(PraiaMod.ID, "npc"), "main");
    private final ModelPart skirt, hatBrim, buns, ears, bow;

    public NpcModel(ModelPart root) {
        super(root);
        skirt = body.getChild("skirt");
        hatBrim = head.getChild("witch_hat");
        buns = head.getChild("buns");
        ears = head.getChild("ears");
        bow = head.getChild("bow");
        hat.visible = false;
    }

    private static void add(ModelPartData parent, String name, int u, int v,
                            float x, float y, float z, float dx, float dy, float dz) {
        parent.addChild(name, ModelPartBuilder.create().uv(u, v).cuboid(x, y, z, dx, dy, dz), ModelTransform.NONE);
    }

    public static TexturedModelData data() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0f);
        ModelPartData root = data.getRoot();
        ModelPartData head = root.getChild("head");
        add(root.getChild("body"), "skirt", 0, 32, -5, 10, -3, 10, 5, 6);
        add(head, "back_hair", 32, 32, -4, -7, 3.5f, 8, 12, 2);
        add(head, "lock_right", 0, 48, -5, -6, -3, 2, 10, 2);
        add(head, "lock_left", 0, 48, 3, -6, -3, 2, 10, 2);
        add(head, "bangs", 8, 48, -4, -8.3f, -4.6f, 8, 2, 1);
        add(head, "brow_right", 36, 52, -3.5f, -5.4f, -4.4f, 3, 1, 1);
        add(head, "brow_left", 36, 52, 0.5f, -5.4f, -4.4f, 3, 1, 1);
        add(head, "bow", 8, 52, 2, -8.8f, -5, 3, 2, 1);
        ModelPartData buns = head.addChild("buns", ModelPartBuilder.create(), ModelTransform.NONE);
        add(buns, "right", 16, 52, -5, -10, -1, 3, 3, 3);
        add(buns, "left", 16, 52, 2, -10, -1, 3, 3, 3);
        ModelPartData ears = head.addChild("ears", ModelPartBuilder.create(), ModelTransform.NONE);
        add(ears, "right", 28, 48, -4, -11, -1, 2, 3, 1);
        add(ears, "left", 28, 48, 2, -11, -1, 2, 3, 1);
        ModelPartData witch = head.addChild("witch_hat",
            ModelPartBuilder.create().uv(0, 64).cuboid(-6, -9, -6, 12, 1, 12), ModelTransform.NONE);
        add(witch, "crown", 0, 78, -3, -14, -3, 6, 5, 6);
        add(witch, "pumpkin", 24, 78, 4, -12, -4, 3, 3, 3);
        return TexturedModelData.of(data, 64, 96);
    }

    @Override
    public void setAngles(NpcEntity npc, float limbAngle, float limbDistance, float age, float yaw, float pitch) {
        super.setAngles(npc, limbAngle, limbDistance, age, yaw, pitch);
        String extras = PraiaMod.def(npc.getType()).extras();
        hatBrim.visible = extras.contains("hat");
        buns.visible = extras.contains("buns");
        ears.visible = extras.contains("ears");
        bow.visible = extras.contains("bow");
        skirt.visible = !npc.isBeach();
        hat.visible = false;
    }
}
