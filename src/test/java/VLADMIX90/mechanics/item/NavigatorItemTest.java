package VLADMIX90.mechanics.item;

import VLADMIX90.mechanics.Mechanics;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NavigatorItemTest {
    private JavaPlugin plugin;
    private YamlConfiguration config;

    @BeforeEach
    void setup() throws Exception {
        plugin = mock(JavaPlugin.class);
        when(plugin.getName()).thenReturn("Mechanics");
        config = YamlConfiguration.loadConfiguration(new InputStreamReader(
                getClass().getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
        when(plugin.getConfig()).thenReturn(config);
        var field = MechanicsItems.class.getDeclaredField("plugin");
        field.setAccessible(true);
        field.set(null, plugin);
    }

    @Test
    void configuredNamespacedModelIsAppliedAndItemHasNavigatorIdentity() {
        config.set("items.navigator.custom-model-data", "example:custom_navigator");
        ItemMeta meta = mock(ItemMeta.class);
        PersistentDataContainer data = mock(PersistentDataContainer.class);
        when(meta.getPersistentDataContainer()).thenReturn(data);
        NamespacedKey identity = new NamespacedKey(plugin, "navigator");
        when(data.has(identity, PersistentDataType.BYTE)).thenReturn(true);
        Material material = mock(Material.class);
        when(material.isItem()).thenReturn(true);
        try (var materials = mockStatic(Material.class, CALLS_REAL_METHODS);
             var construction = mockConstruction(ItemStack.class, (item, context) -> {
            assertSame(material, context.arguments().getFirst());
            when(item.getItemMeta()).thenReturn(meta);
            when(item.hasItemMeta()).thenReturn(true);
        })) {
            materials.when(() -> Material.matchMaterial("COMPASS")).thenReturn(material);
            ItemStack item = MechanicsItems.create("navigator");
            verify(meta).setItemModel(NamespacedKey.fromString("example:custom_navigator"));
            verify(data).set(identity, PersistentDataType.BYTE, (byte) 1);
            verify(item).setItemMeta(meta);
            assertTrue(MechanicsItems.is(item, "navigator"));
        }
    }

    @Test
    void configuredStringModelUsesCustomModelDataComponent() {
        config.set("items.navigator.custom-model-data", "navigator_skin");
        ItemMeta meta = mock(ItemMeta.class);
        CustomModelDataComponent model = mock(CustomModelDataComponent.class);
        when(meta.getCustomModelDataComponent()).thenReturn(model);
        when(meta.getPersistentDataContainer()).thenReturn(mock(PersistentDataContainer.class));
        Material material = mock(Material.class);
        when(material.isItem()).thenReturn(true);
        try (var materials = mockStatic(Material.class, CALLS_REAL_METHODS);
             var construction = mockConstruction(ItemStack.class, (item, context) ->
                when(item.getItemMeta()).thenReturn(meta))) {
            materials.when(() -> Material.matchMaterial("COMPASS")).thenReturn(material);
            MechanicsItems.create("navigator");
            verify(model).setStrings(List.of("navigator_skin"));
            verify(meta).setCustomModelDataComponent(model);
            verify(meta).setItemModel(NamespacedKey.minecraft("wooden_hoe"));
        }
    }

    @Test
    void modelMaterialCanSelectAnotherVanillaItemDefinition() {
        config.set("items.navigator.model-material", "PAPER");
        createWithMeta("navigator", meta ->
                verify(meta).setItemModel(NamespacedKey.minecraft("paper")));
    }

    @Test
    void absentModelMaterialKeepsDefaultRendering() {
        config.set("items.navigator.model-material", null);
        createWithMeta("navigator", meta -> verify(meta, never()).setItemModel(any()));
    }

    @Test
    void stackingCanBeDisabledForCompass() {
        config.set("items.navigator.stackable", false);
        createWithMeta("navigator", meta -> verify(meta).setMaxStackSize(1));
    }

    @Test
    void stackingCanBeEnabledForPreviouslyRestrictedItem() {
        config.set("items.soul_scythe.stackable", true);
        createWithMeta("soul_scythe", meta -> verify(meta, never()).setMaxStackSize(any()));
    }

    @Test
    void missingStackingSettingRetainsSpecialItemLimit() {
        config.set("items.soul_scythe.stackable", null);
        createWithMeta("soul_scythe", meta -> verify(meta).setMaxStackSize(1));
    }

    @Test
    void enabledStackingKeepsNaturalMaterialLimit() {
        config.set("items.navigator.stackable", true);
        createWithMeta("navigator", meta -> verify(meta, never()).setMaxStackSize(any()));
    }

    @Test
    void stringModelStateChangeRetainsSourceModel() {
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        CustomModelDataComponent model = mock(CustomModelDataComponent.class);
        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.getCustomModelDataComponent()).thenReturn(model);
        MechanicsItems.setModelState(item, "stone_heart_off");
        verify(meta, never()).setItemModel(any());
        verify(model).setStrings(List.of("stone_heart_off"));
        verify(item).setItemMeta(meta);
    }

    private void createWithMeta(String id, java.util.function.Consumer<ItemMeta> assertions) {
        ItemMeta meta = mock(ItemMeta.class);
        when(meta.getPersistentDataContainer()).thenReturn(mock(PersistentDataContainer.class));
        when(meta.getCustomModelDataComponent()).thenReturn(mock(CustomModelDataComponent.class));
        Material material = mock(Material.class);
        when(material.isItem()).thenReturn(true);
        try (var materials = mockStatic(Material.class, CALLS_REAL_METHODS);
             var construction = mockConstruction(ItemStack.class, (item, context) -> {
                 assertSame(material, context.arguments().getFirst());
                 when(item.getItemMeta()).thenReturn(meta);
             })) {
            materials.when(() -> Material.matchMaterial(config.getString("items." + id + ".material")))
                    .thenReturn(material);
            MechanicsItems.create(id);
            assertions.accept(meta);
        }
    }

    @Test
    void untaggedCompassIsNotNavigator() {
        ItemStack compass = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(compass.hasItemMeta()).thenReturn(true);
        when(compass.getItemMeta()).thenReturn(meta);
        when(meta.getPersistentDataContainer()).thenReturn(mock(PersistentDataContainer.class));
        assertFalse(MechanicsItems.is(compass, "navigator"));
    }

    @Test
    void giveCommandDeliversNavigatorAndCompletionOffersIt() {
        Mechanics mechanics = mock(Mechanics.class, CALLS_REAL_METHODS);
        Command command = mock(Command.class);
        Player player = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        ItemStack item = mock(ItemStack.class);
        when(command.getName()).thenReturn("mechanics");
        when(player.hasPermission("mechanics.give")).thenReturn(true);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.addItem(item)).thenReturn(new HashMap<>());
        try (var items = mockStatic(MechanicsItems.class)) {
            items.when(() -> MechanicsItems.create("navigator")).thenReturn(item);
            assertTrue(mechanics.onCommand(player, command, "mechanics", new String[]{"give", "navigator"}));
            verify(inventory).addItem(item);
            assertEquals(List.of("navigator"), mechanics.onTabComplete(player, command, "mechanics",
                    new String[]{"give", "nav"}));
        }
    }
}
