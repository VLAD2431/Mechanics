package VLADMIX90.mechanics.listener;

import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MechanicsListenerTest {
    @Test
    void cancelsOrdinaryRightClickOnIronTrapdoorWithoutChangingIt() throws Exception {
        MechanicsListener listener = listener();
        PlayerInteractEvent event = mock(PlayerInteractEvent.class);
        Block trapdoor = mock(Block.class);
        TrapDoor blockData = mock(TrapDoor.class);
        when(event.getAction()).thenReturn(Action.RIGHT_CLICK_BLOCK);
        when(event.getClickedBlock()).thenReturn(trapdoor);
        when(trapdoor.getType()).thenReturn(Material.IRON_TRAPDOOR);
        when(trapdoor.getBlockData()).thenReturn(blockData);
        when(blockData.clone()).thenReturn(blockData);

        Method method = MechanicsListener.class.getDeclaredMethod("toggleSpecialBlock", PlayerInteractEvent.class);
        method.setAccessible(true);
        method.invoke(listener, event);

        verify(event).setCancelled(true);
        verify(trapdoor, never()).setBlockData(any(BlockData.class), anyBoolean());
    }

    @Test
    void excludesRedstoneAndDynamicPlantProperties() throws Exception {
        MechanicsListener listener = listener();

        assertTrue(editableProperties(listener, Material.REDSTONE_LAMP).isEmpty());
        assertTrue(editableProperties(listener, Material.REDSTONE_WIRE).isEmpty());
        assertTrue(editableProperties(listener, Material.WHEAT).isEmpty());
        assertTrue(editableProperties(listener, Material.TURTLE_EGG).isEmpty());
        assertTrue(editableProperties(listener, Material.SEA_PICKLE).isEmpty());
        assertTrue(editableProperties(listener, Material.OAK_LEAVES).isEmpty());
        assertTrue(editableProperties(listener, Material.SCAFFOLDING).isEmpty());
        assertTrue(editableProperties(listener, Material.VINE).isEmpty());
    }

    @Test
    void excludesNetherPortalProperties() throws Exception {
        assertTrue(editableProperties(listener(), Material.NETHER_PORTAL).isEmpty());
    }

    @Test
    void excludesChestDirectionProperties() throws Exception {
        MechanicsListener listener = listener();

        assertTrue(editableProperties(listener, Material.CHEST).isEmpty());
        assertTrue(editableProperties(listener, Material.TRAPPED_CHEST).isEmpty());
    }

    @Test
    void retainsUsefulPropertiesButDisallowsDoubleSlabs() throws Exception {
        MechanicsListener listener = listener();

        assertTrue(editableProperties(listener, Material.OAK_STAIRS).containsAll(List.of("facing", "half", "shape")));
        BlockData slab = blockData(Material.OAK_SLAB);
        assertFalse(options(listener, slab, "type").contains("double"));
    }

    private final Server server = mock(Server.class);
    private final Map<Material, BlockData> data = new EnumMap<>(Material.class);

    private MechanicsListener listener() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.createBlockData(any(Material.class))).thenAnswer(invocation -> blockData(invocation.getArgument(0)));
        when(server.createBlockData(anyString())).thenReturn(mock(BlockData.class));
        return new MechanicsListener(plugin);
    }

    private BlockData blockData(Material material) {
        return data.computeIfAbsent(material, type -> {
            BlockData blockData = mock(BlockData.class);
            when(blockData.getMaterial()).thenReturn(type);
            String properties = switch (type) {
                case REDSTONE_LAMP -> "[lit=false]";
                case REDSTONE_WIRE -> "[east=none,north=none,power=0,south=none,west=none]";
                case WHEAT -> "[age=0]";
                case TURTLE_EGG -> "[eggs=1,hatch=0]";
                case SEA_PICKLE -> "[pickles=1,waterlogged=false]";
                case OAK_LEAVES -> "[distance=1,persistent=false,waterlogged=false]";
                case SCAFFOLDING -> "[bottom=false,distance=0,waterlogged=false]";
                case VINE -> "[east=false,north=false,south=false,up=false,west=false]";
                case NETHER_PORTAL -> "[axis=y]";
                case CHEST, TRAPPED_CHEST -> "[facing=north,type=single,waterlogged=false]";
                case OAK_STAIRS -> "[facing=north,half=bottom,shape=straight,waterlogged=false]";
                case OAK_SLAB -> "[type=bottom,waterlogged=false]";
                default -> "";
            };
            when(blockData.getAsString(false)).thenReturn("minecraft:" + type.name().toLowerCase() + properties);
            return blockData;
        });
    }

    @SuppressWarnings("unchecked")
    private List<String> editableProperties(MechanicsListener listener, Material material) throws Exception {
        BlockData data = server.createBlockData(material);
        Method method = MechanicsListener.class.getDeclaredMethod("editableProperties", BlockData.class);
        method.setAccessible(true);
        return (List<String>) method.invoke(listener, data);
    }

    @SuppressWarnings("unchecked")
    private List<String> options(MechanicsListener listener, BlockData data, String property) throws Exception {
        Method method = MechanicsListener.class.getDeclaredMethod("options", String.class, String.class);
        method.setAccessible(true);
        return (List<String>) method.invoke(listener, property, "bottom");
    }
}
