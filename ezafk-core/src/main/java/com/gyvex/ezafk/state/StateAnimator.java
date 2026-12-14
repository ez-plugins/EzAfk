package com.gyvex.ezafk.state;

import com.gyvex.ezafk.bootstrap.Registry;
import com.gyvex.ezafk.compatibility.sound.SoundCompat;
import com.gyvex.ezafk.compatibility.ParticleCompat;
import com.gyvex.ezafk.manager.ParticleManager;
import com.gyvex.ezafk.particle.ParticleSpawner;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

public class StateAnimator {
    public static void playAfkEnableAnimation(Player player) {
        // The particle effect is the player's selected one (or the configured default).
        // With an untouched particles.yml this resolves to "classic", the original animation.
        ParticleManager particles = Registry.get().getParticleManager();
        if (particles != null) {
            particles.resolveEffect(player.getUniqueId(), player::hasPermission)
                    .ifPresent(effect -> ParticleSpawner.play(player, effect));
        }

        SoundCompat.playSound(player, 1.0f, 1.0f, "BLOCK_WOOD_BREAK", "WOOD_BREAK", "DIG_WOOD");
        SoundCompat.playSound(player, 0.5f, 1.5f, "ENTITY_EXPERIENCE_ORB_PICKUP", "ORB_PICKUP", "ENTITY_ORB_PICKUP");
    }

    public static void playAfkDisableAnimation(Player player) {
        Particle smoke = ParticleCompat.getSmoke();

        if (smoke != null) {
            player.getWorld().spawnParticle(smoke, player.getLocation(), 20, 1, 1, 1, 0.1);
        }

        SoundCompat.playSound(player, 1.0f, 1.0f, "BLOCK_GRASS_BREAK", "DIG_GRASS", "STEP_GRASS");
        SoundCompat.playSound(player, 0.5f, 0.5f, "BLOCK_WOOD_HIT", "WOOD_CLICK", "STEP_WOOD");
    }
}
