package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public final class RandomMobEvent implements SurpriseEvent {
    private static final List<EntityType<?>> MOB_POOL = List.of(
            EntityType.COW, EntityType.PIG, EntityType.SHEEP, EntityType.CHICKEN,
            EntityType.WOLF, EntityType.CAT, EntityType.ZOMBIE, EntityType.SKELETON,
            EntityType.SPIDER, EntityType.CREEPER, EntityType.ENDERMAN
    );

    @Override public String id() { return "random_mob"; }
    @Override public String displayName() { return "Рандомный моб"; }
    @Override public int weight() { return 25; }

    @Override
    public void execute(MinecraftServer server, ServerPlayerEntity player) {
        var world = player.getServerWorld();
        EntityType<?> type = MOB_POOL.get(player.getRandom().nextInt(MOB_POOL.size()));
        BlockPos pos = player.getBlockPos().add(
                player.getRandom().nextBetween(-3, 3), 0,
                player.getRandom().nextBetween(-3, 3)
        );
        pos = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, pos);
        type.spawn(world, pos, SpawnReason.EVENT);
        player.sendMessage(net.minecraft.text.Text.literal("§eСюрприз: §fрядом появился случайный моб!"), false);
    }
}
