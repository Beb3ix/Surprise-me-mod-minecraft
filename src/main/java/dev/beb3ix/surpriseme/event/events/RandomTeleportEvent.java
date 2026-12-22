package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public final class RandomTeleportEvent implements SurpriseEvent {
    @Override public String id() { return "random_teleport"; }
    @Override public String displayName() { return "Телепортация в случайное место"; }
    @Override public int weight() { return 8; }

    @Override
    public void execute(MinecraftServer server, ServerPlayerEntity player) {
        var world = player.getServerWorld();
        var random = player.getRandom();
        BlockPos origin = player.getBlockPos();
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = origin.getX() + random.nextBetween(-96, 96);
            int z = origin.getZ() + random.nextBetween(-96, 96);
            BlockPos surface = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, new BlockPos(x, 0, z));
            if (world.getBlockState(surface).getCollisionShape(world, surface).isEmpty()) continue;
            if (!world.getBlockState(surface.up()).getCollisionShape(world, surface.up()).isEmpty()) continue;
            if (!world.getBlockState(surface.up(2)).getCollisionShape(world, surface.up(2)).isEmpty()) continue;
            player.teleport(world, surface.getX() + 0.5, surface.getY() + 1.0,
                    surface.getZ() + 0.5, player.getYaw(), player.getPitch());
            player.sendMessage(net.minecraft.text.Text.literal("§dСюрприз: §fтебя телепортировало в случайное место!"), false);
            return;
        }
        player.sendMessage(net.minecraft.text.Text.literal("§7Сюрприз не сработал: безопасное место не найдено."), false);
    }
}
