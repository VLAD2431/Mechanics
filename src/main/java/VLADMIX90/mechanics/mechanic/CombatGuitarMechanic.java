package VLADMIX90.mechanics.mechanic;

import VLADMIX90.mechanics.item.MechanicsItems;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public final class CombatGuitarMechanic implements Listener {
    private final JavaPlugin plugin;

    public CombatGuitarMechanic(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if ((event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)
                || !MechanicsItems.is(event.getItem(), MechanicsItems.COMBAT_GUITAR)) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        NamespacedKey cooldownKey = new NamespacedKey(plugin, "combat_guitar_cooldown");
        long now = System.currentTimeMillis();
        if (player.getPersistentDataContainer().getOrDefault(cooldownKey, PersistentDataType.LONG, 0L) > now) return;

        player.getPersistentDataContainer().set(cooldownKey, PersistentDataType.LONG,
                now + plugin.getConfig().getLong("guitar.cooldown-ticks", 14) * 50L);
        List<Integer> waves = plugin.getConfig().getIntegerList("guitar.projectiles.waves");
        if (waves.isEmpty()) waves = List.of(1, 3, 5);
        for (int wave = 0; wave < waves.size(); wave++) scheduleWave(player, wave, Math.max(1, waves.get(wave)));
    }

    private void scheduleWave(Player player, int wave, int count) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;
                player.playSound(player.getLocation(), plugin.getConfig().getString("guitar.sounds.sound", "block.note_block.guitar"),
                        (float) plugin.getConfig().getDouble("guitar.sounds.volume", 1.0), pitch(wave));
                launchWave(player, wave, count);
            }
        }.runTaskLater(plugin, plugin.getConfig().getLong("guitar.projectiles.wave-delay-ticks", 3) * wave);
    }

    private float pitch(int wave) {
        List<Double> pitches = plugin.getConfig().getDoubleList("guitar.sounds.pitches");
        return pitches.isEmpty() ? 1.0f + wave * .08f : pitches.get(Math.min(wave, pitches.size() - 1)).floatValue();
    }

    private void launchWave(Player owner, int wave, int count) {
        Vector direction = owner.getLocation().getDirection().normalize();
        for (int index = 0; index < count; index++) launchNote(owner, direction, index - (count - 1) / 2.0, wave);
    }

    private void launchNote(Player owner, Vector direction, double lane, int wave) {
        double laneSpacing = plugin.getConfig().getDouble("guitar.projectiles.lane-spacing", 1.0);
        Vector sideways = direction.clone().rotateAroundY(Math.PI / 2).multiply(lane * laneSpacing);
        new BukkitRunnable() {
            int age;
            final org.bukkit.Location point = owner.getEyeLocation().add(sideways).subtract(0, .75, 0);

            @Override
            public void run() {
                if (!owner.isOnline() || age++ >= plugin.getConfig().getInt("guitar.projectiles.life-ticks", 25)) {
                    cancel();
                    return;
                }
                point.add(direction.clone().multiply(plugin.getConfig().getDouble("guitar.projectiles.speed", .5)));
                spawnParticle(point, wave);
                for (LivingEntity entity : owner.getWorld().getNearbyLivingEntities(point, .8, .8, .8, e -> e != owner)) {
                    entity.damage(plugin.getConfig().getDouble("guitar.damage", 6), owner);
                    cancel();
                    return;
                }
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    private void spawnParticle(org.bukkit.Location point, int wave) {
        Particle particle;
        try {
            particle = Particle.valueOf(plugin.getConfig().getString("guitar.particles.type", "NOTE").toUpperCase());
        } catch (IllegalArgumentException exception) {
            particle = Particle.NOTE;
        }
        int count = Math.max(1, plugin.getConfig().getInt("guitar.particles.count", 2) + wave);
        double spread = plugin.getConfig().getDouble("guitar.particles.spread", .25);
        point.getWorld().spawnParticle(particle, point, count, spread, spread, spread,
                plugin.getConfig().getDouble("guitar.particles.extra", 1));
    }
}
