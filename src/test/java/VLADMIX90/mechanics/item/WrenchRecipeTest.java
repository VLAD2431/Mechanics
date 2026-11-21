package VLADMIX90.mechanics.item;

import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class WrenchRecipeTest {
    @Test
    void registersFourIronIngotsInRequestedWrenchPattern() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Server server = mock(Server.class);
        ItemStack wrench = mock(ItemStack.class);
        when(plugin.getName()).thenReturn("Mechanics");
        when(plugin.getServer()).thenReturn(server);
        try (var items = mockStatic(MechanicsItems.class, CALLS_REAL_METHODS);
             var recipes = mockConstruction(ShapedRecipe.class)) {
            items.when(() -> MechanicsItems.create(MechanicsItems.WRENCH)).thenReturn(wrench);

            MechanicsItems.registerRecipes(plugin);

            ShapedRecipe recipe = recipes.constructed().getFirst();
            verify(recipe).shape("II ", " I ", "I  ");
            verify(recipe).setIngredient('I', Material.IRON_INGOT);
            verify(server).addRecipe(recipe);
        }
    }
}
