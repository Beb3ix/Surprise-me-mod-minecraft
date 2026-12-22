package dev.beb3ix.surpriseme.event.events;

import dev.beb3ix.surpriseme.event.SurpriseEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.List;

public final class RandomEffectEvent implements SurpriseEvent {
    private static final List<MobEffectInstance> EFFECTS = List.of(
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1),
            new MobEffectInstance(MobEffects.STRENGTH, 600, 0),
            new MobEffectInstance(MobEffects.JUMP, 600, 1),
            new MobEffectInstance(MobEffects.REGENERATION, 300, 0),
            new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400, 0),
            new MobEffectInstance(MobEffects.BLINDNESS, 160, 0),
            new MobEffectInstance(MobEffects.GLOWING, 600, 0));

    @Override public String id() { return "random_effect"; }
    @Override public String displayName() { return "Рандомный эффект"; }
    @Override public int weight() { return 25; }

    @Override public void execute(MinecraftServer server, ServerPlayer player) {
        MobEffectInstance effect = EFFECTS.get(player.getRandom().nextInt(EFFECTS.size()));
        player.addEffect(new MobEffectInstance(effect));
        player.sendSystemMessage(Component.literal("§bСюрприз: §fна тебя наложен случайный эффект!"));
    }
}
