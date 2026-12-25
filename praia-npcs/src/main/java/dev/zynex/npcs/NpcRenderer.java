package dev.zynex.npcs;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;

public class NpcRenderer extends BipedEntityRenderer<NpcEntity, NpcModel> {
    public NpcRenderer(EntityRendererFactory.Context context) {
        super(context, new NpcModel(context.getPart(NpcModel.LAYER)), 0.5f);
    }

    @Override
    public Identifier getTexture(NpcEntity npc) {
        String suffix = npc.isBeach() ? "_praia" : "";
        return new Identifier(PraiaMod.ID, "textures/entity/" + PraiaMod.def(npc.getType()).id() + suffix + ".png");
    }
}
