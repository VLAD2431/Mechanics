package VLADMIX90.mechanics.mechanic;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.StonecuttingRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Adds extra recipes to the vanilla stonecutter; no custom block or GUI is used. */
public final class ImprovedStonecutterMechanic {
    private static final String[] VARIANT_SUFFIXES = {
            "_HANGING_SIGN", "_PRESSURE_PLATE", "_FENCE_GATE", "_WALL_SIGN", "_PLANKS", "_STAIRS",
            "_SLAB", "_WALL", "_FENCE", "_DOOR", "_TRAPDOOR", "_BUTTON", "_SIGN", "_MOSAIC",
            "_TILES", "_BRICKS", "_CHISELED", "_POLISHED", "_CUT", "_PILLAR", "_BLOCK"
    };
    private static final String[] WOOD_INPUT_SUFFIXES = {
            "_STRIPPED_HYPHAE", "_STRIPPED_STEM", "_STRIPPED_WOOD", "_STRIPPED_LOG",
            "_HYPHAE", "_STEM", "_WOOD", "_LOG"
    };

    private ImprovedStonecutterMechanic() {}

    public static void register(JavaPlugin plugin) {
        int amount = Math.max(1, Math.min(64, plugin.getConfig().getInt("improved-stonecutter.output-amount", 1)));
        removeObsoletePlankRecipes(plugin);
        Set<String> registered = new LinkedHashSet<>();
        for (Material input : Material.values()) {
            if (!input.isItem() || !input.isBlock()) continue;
            String family = family(input.name());
            List<Material> outputs = familyOutputs(family);
            for (Material output : outputs) {
                if (output == input) continue;
                // Planks are not produced from any log/wood variant.
                if (isWoodInput(input.name()) && isPlanks(output)) continue;
                if (isLogFamily(output.name()) && !isLogFamilyInput(input.name(), output.name())) continue;
                String id = "improved_stonecutter_" + input.name().toLowerCase(Locale.ROOT) + "_to_" + output.name().toLowerCase(Locale.ROOT);
                if (!registered.add(id)) continue;
                if (!isAllowedWoodRecipe(input.name(), output.name())) continue;
                int outputAmount = isWoodMaterial(input.name()) && isWoodMaterial(output.name())
                        ? woodOutputAmount(input.name(), output.name()) : amount;
                StonecuttingRecipe recipe = new StonecuttingRecipe(new NamespacedKey(plugin, id), new ItemStack(output, outputAmount), new RecipeChoice.MaterialChoice(input));
                plugin.getServer().addRecipe(recipe);
            }
        }
    }

    private static boolean isPlanks(Material material) {
        return material.name().endsWith("_PLANKS");
    }

    private static void removeObsoletePlankRecipes(JavaPlugin plugin) {
        for (Material input : Material.values()) {
            if (!input.isItem() || !input.isBlock() || !isWoodInput(input.name())) continue;
            String family = family(input.name());
            Material planks = findMaterial(family + "_PLANKS");
            if (planks == null) continue;
            String id = "improved_stonecutter_" + input.name().toLowerCase(Locale.ROOT)
                    + "_to_" + planks.name().toLowerCase(Locale.ROOT);
            plugin.getServer().removeRecipe(new NamespacedKey(plugin, id));
        }
    }

    private static Material findMaterial(String name) {
        try {
            return Material.valueOf(name);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static List<Material> familyOutputs(String family) {
        List<Material> result = new ArrayList<>();
        for (Material material : Material.values()) {
            if (!material.isItem() || !material.isBlock()) continue;
            String name = material.name();
            if (family(name).equals(family) && isVariant(name)) result.add(material);
        }
        return result;
    }

    private static boolean isVariant(String name) {
        // Include all base and stripped wood forms in the same stonecutter family.
        if (isWoodInput(name)) return true;
        for (String suffix : VARIANT_SUFFIXES) if (name.endsWith(suffix)) return true;
        return false;
    }

    private static boolean isWoodInput(String name) {
        if (name.equals("BAMBOO_BLOCK") || name.equals("STRIPPED_BAMBOO_BLOCK")) return true;
        for (String suffix : WOOD_INPUT_SUFFIXES) if (name.endsWith(suffix)) return true;
        return false;
    }

    static boolean isLogFamily(String name) {
        return isWoodInput(name);
    }

    static boolean isLogFamilyInput(String inputName, String outputName) {
        return isLogFamily(inputName) && family(inputName).equals(family(outputName));
    }

    static boolean isAllowedWoodRecipe(String inputName, String outputName) {
        if (inputName.endsWith("_BUTTON") || outputName.endsWith("_BUTTON")) return false;
        if (outputName.endsWith("_FENCE_GATE") || outputName.endsWith("_DOOR")) return false;
        return !(isWoodMaterial(inputName) && (isWoodRecycleInput(inputName)
                || isLogFamily(outputName) && !isLogFamilyInput(inputName, outputName)));
    }

    static int woodOutputAmount(String inputName, String outputName) {
        if (!isWoodMaterial(inputName) || !isWoodMaterial(outputName)) return 1;
        boolean trunkInput = isLogFamily(inputName);
        if (outputName.endsWith("_SLAB")) return trunkInput ? 8 : 2;
        if (outputName.endsWith("_STAIRS") || outputName.endsWith("_TRAPDOOR")
                || outputName.endsWith("_FENCE") || outputName.endsWith("_PRESSURE_PLATE")) {
            return trunkInput ? 4 : 1;
        }
        return 1;
    }

    private static boolean isWoodRecycleInput(String name) {
        return name.endsWith("_SLAB") || name.endsWith("_STAIRS") || name.endsWith("_TRAPDOOR")
                || name.endsWith("_FENCE") || name.endsWith("_FENCE_GATE") || name.endsWith("_DOOR")
                || name.endsWith("_PRESSURE_PLATE");
    }

    private static boolean isWoodMaterial(String name) {
        return family(name).equals("OAK") || family(name).equals("SPRUCE") || family(name).equals("BIRCH")
                || family(name).equals("JUNGLE") || family(name).equals("ACACIA") || family(name).equals("DARK_OAK")
                || family(name).equals("MANGROVE") || family(name).equals("CHERRY") || family(name).equals("PALE_OAK")
                || family(name).equals("BAMBOO") || family(name).equals("CRIMSON") || family(name).equals("WARPED");
    }

    private static String family(String name) {
        if (name.equals("BAMBOO_BLOCK")) return "BAMBOO";
        if (name.equals("STRIPPED_BAMBOO_BLOCK")) return "BAMBOO";
        for (String suffix : WOOD_INPUT_SUFFIXES) {
            if (name.endsWith(suffix)) {
                String family = name.substring(0, name.length() - suffix.length());
                if (family.startsWith("STRIPPED_")) family = family.substring("STRIPPED_".length());
                return family;
            }
        }
        for (String suffix : VARIANT_SUFFIXES) if (name.endsWith(suffix)) return name.substring(0, name.length() - suffix.length());
        return name;
    }
}
