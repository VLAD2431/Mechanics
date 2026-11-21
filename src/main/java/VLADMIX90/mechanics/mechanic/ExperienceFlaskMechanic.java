package VLADMIX90.mechanics.mechanic;

import VLADMIX90.mechanics.item.MechanicsItems;
import org.bukkit.Material;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ExperienceFlaskMechanic implements Listener {
    private final NamespacedKey levelsKey;
    private final NamespacedKey pointsKey;
    private final JavaPlugin plugin;

    public ExperienceFlaskMechanic(JavaPlugin plugin) {
        this.plugin = plugin;
        levelsKey = new NamespacedKey(plugin, "flask_levels");
        pointsKey = new NamespacedKey(plugin, "flask_points");
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() == null || (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)) return;
        ItemStack item = event.getItem();
        if (!MechanicsItems.is(item, MechanicsItems.FLASK)) return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        int levels = item.getItemMeta().getPersistentDataContainer().getOrDefault(levelsKey, PersistentDataType.INTEGER, -1);
        if (levels >= 0) {
            int points = item.getItemMeta().getPersistentDataContainer().getOrDefault(pointsKey, PersistentDataType.INTEGER, 0);
            if (event.getHand() == EquipmentSlot.HAND) player.getInventory().setItemInMainHand(null);
            else player.getInventory().setItemInOffHand(null);
            Snowball projectile = player.launchProjectile(Snowball.class);
            projectile.setItem(new ItemStack(Material.EXPERIENCE_BOTTLE));
            projectile.getPersistentDataContainer().set(new NamespacedKey(levelsKey.getNamespace(), "projectile_flask"), PersistentDataType.STRING, levels + ":" + points);
            player.getWorld().playSound(player.getLocation(), org.bukkit.Sound.ENTITY_SPLASH_POTION_THROW, 1, .8f);
            return;
        }
        int total = totalExperience(player);
        if (total <= 0) return;
        int currentLevel = player.getLevel();
        int currentPoints = player.getExpToLevel() == 0 ? 0 : Math.round(player.getExp() * player.getExpToLevel());
        ItemStack filled = item.clone();
        ItemMeta meta = filled.getItemMeta();
        meta.getPersistentDataContainer().set(levelsKey, PersistentDataType.INTEGER, currentLevel);
        meta.getPersistentDataContainer().set(pointsKey, PersistentDataType.INTEGER, currentPoints);
        setModel(meta, modelForExperience(total));
        Component flaskName = MechanicsItems.name(MechanicsItems.FLASK);
        meta.displayName(flaskName.append(Component.text(" "))
                .append(Component.text("("))
                .append(Component.text(currentLevel + " ур. / " + currentPoints + " опыта"))
                .append(Component.text(")")));
        List<Component> lore = new ArrayList<>(MechanicsItems.lore(MechanicsItems.FLASK));
        lore.add(Component.text("Опыт: " + currentPoints));
        lore.add(Component.text("ПКМ — бросить"));
        meta.lore(lore);
        meta.removeEnchantments();
        meta.setEnchantmentGlintOverride(false);
        filled.setItemMeta(meta);
        if (event.getHand() == EquipmentSlot.HAND) player.getInventory().setItemInMainHand(filled);
        else player.getInventory().setItemInOffHand(filled);
        player.setLevel(0);
        player.setExp(0);
        player.setTotalExperience(0);
        player.playSound(player.getLocation(), org.bukkit.Sound.ITEM_BUCKET_FILL, 1, 1.5f);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball projectile)) return;
        String payload = projectile.getPersistentDataContainer().get(new NamespacedKey(levelsKey.getNamespace(), "projectile_flask"), PersistentDataType.STRING);
        if (payload == null) return;
        String[] parts = payload.split(":");
        int levels = Integer.parseInt(parts[0]);
        int points = Integer.parseInt(parts[1]);
        int value = levels < 17 ? levels * levels + 6 * levels :
                levels < 32 ? Math.round(2.5f * levels * levels - 40.5f * levels + 360) :
                        Math.round(4.5f * levels * levels - 162.5f * levels + 2220);
        value = Math.min(32767, value + points);
        int remaining = value;
        while (remaining > 0) {
            int orb = Math.min(remaining, 2477);
            ExperienceOrb spawned = projectile.getWorld().spawn(projectile.getLocation(), ExperienceOrb.class);
            spawned.setExperience(orb);
            remaining -= orb;
        }
        projectile.getWorld().playSound(projectile.getLocation(), org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP, .8f, 1);
    }

    private int totalExperience(Player player) {
        int level = player.getLevel();
        int base = level <= 16 ? level * level + 6 * level : level <= 31 ? (int)(2.5 * level * level - 40.5 * level + 360) :
                (int)(4.5 * level * level - 162.5 * level + 2220);
        return base + Math.round(player.getExp() * player.getExpToLevel());
    }

    /** Selects the last configured model whose threshold is not above the flask's XP. */
    private String modelForExperience(int experience) {
        String selected = plugin.getConfig().getString("items.experience_flask.custom-model-data");
        for (Map<?, ?> entry : plugin.getConfig().getMapList("items.experience_flask.filled-models")) {
            Object threshold = entry.get("min-experience");
            Object model = entry.get("custom-model-data");
            if (threshold instanceof Number number && model != null && number.intValue() <= experience) {
                selected = model.toString();
            }
        }
        return selected;
    }

    private void setModel(ItemMeta meta, String value) {
        if (value == null || value.isBlank()) return;
        NamespacedKey model = NamespacedKey.fromString(value);
        if (model != null) meta.setItemModel(model);
        else plugin.getLogger().warning("Invalid experience flask model: " + value);
    }
}
