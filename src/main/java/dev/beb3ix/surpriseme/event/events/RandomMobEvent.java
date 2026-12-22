package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

public final class RandomMobEvent implements SurpriseEvent {
    private static final List<String> MOB_IDS = List.of(
            "cow", "pig", "sheep", "chicken", "wolf", "cat",
            "zombie", "skeleton", "spider", "creeper", "enderman");

    @Override public String id() { return "random_mob"; }
    @Override public String displayName() { return "Рандомный моб"; }
    @Override public int weight() { return 25; }

    @Override public void execute(MinecraftServer server, ServerPlayer player) {
        ServerLevel world = player.level();
        var random = player.getRandom();
        String mobId = MOB_IDS.get(random.nextInt(MOB_IDS.size()));
        var typeReference = BuiltInRegistries.ENTITY_TYPE.get(Identifier.withDefaultNamespace(mobId));
        if (typeReference.isEmpty()) {
            player.sendSystemMessage(Component.literal("§7Не удалось найти тип случайного моба."));
            return;
        }
        EntityType<?> type = typeReference.get().value();
        BlockPos base = player.blockPosition().offset(random.nextIntBetweenInclusive(-3, 3), 0,
                random.nextIntBetweenInclusive(-3, 3));
        BlockPos spawnPos = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, base);
        Entity entity = type.create(world, EntitySpawnReason.EVENT);
        if (entity instanceof Mob mob) {
            mob.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
            mob.setYRot(random.nextFloat() * 360.0F);
            if (world.addFreshEntity(mob)) {
                player.sendSystemMessage(Component.literal("§eСюрприз: §fрядом появился случайный моб!"));
                return;
            }
        }
        player.sendSystemMessage(Component.literal("§7Не удалось создать моб в этом месте."));
    }
}
