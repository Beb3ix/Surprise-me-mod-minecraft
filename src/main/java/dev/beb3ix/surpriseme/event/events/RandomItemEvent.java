package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class RandomItemEvent implements SurpriseEvent {
    @Override public String id() { return "random_item"; }
    @Override public String displayName() { return "Рандомный предмет"; }
    @Override public int weight() { return 25; }

    @Override
    public void execute(MinecraftServer server, ServerPlayer player) {
        // Read the live item registry at execution time. This includes vanilla
        // items and items registered by other installed mods.
        List<Item> availableItems = BuiltInRegistries.ITEM.stream()
                .filter(item -> item != Items.AIR)
                .toList();

        if (availableItems.isEmpty()) {
            player.sendSystemMessage(Component.literal("§c[Surprise Me!] В реестре не найдено предметов."));
            return;
        }

        Item selectedItem = availableItems.get(player.getRandom().nextInt(availableItems.size()));
        ItemStack reward = new ItemStack(selectedItem, 1);
        if (!player.getInventory().add(reward)) player.drop(reward, false);

        player.sendSystemMessage(Component.literal("§a[Surprise Me!] Выпал предмет: ")
                .append(reward.getHoverName()));
    }
}
