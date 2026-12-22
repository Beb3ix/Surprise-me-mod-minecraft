package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;

public final class RandomEffectEvent implements SurpriseEvent {
    private static final List<StatusEffectInstance> EFFECTS = List.of(
            new StatusEffectInstance(StatusEffects.SPEED, 20 * 30, 1),
            new StatusEffectInstance(StatusEffects.STRENGTH, 20 * 30, 0),
            new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 30, 1),
            new StatusEffectInstance(StatusEffects.REGENERATION, 20 * 15, 0),
            new StatusEffectInstance(StatusEffects.SLOWNESS, 20 * 20, 0),
            new StatusEffectInstance(StatusEffects.BLINDNESS, 20 * 8, 0),
            new StatusEffectInstance(StatusEffects.GLOWING, 20 * 30, 0)
    );

    @Override public String id() { return "random_effect"; }
    @Override public String displayName() { return "Рандомный эффект"; }
    @Override public int weight() { return 25; }

    @Override
    public void execute(MinecraftServer server, ServerPlayerEntity player) {
        StatusEffectInstance effect = EFFECTS.get(player.getRandom().nextInt(EFFECTS.size()));
        player.addStatusEffect(new StatusEffectInstance(effect));
        player.sendMessage(net.minecraft.text.Text.literal("§bСюрприз: §fна тебя наложен случайный эффект!"), false);
    }
}
