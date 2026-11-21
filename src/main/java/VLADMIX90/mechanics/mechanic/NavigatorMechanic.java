package VLADMIX90.mechanics.mechanic;

import VLADMIX90.mechanics.item.MechanicsItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class NavigatorMechanic {
    private static final String DEFAULT_MESSAGE = "<aqua>XYZ: <white>{x} {y} {z}<gray> | <aqua>Чанк: <white>{chunk-x} {chunk-z}";
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();
    private final JavaPlugin plugin;
    private final Set<UUID> displaying = new HashSet<>();

    public NavigatorMechanic(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::update, 0L, 5L);
    }

    private void update() {
        Set<UUID> online = new HashSet<>();
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            UUID id = player.getUniqueId();
            online.add(id);
            PlayerInventory inventory = player.getInventory();
            if (MechanicsItems.is(inventory.getItemInMainHand(), MechanicsItems.NAVIGATOR)
                    || MechanicsItems.is(inventory.getItemInOffHand(), MechanicsItems.NAVIGATOR)) {
                player.sendActionBar(coordinates(player.getLocation()));
                displaying.add(id);
            } else if (displaying.remove(id)) {
                player.sendActionBar(Component.empty());
            }
        }
        displaying.retainAll(online);
    }

    private Component coordinates(Location location) {
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        String message = plugin.getConfig().getString("navigator.action-bar", DEFAULT_MESSAGE)
                .replace("{x}", Integer.toString(x))
                .replace("{y}", Integer.toString(y))
                .replace("{z}", Integer.toString(z))
                .replace("{chunk-x}", Integer.toString(x >> 4))
                .replace("{chunk-z}", Integer.toString(z >> 4));
        return message.contains("<") ? MINI_MESSAGE.deserialize(message) : LEGACY.deserialize(message);
    }
}
