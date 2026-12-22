package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.List;

public final class RandomEffectEvent implements SurpriseEvent {
    private static final List<MobEffectInstance> EFFECTS = List.of(
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 30, 1),
            new MobEffectInstance(MobEffects.STRENGTH, 20 * 30, 0),
            new MobEffectInstance(MobEffects.JUMP, 20 * 30, 1),
            new MobEffectInstance(MobEffects.REGENERATION, 20 * 15, 0),
            new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 20, 0),
            new MobEffectInstance(MobEffects.BLINDNESS, 20 * 8, 0),
            new MobEffectInstance(MobEffects.GLOWING, 20 * 30, 0)
    );

    @Override public String id() { return "random_effect"; }
    @Override public String displayName() { return "Рандомный эффект"; }
    @Override public int weight() { return 25; }

    @Override
    public void execute(MinecraftServer server, ServerPlayer player) {
        MobEffectInstance effect = EFFECTS.get(player.getRandom().nextInt(EFFECTS.size()));
        player.addEffect(new MobEffectInstance(effect));
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§bСюрприз: §fна тебя наложен случайный эффект!"));
    }
}
