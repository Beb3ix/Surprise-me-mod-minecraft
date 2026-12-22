package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.random.Random;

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
    public void execute(MinecraftServer server, ServerPlayerEntity player) {
        Random random = player.getRandom();
        ItemStack reward = REWARDS.get(random.nextInt(REWARDS.size())).copy();
        if (!player.getInventory().insertStack(reward)) {
            player.dropItem(reward, false);
        }
        player.sendMessage(net.minecraft.text.Text.literal("§aСюрприз: §fты получил случайный предмет!"), false);
    }
}
