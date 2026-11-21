package VLADMIX90.mechanics.mechanic;

import VLADMIX90.mechanics.item.MechanicsItems;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

/** Petrified heart: a one-use death save which can be recharged by holding RMB. */
public final class PetrifiedHeartMechanic implements Listener {
    private final JavaPlugin plugin;
    private final org.bukkit.NamespacedKey chargedKey;
    private final org.bukkit.NamespacedKey chargeKey;
    private final Map<String, Integer> chargingTasks = new HashMap<>();
    private final Map<String, PotionEffect> replacedSlowness = new HashMap<>();

    public PetrifiedHeartMechanic(JavaPlugin plugin) {
        this.plugin = plugin;
        chargedKey = new org.bukkit.NamespacedKey(plugin, "petrified_heart_charged");
        chargeKey = new org.bukkit.NamespacedKey(plugin, "petrified_heart_charge");
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack heart = event.getItem();
        if (!isHeart(heart)) return;

        event.setCancelled(true);
        normalizeExternalHeart(heart);
        if (!isCharged(heart) && event.getHand() != null) {
            event.getPlayer().startUsingItem(event.getHand());
            chargeWhileHeld(event.getPlayer(), event.getHand());
        }
    }

    private void chargeWhileHeld(Player player, EquipmentSlot hand) {
        String chargeId = player.getUniqueId() + ":" + hand;
        if (chargingTasks.containsKey(chargeId)) return;
        int chargeTicks = Math.max(1, plugin.getConfig().getInt("petrified-heart.charge-time", 600));
        int effectAmplifier = Math.max(0, plugin.getConfig().getInt("petrified-heart.slowness-amplifier", 0));
        String playerId = player.getUniqueId().toString();
        PotionEffect previous = player.getPotionEffect(PotionEffectType.SLOWNESS);
        if (previous != null) replacedSlowness.put(playerId, previous);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, chargeTicks + 2, effectAmplifier, false, false, false));
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                ItemStack heart = itemInHand(player, hand);
                if (!player.isOnline() || heart == null || !isHeart(heart) || isCharged(heart)) {
                    finishCharging(player, chargeId);
                    cancel();
                    return;
                }

                int progress = getCharge(heart) + 1;
                if (progress >= chargeTicks) {
                    setCharge(heart, chargeTicks);
                    setCharged(heart, true);
                    MechanicsItems.setModelState(heart, MechanicsItems.PETRIFIED_HEART_ON_MODEL);
                    player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, .7f, 1.6f);
                    player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1, 0), 12, .3, .5, .3, .02);
                    finishCharging(player, chargeId);
                    cancel();
                } else {
                    setCharge(heart, progress);
                }
            }
        };
        task.runTaskTimer(plugin, 1L, 1L);
        chargingTasks.put(chargeId, task.getTaskId());
    }

    private void finishCharging(Player player, String chargeId) {
        Integer taskId = chargingTasks.remove(chargeId);
        if (taskId != null) plugin.getServer().getScheduler().cancelTask(taskId);
        PotionEffect previous = replacedSlowness.remove(player.getUniqueId().toString());
        if (previous != null) player.addPotionEffect(previous);
        else player.removePotionEffect(PotionEffectType.SLOWNESS);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFatalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getFinalDamage() < player.getHealth()) return;
        EquipmentSlot hand = chargedHeartHand(player);
        if (hand == null) return;

        consumeHeart(itemInHand(player, hand));
        event.setCancelled(true);
        player.setHealth(Math.min(player.getAttribute(Attribute.MAX_HEALTH).getValue(), 1.0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 4));
        player.playEffect(org.bukkit.EntityEffect.TOTEM_RESURRECT);
    }

    private EquipmentSlot chargedHeartHand(Player player) {
        if (isCharged(player.getInventory().getItemInMainHand())) return EquipmentSlot.HAND;
        if (isCharged(player.getInventory().getItemInOffHand())) return EquipmentSlot.OFF_HAND;
        return null;
    }

    private ItemStack itemInHand(Player player, EquipmentSlot hand) {
        return hand == EquipmentSlot.HAND ? player.getInventory().getItemInMainHand() : player.getInventory().getItemInOffHand();
    }

    private boolean isCharged(ItemStack item) {
        if (!isHeart(item)) return false;
        Byte value = item.getItemMeta().getPersistentDataContainer().get(chargedKey, PersistentDataType.BYTE);
        return value == null || value == (byte) 1;
    }

    private int getCharge(ItemStack item) {
        Integer value = item.getItemMeta().getPersistentDataContainer().get(chargeKey, PersistentDataType.INTEGER);
        return value == null ? 0 : Math.max(0, value);
    }

    private void setCharge(ItemStack item, int value) {
        item.editMeta(meta -> meta.getPersistentDataContainer().set(chargeKey, PersistentDataType.INTEGER, value));
    }

    private void setCharged(ItemStack item, boolean charged) {
        item.editMeta(meta -> meta.getPersistentDataContainer().set(chargedKey, PersistentDataType.BYTE, (byte) (charged ? 1 : 0)));
    }

    private boolean isHeart(ItemStack item) {
        if (MechanicsItems.is(item, MechanicsItems.PETRIFIED_HEART)) return true;
        if (item == null || (item.getType() != org.bukkit.Material.COMMAND_BLOCK && item.getType() != org.bukkit.Material.TROPICAL_FISH) || !item.hasItemMeta()) return false;
        org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
        if (!new NamespacedKey("minecraft", "wooden_hoe").equals(meta.getItemModel())) return false;
        return meta.hasCustomModelDataComponent() && meta.getCustomModelDataComponent().getStrings().contains(MechanicsItems.PETRIFIED_HEART_ON_MODEL);
    }

    private void normalizeExternalHeart(ItemStack item) {
        if (!MechanicsItems.is(item, MechanicsItems.PETRIFIED_HEART)) {
            item.editMeta(meta -> meta.getPersistentDataContainer().set(new NamespacedKey(plugin, MechanicsItems.PETRIFIED_HEART), PersistentDataType.BYTE, (byte) 1));
        }
    }

    private void consumeHeart(ItemStack item) {
        setCharged(item, false);
        setCharge(item, 0);
        MechanicsItems.setModelState(item, MechanicsItems.PETRIFIED_HEART_OFF_MODEL);
    }
}
