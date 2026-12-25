package dev.zynex.npcs;

import java.util.EnumSet;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class NpcEntity extends PathAwareEntity {
    private static final TrackedData<Boolean> BEACH =
        DataTracker.registerData(NpcEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final String[] LINES = {
        "Oi! Tudo bem por aqui?",
        "O mar está ótimo hoje.",
        "Você já viu o pôr do sol daqui?",
        "Se achar uma concha bonita, me mostra.",
        "Bom conversar com você!"
    };
    private UUID partner;
    private final NbtCompound friendship = new NbtCompound();

    public NpcEntity(EntityType<? extends NpcEntity> type, World world) {
        super(type, world);
        setCustomName(Text.literal(PraiaMod.def(type).name()));
        setCustomNameVisible(true);
        setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new TalkGoal());
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        goalSelector.add(7, new LookAroundGoal(this));
    }

    private class TalkGoal extends Goal {
        TalkGoal() { setControls(EnumSet.of(Control.MOVE, Control.LOOK, Control.JUMP)); }
        @Override public boolean canStart() { return partner != null; }
        @Override public void start() { getNavigation().stop(); }
        @Override public void tick() {
            PlayerEntity p = partner == null ? null : getWorld().getPlayerByUuid(partner);
            if (p == null || !p.isAlive() || squaredDistanceTo(p) > 64) { partner = null; return; }
            getNavigation().stop();
            getLookControl().lookAt(p, 30.0f, 30.0f);
        }
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        dataTracker.startTracking(BEACH, false);
    }

    public boolean isBeach() { return dataTracker.get(BEACH); }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (player instanceof ServerPlayerEntity sp) {
            if (partner != null && !partner.equals(sp.getUuid()) && getWorld().getPlayerByUuid(partner) != null) {
                sp.sendMessage(Text.literal("Ela está conversando com outra pessoa."), true);
            } else {
                partner = sp.getUuid();
                send(sp, "Oi! Quer conversar?");
            }
        }
        return ActionResult.success(getWorld().isClient);
    }

    public void handle(ServerPlayerEntity player, int action) {
        if (!player.getUuid().equals(partner)) return;
        if (action == PraiaMod.CLOSE) {
            partner = null;
        } else if (action == PraiaMod.OUTFIT) {
            dataTracker.set(BEACH, !isBeach());
            send(player, isBeach() ? "Pronta para a praia!" : "De volta à roupa de sempre.");
        } else if (action == PraiaMod.TALK) {
            String key = player.getUuidAsString();
            int points = friendship.getInt(key) + 1;
            friendship.putInt(key, points);
            send(player, LINES[random.nextInt(LINES.length)]);
        }
    }

    private void send(ServerPlayerEntity player, String line) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(getId());
        buf.writeString(line);
        buf.writeVarInt(friendship.getInt(player.getUuidAsString()));
        buf.writeBoolean(isBeach());
        ServerPlayNetworking.send(player, PraiaMod.OPEN, buf);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Beach", isBeach());
        nbt.put("Friendship", friendship.copy());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        dataTracker.set(BEACH, nbt.getBoolean("Beach"));
        friendship.copyFrom(nbt.getCompound("Friendship"));
    }

    @Override
    public boolean cannotDespawn() { return true; }
}
