package VLADMIX90.mechanics.mechanic;

import VLADMIX90.mechanics.item.MechanicsItems;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.Interaction;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class CountHeadMechanic implements Listener {
    private final JavaPlugin plugin;
    private final NamespacedKey placedKey;
    private final NamespacedKey interactionKey;
    public CountHeadMechanic(JavaPlugin plugin) {
        this.plugin = plugin;
        placedKey = new NamespacedKey(plugin, "count_head_display");
        interactionKey = new NamespacedKey(plugin, "count_head_interaction");
    }

    @EventHandler public void place(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || !MechanicsItems.is(event.getItem(), MechanicsItems.COUNT_HEAD)) return;
        event.setCancelled(true);
        if (event.getClickedBlock() == null) return;
        org.bukkit.Location location = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation().add(.5, 0, .5);
        if (!location.getBlock().isPassable()) return;
        ItemDisplay display = location.getWorld().spawn(location.clone().add(0, .375, 0), ItemDisplay.class);
        display.getPersistentDataContainer().set(placedKey, PersistentDataType.BYTE, (byte) 1);
        display.setItemStack(event.getItem().clone());
        display.setBrightness(new org.bukkit.entity.Display.Brightness(15, 15));
        display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
        display.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(.75f, .75f, .75f), new Quaternionf()));
        display.setRotation(event.getPlayer().getLocation().getYaw(), 0);
        Interaction interaction = location.getWorld().spawn(location, Interaction.class);
        interaction.setInteractionWidth(.75f);
        interaction.setInteractionHeight(.75f);
        interaction.getPersistentDataContainer().set(interactionKey, PersistentDataType.BYTE, (byte) 1);
        location.getBlock().setType(Material.LIGHT, false);
        if (event.getPlayer().getGameMode() != org.bukkit.GameMode.CREATIVE) {
            ItemStack held = event.getHand() == EquipmentSlot.HAND ? event.getPlayer().getInventory().getItemInMainHand() : event.getPlayer().getInventory().getItemInOffHand();
            held.setAmount(held.getAmount() - 1);
        }
        location.getWorld().playSound(location, Sound.BLOCK_STONE_PLACE, 1, 1);
    }
    @EventHandler public void breakHead(EntityDamageByEntityEvent event) {
        Entity entity = event.getEntity();
        if (!(event.getDamager() instanceof Player player)) return;
        if (entity instanceof Interaction interaction && interaction.getPersistentDataContainer().has(interactionKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            ItemDisplay display = findDisplay(interaction);
            if (display != null) removeHead(display, player);
        } else if (entity instanceof ItemDisplay display && display.getPersistentDataContainer().has(placedKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            removeHead(display, player);
        }
    }

    @EventHandler public void takeHeadEntity(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Interaction interaction)
                || !interaction.getPersistentDataContainer().has(interactionKey, PersistentDataType.BYTE)) return;
        event.setCancelled(true);
        ItemDisplay display = findDisplay(interaction);
        if (display != null) removeHead(display, event.getPlayer());
    }

    private ItemDisplay findDisplay(Interaction interaction) {
        return interaction.getWorld().getNearbyEntities(interaction.getLocation(), .5, 1, .5).stream()
                .filter(e -> e instanceof ItemDisplay d && d.getPersistentDataContainer().has(placedKey, PersistentDataType.BYTE)
                        && sameHeadPosition(d.getLocation(), interaction.getLocation()))
                .map(e -> (ItemDisplay) e).findFirst().orElse(null);
    }

    private boolean sameHeadPosition(org.bukkit.Location display, org.bukkit.Location interaction) {
        return Math.abs(display.getX() - interaction.getX()) < .1
                && Math.abs(display.getZ() - interaction.getZ()) < .1
                && Math.abs(display.getY() - interaction.getY()) < .5;
    }

    private void removeHead(ItemDisplay display, Player player) {
        org.bukkit.Location location = display.getLocation();
        location.getWorld().getNearbyEntities(location, 1, 1, 1).stream()
                .filter(e -> e instanceof Interaction i && i.getPersistentDataContainer().has(interactionKey, PersistentDataType.BYTE)
                        && sameHeadPosition(location, i.getLocation()))
                .forEach(Entity::remove);
        if (location.getBlock().getType() == Material.LIGHT) location.getBlock().setType(Material.AIR, false);
        ItemStack head = MechanicsItems.create(MechanicsItems.COUNT_HEAD);
        if (player.getInventory().firstEmpty() >= 0) player.getInventory().addItem(head);
        else location.getWorld().dropItemNaturally(location, head);
        location.getWorld().spawnParticle(Particle.ITEM, location, 15, .25, .35, .25, new ItemStack(Material.PUMPKIN));
        location.getWorld().playSound(location, Sound.BLOCK_STONE_BREAK, 1, 1);
        display.remove();
    }
}
