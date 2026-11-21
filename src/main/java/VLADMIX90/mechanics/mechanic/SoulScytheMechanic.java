package VLADMIX90.mechanics.mechanic;

import VLADMIX90.mechanics.item.MechanicsItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.FluidCollisionMode;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;

import java.util.ArrayList;
import java.util.List;

/** Soul charge is stored on each scythe item, not on its owner. */
public final class SoulScytheMechanic implements Listener {
    private final JavaPlugin plugin;
    private final NamespacedKey soulsKey;
    private final NamespacedKey cooldownKey;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public SoulScytheMechanic(JavaPlugin plugin) {
        this.plugin = plugin;
        soulsKey = new NamespacedKey(plugin, "scythe_souls");
        cooldownKey = new NamespacedKey(plugin, "scythe_cooldown");
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                ItemStack mainHand = player.getInventory().getItemInMainHand();
                ItemStack offHand = player.getInventory().getItemInOffHand();
                if (MechanicsItems.is(mainHand, MechanicsItems.SOUL_SCYTHE)) showCharge(player, souls(mainHand));
                else if (MechanicsItems.is(offHand, MechanicsItems.SOUL_SCYTHE)) showCharge(player, souls(offHand));
            }
        }, 1L, 1L);
    }

    @EventHandler public void onKill(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player == null) return;
        boolean charged = false;
        for (ItemStack item : player.getInventory().getStorageContents()) charged |= addSoul(item);
        charged |= addSoul(player.getInventory().getItemInOffHand());
        if (!charged) return;
        showCharge(player, highestSoulCount(player));
        if (plugin.getConfig().getBoolean("soul-scythe.effects.particles", true)) {
            player.getWorld().spawnParticle(Particle.SCULK_SOUL,
                    player.getEyeLocation().add(player.getLocation().getDirection().multiply(2)), 8, .3, .3, .3, .02);
        }
    }

    @EventHandler public void onUse(PlayerInteractEvent event) {
        if (!event.getAction().isRightClick() || !MechanicsItems.is(event.getItem(), MechanicsItems.SOUL_SCYTHE)) return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        ItemStack scythe = event.getItem();
        int souls = souls(scythe);
        long now = System.currentTimeMillis();
        if (souls <= 0 || player.getPersistentDataContainer().getOrDefault(cooldownKey, PersistentDataType.LONG, 0L) > now) {
            showCharge(player, souls);
            return;
        }
        double range = plugin.getConfig().getDouble("soul-scythe.range", 30);
        RayTraceResult result = player.getWorld().rayTrace(player.getEyeLocation(), player.getEyeLocation().getDirection(), range,
                FluidCollisionMode.NEVER, true, .25, entity -> entity instanceof LivingEntity && entity != player);
        org.bukkit.Location end = result == null ? player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(range)) : result.getHitPosition().toLocation(player.getWorld());
        if (plugin.getConfig().getBoolean("soul-scythe.effects.particles", true)) {
            player.getWorld().spawnParticle(Particle.SCULK_SOUL, end, souls * 10, .4, .4, .4, .03);
            player.getWorld().spawnParticle(Particle.SONIC_BOOM, end, 1);
        }
        if (result != null && result.getHitEntity() instanceof LivingEntity target) {
            target.damage(souls * plugin.getConfig().getDouble("soul-scythe.damage-per-soul", 4), player);
        }
        if (plugin.getConfig().getBoolean("soul-scythe.effects.sound", true)) {
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 1);
        }
        setSouls(scythe, 0);
        player.getPersistentDataContainer().set(cooldownKey, PersistentDataType.LONG,
                now + plugin.getConfig().getLong("soul-scythe.cooldown-ticks", 30) * 50L);
        showCharge(player, 0);
    }

    @EventHandler public void onHeld(PlayerItemHeldEvent event) {
        ItemStack next = event.getPlayer().getInventory().getItem(event.getNewSlot());
        if (MechanicsItems.is(next, MechanicsItems.SOUL_SCYTHE)) showCharge(event.getPlayer(), souls(next));
    }

    private boolean addSoul(ItemStack item) {
        if (!MechanicsItems.is(item, MechanicsItems.SOUL_SCYTHE)) return false;
        int current = souls(item);
        int next = Math.min(maxSouls(), current + 1);
        setSouls(item, next);
        return next > current;
    }

    private int highestSoulCount(Player player) {
        int highest = 0;
        for (ItemStack item : player.getInventory().getStorageContents()) highest = Math.max(highest, souls(item));
        return Math.max(highest, souls(player.getInventory().getItemInOffHand()));
    }

    private int souls(ItemStack item) {
        if (!MechanicsItems.is(item, MechanicsItems.SOUL_SCYTHE)) return 0;
        return Math.min(maxSouls(), item.getItemMeta().getPersistentDataContainer().getOrDefault(soulsKey, PersistentDataType.INTEGER, 0));
    }

    private int maxSouls() { return Math.max(1, plugin.getConfig().getInt("soul-scythe.max-souls", 6)); }

    private void setSouls(ItemStack item, int souls) {
        int storedSouls = Math.max(0, Math.min(maxSouls(), souls));
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(soulsKey, PersistentDataType.INTEGER, storedSouls);
        List<Component> lore = new ArrayList<>();
        for (String line : plugin.getConfig().getStringList("soul-scythe.lore")) lore.add(text(line, storedSouls));
        meta.lore(lore);
        item.setItemMeta(meta);
    }

    private void showCharge(Player player, int souls) { player.sendActionBar(text(plugin.getConfig().getString("soul-scythe.action-bar", "<aqua>Души: <white>{souls}<dark_aqua>/{max-souls}"), souls)); }
    private Component text(String source, int souls) {
        return miniMessage.deserialize((source == null ? "" : source).replace("{souls}", String.valueOf(souls)).replace("{max-souls}", String.valueOf(maxSouls())));
    }
}
