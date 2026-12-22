package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnReason;
import net.minecraft.world.level.Heightmap;

import java.util.List;

public final class RandomMobEvent implements SurpriseEvent {
    private static final List<EntityType<? extends Mob>> MOB_POOL = List.of(
            EntityType.COW, EntityType.PIG, EntityType.SHEEP, EntityType.CHICKEN,
            EntityType.WOLF, EntityType.CAT, EntityType.ZOMBIE, EntityType.SKELETON,
            EntityType.SPIDER, EntityType.CREEPER, EntityType.ENDERMAN
    );

    @Override public String id() { return "random_mob"; }
    @Override public String displayName() { return "Рандомный моб"; }
    @Override public int weight() { return 25; }

    @Override
    public void execute(MinecraftServer server, ServerPlayer player) {
        var world = player.level();
        EntityType<? extends Mob> type = MOB_POOL.get(player.getRandom().nextInt(MOB_POOL.size()));
        BlockPos base = player.blockPosition().offset(
                player.getRandom().nextIntBetweenInclusive(-3, 3), 0,
                player.getRandom().nextIntBetweenInclusive(-3, 3)
        );
        BlockPos spawnPos = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, base);
        Mob mob = type.create(world, SpawnReason.EVENT);
        if (mob != null) {
            mob.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
                    player.getRandom().nextFloat() * 360.0F, 0.0F);
            if (world.addFreshEntity(mob)) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§eСюрприз: §fрядом появился случайный моб!"));
                return;
            }
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§7Не удалось создать моб в этом месте."));
    }
}
