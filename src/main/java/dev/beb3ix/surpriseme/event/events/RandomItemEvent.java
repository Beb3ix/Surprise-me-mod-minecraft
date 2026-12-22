package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class RandomItemEvent implements SurpriseEvent {
    private static final List<ItemStack> REWARDS = List.of(
            new ItemStack(Items.DIAMOND, 1),
            new ItemStack(Items.EMERALD, 3),
            new ItemStack(Items.GOLDEN_APPLE, 1),
            new ItemStack(Items.IRON_INGOT, 8),
            new ItemStack(Items.COOKED_BEEF, 16),
            new ItemStack(Items.ENDER_PEARL, 2),
            new ItemStack(Items.EXPERIENCE_BOTTLE, 8),
            new ItemStack(Items.TNT, 2)
    );

    @Override public String id() { return "random_item"; }
    @Override public String displayName() { return "Рандомный предмет"; }
    @Override public int weight() { return 25; }

    @Override
    public void execute(MinecraftServer server, ServerPlayer player) {
        ItemStack reward = REWARDS.get(player.getRandom().nextInt(REWARDS.size())).copy();
        if (!player.getInventory().add(reward)) player.drop(reward, false);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aСюрприз: §fты получил случайный предмет!"));
    }
}
