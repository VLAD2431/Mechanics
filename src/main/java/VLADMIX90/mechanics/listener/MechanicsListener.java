package VLADMIX90.mechanics.listener;

import VLADMIX90.mechanics.item.MechanicsItems;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Implements a small, safe subset of the vanilla debug stick. */
public final class MechanicsListener implements Listener {
    private static final String PROPERTY_KEY = "wrench_property";
    private final JavaPlugin plugin;
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();
    private final Map<UUID, Long> wrenchClicks = new ConcurrentHashMap<>();

    public MechanicsListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (!MechanicsItems.is(item, MechanicsItems.WRENCH)
                && !MechanicsItems.is(item, MechanicsItems.GRASS)) {
            toggleSpecialBlock(event);
            return;
        }

        if (MechanicsItems.is(item, MechanicsItems.WRENCH)) {
            if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.LEFT_CLICK_BLOCK) return;
            event.setCancelled(true);
            if (event.getAction() == Action.LEFT_CLICK_BLOCK && !singleWrenchClick(event.getPlayer())) return;
            Block block = event.getClickedBlock();
            if (block == null) return;
            boolean changed;
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                changed = selectProperty(item, block, event.getPlayer().isSneaking());
                if (changed) showSelectedProperty(event.getPlayer(), item, block);
            } else {
                changed = changeProperty(block, item, event.getPlayer().isSneaking());
                if (changed) showChangedProperty(event.getPlayer(), item, block);
            }
            if (changed) {
                block.getWorld().playSound(block.getLocation(), org.bukkit.Sound.BLOCK_COPPER_BULB_TURN_ON, .8f, 1.2f);
                damage(event.getPlayer(), event.getHand(), item);
            } else event.getPlayer().playSound(event.getPlayer().getLocation(), org.bukkit.Sound.BLOCK_BAMBOO_WOOD_BUTTON_CLICK_OFF, 1, .7f);
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        event.setCancelled(true);
        Block target = event.getClickedBlock();
        if (target != null && applyGrass(target, event.getPlayer().isSneaking())) {
            target.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, target.getLocation().add(.5, .5, .5), 20, .3, .3, .3);
            target.getWorld().playSound(target.getLocation(), org.bukkit.Sound.ITEM_BONE_MEAL_USE, 1, .9f);
            damage(event.getPlayer(), event.getHand(), item);
        }
    }

    private void toggleSpecialBlock(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) return;
        Block block = event.getClickedBlock();
        BlockData data = block.getBlockData().clone();
        if (block.getType() == Material.IRON_TRAPDOOR && data instanceof org.bukkit.block.data.type.TrapDoor trapDoor) {
            event.setCancelled(true);
            trapDoor.setOpen(!trapDoor.isOpen());
            block.setBlockData(data, true);
        } else if (data instanceof org.bukkit.block.data.type.Gate gate) {
            event.setCancelled(true);
            gate.setOpen(!gate.isOpen());
            block.setBlockData(data, true);
        }
    }

    private boolean selectProperty(ItemStack wrench, Block block, boolean backwards) {
        List<String> properties = editableProperties(block.getBlockData());
        if (properties.isEmpty()) return false;
        String selected = wrench.getItemMeta().getPersistentDataContainer().get(propertyKey(), PersistentDataType.STRING);
        int index = properties.indexOf(selected);
        index = backwards ? index - 1 : index + 1;
        index = Math.floorMod(index, properties.size());
        String nextProperty = properties.get(index);
        wrench.editMeta(meta -> meta.getPersistentDataContainer().set(propertyKey(), PersistentDataType.STRING, nextProperty));
        return true;
    }

    private boolean changeProperty(Block block, ItemStack wrench, boolean backwards) {
        BlockData original = block.getBlockData();
        Map<String, String> values = properties(original);
        List<String> editable = editableProperties(original);
        if (editable.isEmpty()) return false;
        String property = wrench.getItemMeta().getPersistentDataContainer().get(propertyKey(), PersistentDataType.STRING);
        if (!editable.contains(property)) property = editable.get(0);
        List<String> options = validOptions(original, values, property);
        if (options.size() < 2) return false;
        int next = options.indexOf(values.get(property));
        next = Math.floorMod(next + (backwards ? -1 : 1), options.size());
        values.put(property, options.get(next));
        try {
            block.setBlockData(plugin.getServer().createBlockData(serialise(original, values)), false);
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private void showSelectedProperty(Player player, ItemStack wrench, Block block) {
        String property = selectedProperty(wrench, block);
        if (property == null) return;
        String message = plugin.getConfig().getString("wrench.action-bar.property-selected",
                "<yellow>Свойство: <white>{property}");
        player.sendActionBar(text(message.replace("{property}", WrenchTranslations.property(property))
                .replace("{value}", WrenchTranslations.value(properties(block.getBlockData()).getOrDefault(property, "")))));
    }

    private void showChangedProperty(Player player, ItemStack wrench, Block block) {
        String property = selectedProperty(wrench, block);
        if (property == null) return;
        String value = properties(block.getBlockData()).getOrDefault(property, "");
        String message = plugin.getConfig().getString("wrench.action-bar.property-changed",
                "<yellow>{property}: <white>{value}");
        player.sendActionBar(text(message.replace("{property}", WrenchTranslations.property(property))
                .replace("{value}", WrenchTranslations.value(value))));
    }

    private String selectedProperty(ItemStack wrench, Block block) {
        String selected = wrench.getItemMeta().getPersistentDataContainer()
                .get(propertyKey(), PersistentDataType.STRING);
        return editableProperties(block.getBlockData()).contains(selected)
                ? selected : editableProperties(block.getBlockData()).stream().findFirst().orElse(null);
    }

    private Component text(String value) {
        return value != null && value.contains("<")
                ? MINI_MESSAGE.deserialize(value) : LEGACY.deserialize(value == null ? "" : value);
    }

    private List<String> editableProperties(BlockData data) {
        if (data.getMaterial() == Material.NETHER_PORTAL
                || data.getMaterial() == Material.CHEST
                || data.getMaterial() == Material.TRAPPED_CHEST) return List.of();
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, String> entry : properties(data).entrySet()) {
            if ((isEditableProperty(entry.getKey()) || isConnectionProperty(data, entry.getKey()))
                    && validOptions(data, properties(data), entry.getKey()).size() > 1) result.add(entry.getKey());
        }
        return result;
    }

    private boolean isConnectionProperty(BlockData data, String property) {
        return data instanceof org.bukkit.block.data.MultipleFacing
                && data.getMaterial() != Material.REDSTONE_WIRE
                && List.of("north", "east", "south", "west", "up").contains(property);
    }

    private boolean isEditableProperty(String property) {
        return switch (property) {
            case "facing", "rotation", "axis", "half", "shape", "type", "hinge",
                    "face", "attachment", "open", "signal_fire", "hanging", "eye", "has_book",
                    "has_bottle_0", "has_bottle_1", "has_bottle_2" -> true;
            default -> false;
        };
    }

    /** Keep only values accepted by this exact block type (stairs, for example, cannot face up). */
    private List<String> validOptions(BlockData original, Map<String, String> values, String property) {
        List<String> result = new ArrayList<>();
        for (String option : options(property, values.get(property))) {
            Map<String, String> candidate = new LinkedHashMap<>(values);
            candidate.put(property, option);
            try {
                plugin.getServer().createBlockData(serialise(original, candidate));
                result.add(option);
            } catch (IllegalArgumentException ignored) {
                // This property value does not exist for the current material.
            }
        }
        return result;
    }

    private String serialise(BlockData original, Map<String, String> values) {
        String data = original.getAsString(false);
        int start = data.indexOf('[');
        StringBuilder serialised = new StringBuilder(start < 0 ? data : data.substring(0, start)).append('[');
        boolean first = true;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (!first) serialised.append(',');
            serialised.append(entry.getKey()).append('=').append(entry.getValue());
            first = false;
        }
        return serialised.append(']').toString();
    }

    private Map<String, String> properties(BlockData data) {
        Map<String, String> result = new LinkedHashMap<>();
        String serialised = data.getAsString(false);
        int start = serialised.indexOf('['), end = serialised.lastIndexOf(']');
        if (start < 0 || end <= start) return result;
        for (String part : serialised.substring(start + 1, end).split(",")) {
            String[] pair = part.split("=", 2);
            if (pair.length == 2) result.put(pair[0], pair[1]);
        }
        return result;
    }

    private List<String> options(String property, String current) {
        return switch (property) {
            case "facing" -> List.of("north", "east", "south", "west", "up", "down");
            case "rotation" -> List.of("north", "north_north_east", "north_east", "east_north_east", "east", "east_south_east", "south_east", "south_south_east", "south", "south_south_west", "south_west", "west_south_west", "west", "west_north_west", "north_west", "north_north_west");
            case "axis" -> List.of("x", "y", "z");
            case "half" -> List.of("top", "bottom");
            case "shape" -> List.of("straight", "inner_left", "inner_right", "outer_left", "outer_right");
            case "type" -> List.of("top", "bottom");
            case "signal_fire" -> List.of("false", "true");
            case "hinge" -> List.of("left", "right");
            case "face" -> List.of("floor", "wall", "ceiling");
            case "attachment" -> List.of("floor", "ceiling", "single_wall", "double_wall");
            case "open", "hanging", "eye", "has_book", "has_bottle_0", "has_bottle_1", "has_bottle_2" -> List.of("false", "true");
            case "north", "east", "south", "west" -> List.of("false", "true", "none", "low", "tall");
            case "up" -> List.of("false", "true");
            default -> List.of(current);
        };
    }

    private boolean singleWrenchClick(Player player) {
        long now = System.currentTimeMillis();
        long cooldown = Math.max(1, plugin.getConfig().getLong("wrench.left-click-cooldown-ms", 150));
        Long previous = wrenchClicks.put(player.getUniqueId(), now);
        return previous == null || now - previous >= cooldown;
    }

    private boolean applyGrass(Block block, boolean sneaking) {
        Material target = switch (block.getType()) {
            case DIRT -> Material.GRASS_BLOCK;
            case COARSE_DIRT -> Material.PODZOL;
            case ROOTED_DIRT -> Material.MYCELIUM;
            case NETHERRACK -> sneaking ? Material.WARPED_NYLIUM : Material.CRIMSON_NYLIUM;
            default -> null;
        };
        if (target == null) return false;
        block.setType(target, false);
        return true;
    }

    private org.bukkit.NamespacedKey propertyKey() { return new org.bukkit.NamespacedKey(plugin, PROPERTY_KEY); }

    private void damage(Player player, EquipmentSlot hand, ItemStack stack) {
        if (hand == null || player.getGameMode() == org.bukkit.GameMode.CREATIVE || stack.getType().getMaxDurability() <= 0) return;
        ItemStack held = hand == EquipmentSlot.HAND ? player.getInventory().getItemInMainHand() : player.getInventory().getItemInOffHand();
        ItemStack copy = held.clone();
        if (copy.getItemMeta() instanceof org.bukkit.inventory.meta.Damageable damageable) {
            int amount = damageable.getDamage() + 1;
            if (amount >= damageable.getMaxDamage()) held.setAmount(0);
            else {
                org.bukkit.inventory.meta.ItemMeta meta = copy.getItemMeta();
                ((org.bukkit.inventory.meta.Damageable) meta).setDamage(amount);
                copy.setItemMeta(meta);
                if (hand == EquipmentSlot.HAND) player.getInventory().setItemInMainHand(copy); else player.getInventory().setItemInOffHand(copy);
            }
        }
    }
}
