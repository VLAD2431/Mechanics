package VLADMIX90.mechanics.item;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.ConfigurationSection;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MechanicsItems {
    public static final String WRENCH = "block_wrench";
    public static final String GRASS = "grass_starter";
    public static final String FLASK = "experience_flask";
    public static final String HARDHAT = "hardhat";
    public static final String SOUL_SCYTHE = "soul_scythe";
    public static final String PETRIFIED_HEART = "petrified_heart";
    public static final String COUNT_HEAD = "count_head";
    public static final String COMBAT_GUITAR = "combat_guitar";
    public static final String NAVIGATOR = "navigator";
    public static final String SOUL_SCYTHE_EMPTY_MODEL = "soul_reaper_scythe";
    public static final String PETRIFIED_HEART_OFF_MODEL = "stone_heart_off";
    public static final String PETRIFIED_HEART_ON_MODEL = "stone_heart_on";
    private static JavaPlugin plugin;
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private MechanicsItems() {}

    public static void registerRecipes(JavaPlugin instance) {
        plugin = instance;
        addRecipe(WRENCH, create(WRENCH),
                new String[]{"II ", " I ", "I  "}, 'I', Material.IRON_INGOT);
    }

    public static ItemStack create(String id) {
        ConfigurationSection settings = plugin.getConfig().getConfigurationSection("items." + id);
        if (settings == null) throw new IllegalStateException("Missing configuration for item: " + id);

        Material material = material(settings.getString("material", settings.getString("base-material")), Material.WOODEN_HOE, id);
        int durability = Math.max(0, settings.getInt("durability", 0));
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(text(settings.getString("name", id)));
        meta.lore(textList(settings.getStringList("lore")));
        if (id.equals(SOUL_SCYTHE)) {
            meta.lore(textList(plugin.getConfig().getStringList("soul-scythe.lore")));
        }
        String model = settings.getString("custom-model-data", settings.getString("item-model"));
        String modelMaterial = settings.getString("model-material");
        if (model != null && !model.isBlank() && !model.contains(":")
                && modelMaterial != null && !modelMaterial.isBlank()) {
            NamespacedKey sourceModel = NamespacedKey.fromString(modelMaterial.toLowerCase(Locale.ROOT));
            if (sourceModel != null) meta.setItemModel(sourceModel);
            else plugin.getLogger().warning("Invalid model-material for " + id + ": " + modelMaterial);
        }
        setCustomModelData(meta, model, id);
        meta.getPersistentDataContainer().set(key(id), PersistentDataType.BYTE, (byte) 1);
        if (id.equals(PETRIFIED_HEART)) {
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "petrified_heart_charged"),
                    PersistentDataType.BYTE, (byte) 1);
        }
        if (durability > 0 && meta instanceof org.bukkit.inventory.meta.Damageable damageable) {
            damageable.setMaxDamage(durability);
        }
        boolean stackableByDefault = !(id.equals(SOUL_SCYTHE) || id.equals(PETRIFIED_HEART)
                || id.equals(COUNT_HEAD) || id.equals(COMBAT_GUITAR) || id.equals(HARDHAT));
        if (!settings.getBoolean("stackable", stackableByDefault)) {
            meta.setMaxStackSize(1);
        }
        if (id.equals(HARDHAT) || id.equals(COUNT_HEAD)) {
            var equippable = meta.getEquippable();
            equippable.setSlot(org.bukkit.inventory.EquipmentSlot.HEAD);
            equippable.setSwappable(true);
            meta.setEquippable(equippable);
        }
        if (id.equals(HARDHAT)) {
            meta.addAttributeModifier(Attribute.BLOCK_INTERACTION_RANGE, new AttributeModifier(
                    new NamespacedKey(plugin, "hardhat_reach"), 2.0, AttributeModifier.Operation.ADD_NUMBER,
                    EquipmentSlotGroup.HEAD));
        }
        item.setItemMeta(meta);
        return item;
    }

    public static Component name(String id) {
        return text(plugin.getConfig().getString("items." + id + ".name", id));
    }

    public static List<Component> lore(String id) {
        return textList(plugin.getConfig().getStringList("items." + id + ".lore"));
    }

    private static Material material(String value, Material fallback, String id) {
        if (value != null) {
            Material material = Material.matchMaterial(value);
            if (material != null && material.isItem()) return material;
        }
        plugin.getLogger().warning("Invalid base-material for " + id + "; using " + fallback);
        return fallback;
    }

    /**
     * Namespaced values select standalone modern item definitions (for example
     * {@code jbt:wrench}); plain values select a case in the configured source model.
     */
    private static void setCustomModelData(ItemMeta meta, String value, String id) {
        if (value == null || value.isBlank()) return;
        NamespacedKey itemModel = NamespacedKey.fromString(value);
        if (itemModel != null && value.contains(":")) {
            meta.setItemModel(itemModel);
            return;
        }
        CustomModelDataComponent component = meta.getCustomModelDataComponent();
        component.setStrings(List.of(value));
        meta.setCustomModelDataComponent(component);
    }

    /** Changes the resource-pack state of an existing custom item. */
    public static void setModelState(ItemStack item, String customModelData) {
        if (item == null || !item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        setCustomModelData(meta, customModelData, "runtime item state");
        item.setItemMeta(meta);
    }

    private static Component text(String value) {
        String input = value == null ? "" : value;
        // Строки с MiniMessage обрабатываются MiniMessage, остальные — legacy &-кодами.
        return input.contains("<") ? MINI_MESSAGE.deserialize(input) : LEGACY.deserialize(input);
    }

    private static List<Component> textList(List<String> lines) {
        List<Component> result = new ArrayList<>(lines.size());
        for (String line : lines) result.add(text(line));
        return result;
    }

    private static NamespacedKey key(String id) { return new NamespacedKey(plugin, id); }

    public static boolean is(ItemStack item, String id) {
        return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer()
                .has(key(id), PersistentDataType.BYTE);
    }

    private static void addRecipe(String id, ItemStack result, String[] shape, Object... ingredients) {
        ShapedRecipe recipe = new ShapedRecipe(key(id), result);
        recipe.shape(shape);
        for (int i = 0; i < ingredients.length; i += 2)
            recipe.setIngredient((Character) ingredients[i], (Material) ingredients[i + 1]);
        plugin.getServer().addRecipe(recipe);
    }
}
