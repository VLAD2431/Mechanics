package VLADMIX90.mechanics.mechanic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImprovedStonecutterMechanicTest {
    @Test
    void sameTreeTrunkFormsCanProduceLogFamilyOutputs() {
        assertTrue(ImprovedStonecutterMechanic.isLogFamilyInput("SPRUCE_LOG", "STRIPPED_SPRUCE_LOG"));
        assertTrue(ImprovedStonecutterMechanic.isLogFamilyInput("STRIPPED_SPRUCE_LOG", "SPRUCE_WOOD"));
        assertTrue(ImprovedStonecutterMechanic.isLogFamilyInput("SPRUCE_WOOD", "STRIPPED_SPRUCE_WOOD"));
        assertTrue(ImprovedStonecutterMechanic.isLogFamilyInput("STRIPPED_SPRUCE_WOOD", "SPRUCE_LOG"));
    }

    @Test
    void woodProductsCannotProduceLogFamilyOutputs() {
        assertFalse(ImprovedStonecutterMechanic.isLogFamilyInput("SPRUCE_PLANKS", "SPRUCE_LOG"));
        assertFalse(ImprovedStonecutterMechanic.isLogFamilyInput("SPRUCE_SLAB", "SPRUCE_LOG"));
        assertFalse(ImprovedStonecutterMechanic.isLogFamilyInput("SPRUCE_STAIRS", "SPRUCE_LOG"));
    }

    @Test
    void differentTreeTrunkCannotProduceLogFamilyOutput() {
        assertFalse(ImprovedStonecutterMechanic.isLogFamilyInput("OAK_LOG", "SPRUCE_LOG"));
    }

    @Test
    void bambooTrunkFormsStayInSameFamily() {
        assertTrue(ImprovedStonecutterMechanic.isLogFamilyInput("BAMBOO_BLOCK", "STRIPPED_BAMBOO_BLOCK"));
        assertTrue(ImprovedStonecutterMechanic.isLogFamilyInput("STRIPPED_BAMBOO_BLOCK", "BAMBOO_BLOCK"));
    }

    @Test
    void planksAreNotClassifiedAsTrunkForms() {
        assertFalse(ImprovedStonecutterMechanic.isLogFamily("SPRUCE_PLANKS"));
    }

    @Test
    void woodenProductsCannotBeStonecutterInputs() {
        for (String input : new String[]{"SPRUCE_SLAB", "SPRUCE_STAIRS", "SPRUCE_TRAPDOOR", "SPRUCE_FENCE", "SPRUCE_FENCE_GATE", "SPRUCE_DOOR", "SPRUCE_PRESSURE_PLATE"}) {
            assertFalse(ImprovedStonecutterMechanic.isAllowedWoodRecipe(input, "SPRUCE_PLANKS"), input);
        }
    }

    @Test
    void buttonsAreExcludedFromEitherRecipeSide() {
        assertFalse(ImprovedStonecutterMechanic.isAllowedWoodRecipe("OAK_BUTTON", "OAK_PLANKS"));
        assertFalse(ImprovedStonecutterMechanic.isAllowedWoodRecipe("OAK_PLANKS", "OAK_BUTTON"));
    }

    @Test
    void woodenOutputAmountsMatchBalance() {
        assertEquals(2, ImprovedStonecutterMechanic.woodOutputAmount("OAK_PLANKS", "OAK_SLAB"));
        assertEquals(8, ImprovedStonecutterMechanic.woodOutputAmount("OAK_LOG", "OAK_SLAB"));
        assertEquals(1, ImprovedStonecutterMechanic.woodOutputAmount("OAK_PLANKS", "OAK_STAIRS"));
        assertEquals(4, ImprovedStonecutterMechanic.woodOutputAmount("OAK_LOG", "OAK_STAIRS"));
        assertEquals(1, ImprovedStonecutterMechanic.woodOutputAmount("OAK_PLANKS", "OAK_TRAPDOOR"));
        assertEquals(4, ImprovedStonecutterMechanic.woodOutputAmount("OAK_LOG", "OAK_TRAPDOOR"));
        assertEquals(1, ImprovedStonecutterMechanic.woodOutputAmount("OAK_PLANKS", "OAK_FENCE"));
        assertEquals(4, ImprovedStonecutterMechanic.woodOutputAmount("OAK_LOG", "OAK_FENCE"));
        assertEquals(1, ImprovedStonecutterMechanic.woodOutputAmount("OAK_PLANKS", "OAK_PRESSURE_PLATE"));
        assertEquals(4, ImprovedStonecutterMechanic.woodOutputAmount("OAK_LOG", "OAK_PRESSURE_PLATE"));
    }

    @Test
    void woodenFenceGateAndDoorHaveNoRecipes() {
        assertFalse(ImprovedStonecutterMechanic.isAllowedWoodRecipe("OAK_PLANKS", "OAK_FENCE_GATE"));
        assertFalse(ImprovedStonecutterMechanic.isAllowedWoodRecipe("OAK_LOG", "OAK_FENCE_GATE"));
        assertFalse(ImprovedStonecutterMechanic.isAllowedWoodRecipe("OAK_PLANKS", "OAK_DOOR"));
        assertFalse(ImprovedStonecutterMechanic.isAllowedWoodRecipe("OAK_LOG", "OAK_DOOR"));
    }

    @Test
    void nonWoodRecipesKeepDefaultAmount() {
        assertEquals(1, ImprovedStonecutterMechanic.woodOutputAmount("STONE", "STONE_BRICKS"));
    }
}
