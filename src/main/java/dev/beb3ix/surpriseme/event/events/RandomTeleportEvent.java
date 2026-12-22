package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Set;

public final class RandomTeleportEvent implements SurpriseEvent {
    @Override public String id() { return "random_teleport"; }
    @Override public String displayName() { return "Телепортация в случайное место"; }
    @Override public int weight() { return 8; }

    @Override public void execute(MinecraftServer server, ServerPlayer player) {
        ServerLevel world = player.serverLevel();
        var random = player.getRandom();
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = origin.getX() + random.nextIntBetweenInclusive(-96, 96);
            int z = origin.getZ() + random.nextIntBetweenInclusive(-96, 96);
            BlockPos surface = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z));
            BlockPos floorPos = surface.below();
            BlockState floor = world.getBlockState(floorPos);
            if (floor.getCollisionShape(world, floorPos).isEmpty()) continue;
            if (!world.getBlockState(surface).getCollisionShape(world, surface).isEmpty()) continue;
            if (!world.getBlockState(surface.above()).getCollisionShape(world, surface.above()).isEmpty()) continue;
            player.teleportTo(world, surface.getX() + 0.5, surface.getY(), surface.getZ() + 0.5,
                    Set.of(), player.getYRot(), player.getXRot(), true);
            player.sendSystemMessage(Component.literal("§dСюрприз: §fтебя телепортировало в случайное место!"));
            return;
        }
        player.sendSystemMessage(Component.literal("§7Сюрприз не сработал: безопасное место не найдено."));
    }
}
