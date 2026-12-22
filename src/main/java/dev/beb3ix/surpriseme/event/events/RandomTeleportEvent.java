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
        ServerLevel world = player.level();
        var random = player.getRandom();
        BlockPos origin = player.blockPosition();

        // Search around the player's current dimension. In the Nether, the
        // heightmap can point at lava or exposed terrain, so validate the
        // support block and both blocks of player clearance before teleporting.
        for (int attempt = 0; attempt < 48; attempt++) {
            int x = origin.getX() + random.nextIntBetweenInclusive(-96, 96);
            int z = origin.getZ() + random.nextIntBetweenInclusive(-96, 96);
            BlockPos feetPos = world.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            BlockPos floorPos = feetPos.below();
            BlockPos headPos = feetPos.above();

            BlockState floor = world.getBlockState(floorPos);
            if (floor.getCollisionShape(world, floorPos).isEmpty()) continue;
            if (!world.getFluidState(floorPos).isEmpty()) continue;
            if (!world.getFluidState(feetPos).isEmpty()
                    || !world.getFluidState(headPos).isEmpty()) continue;
            if (!world.getBlockState(feetPos).getCollisionShape(world, feetPos).isEmpty()) continue;
            if (!world.getBlockState(headPos).getCollisionShape(world, headPos).isEmpty()) continue;

            player.teleportTo(world, feetPos.getX() + 0.5, feetPos.getY(), feetPos.getZ() + 0.5,
                    Set.of(), player.getYRot(), player.getXRot(), true);
            player.sendSystemMessage(Component.literal("§dСюрприз: §fты телепортирован в безопасное место!"));
            return;
        }

        player.sendSystemMessage(Component.literal("§7Сюрприз не сработал: безопасное место не найдено."));
    }
}
