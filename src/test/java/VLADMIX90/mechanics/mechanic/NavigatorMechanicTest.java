package VLADMIX90.mechanics.mechanic;

import VLADMIX90.mechanics.item.MechanicsItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NavigatorMechanicTest {
    private JavaPlugin plugin;
    private YamlConfiguration config;
    private Player player;
    private PlayerInventory inventory;
    private ItemStack navigator;
    private List<Player> online;
    private BukkitScheduler scheduler;

    @BeforeEach
    void setup() {
        plugin = mock(JavaPlugin.class);
        Server server = mock(Server.class);
        scheduler = mock(BukkitScheduler.class);
        player = mock(Player.class);
        inventory = mock(PlayerInventory.class);
        navigator = mock(ItemStack.class);
        online = new ArrayList<>(List.of(player));
        config = YamlConfiguration.loadConfiguration(new InputStreamReader(
                getClass().getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
        when(plugin.getConfig()).thenReturn(config);
        when(plugin.getServer()).thenReturn(server);
        when(server.getScheduler()).thenReturn(scheduler);
        doAnswer(call -> online).when(server).getOnlinePlayers();
        when(player.getInventory()).thenReturn(inventory);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getLocation()).thenReturn(new Location(null, 123.9, 64.2, -455.1));
    }

    private Runnable start() throws Exception {
        Class<?> type = Class.forName("VLADMIX90.mechanics.mechanic.NavigatorMechanic");
        type.getConstructor(JavaPlugin.class).newInstance(plugin);
        ArgumentCaptor<Runnable> task = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).runTaskTimer(eq(plugin), task.capture(), eq(0L), eq(5L));
        return task.getValue();
    }

    private MockedStatic<MechanicsItems> identifyNavigator() {
        MockedStatic<MechanicsItems> items = mockStatic(MechanicsItems.class);
        items.when(() -> MechanicsItems.is(navigator, "navigator")).thenReturn(true);
        return items;
    }

    private List<String> messages(int count) {
        ArgumentCaptor<Component> message = ArgumentCaptor.forClass(Component.class);
        verify(player, times(count)).sendActionBar(message.capture());
        return message.getAllValues().stream().map(PlainTextComponentSerializer.plainText()::serialize).toList();
    }

    @Test
    void mainHandShowsBlockAndChunkCoordinates() throws Exception {
        try (var items = identifyNavigator()) {
            when(inventory.getItemInMainHand()).thenReturn(navigator);
            start().run();
            assertEquals(List.of("Координаты: [123, 64, -456] | Чанк: [7, -29]"), messages(1));
        }
    }

    @Test
    void offhandShowsCoordinates() throws Exception {
        try (var items = identifyNavigator()) {
            when(inventory.getItemInOffHand()).thenReturn(navigator);
            start().run();
            assertEquals(List.of("Координаты: [123, 64, -456] | Чанк: [7, -29]"), messages(1));
        }
    }

    @Test
    void bothHandsSendOnlyOneMessageAndStationaryPlayerKeepsReceivingUpdates() throws Exception {
        try (var items = identifyNavigator()) {
            when(inventory.getItemInMainHand()).thenReturn(navigator);
            when(inventory.getItemInOffHand()).thenReturn(navigator);
            Runnable task = start();
            task.run();
            task.run();
            assertEquals(2, messages(2).size());
        }
    }

    @Test
    void ordinaryItemsDoNotActivateOrClearActionBar() throws Exception {
        try (var items = identifyNavigator()) {
            when(inventory.getItemInMainHand()).thenReturn(mock(ItemStack.class));
            Runnable task = start();
            task.run();
            task.run();
            verify(player, never()).sendActionBar(any(Component.class));
        }
    }

    @Test
    void puttingAwayClearsOnceAndStopsSending() throws Exception {
        try (var items = identifyNavigator()) {
            when(inventory.getItemInMainHand()).thenReturn(navigator);
            Runnable task = start();
            task.run();
            when(inventory.getItemInMainHand()).thenReturn(null);
            task.run();
            task.run();
            assertEquals(List.of("Координаты: [123, 64, -456] | Чанк: [7, -29]", ""), messages(2));
        }
    }

    @Test
    void disconnectedPlayersAreForgottenWithoutClearingAfterReconnect() throws Exception {
        try (var items = identifyNavigator()) {
            when(inventory.getItemInMainHand()).thenReturn(navigator);
            Runnable task = start();
            task.run();
            online.clear();
            task.run();
            online.add(player);
            when(inventory.getItemInMainHand()).thenReturn(null);
            task.run();
            assertEquals(1, messages(1).size());
        }
    }

    @Test
    void negativeBoundariesAndReloadedTextAreHandled() throws Exception {
        try (var items = identifyNavigator()) {
            when(inventory.getItemInMainHand()).thenReturn(navigator);
            Runnable task = start();
            config.set("navigator.action-bar", "&a{x}/{y}/{z} [{chunk-x},{chunk-z}]");
            when(player.getLocation()).thenReturn(new Location(null, -0.1, -0.1, -16));
            task.run();
            config.set("navigator.action-bar", "<gold>{x}/{y}/{z} [{chunk-x},{chunk-z}]");
            when(player.getLocation()).thenReturn(new Location(null, -16.1, 0, 16));
            task.run();
            assertEquals(List.of("-1/-1/-16 [-1,-1]", "-17/0/16 [-2,1]"), messages(2));
        }
    }
}
