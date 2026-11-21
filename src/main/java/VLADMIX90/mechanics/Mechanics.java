package VLADMIX90.mechanics;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.ChatColor;

import java.util.Collections;
import java.util.List;
import VLADMIX90.mechanics.item.MechanicsItems;
import VLADMIX90.mechanics.listener.MechanicsListener;
import VLADMIX90.mechanics.mechanic.ExperienceFlaskMechanic;
import VLADMIX90.mechanics.mechanic.ImprovedStonecutterMechanic;
import VLADMIX90.mechanics.mechanic.SoulScytheMechanic;
import VLADMIX90.mechanics.mechanic.PetrifiedHeartMechanic;
import VLADMIX90.mechanics.mechanic.CombatGuitarMechanic;
import VLADMIX90.mechanics.mechanic.CountHeadMechanic;
import VLADMIX90.mechanics.mechanic.NavigatorMechanic;
import org.bukkit.entity.Player;

public final class Mechanics extends JavaPlugin implements CommandExecutor, TabCompleter {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (getCommand("mechanics") != null) {
            getCommand("mechanics").setExecutor(this);
            getCommand("mechanics").setTabCompleter(this);
        }
        MechanicsItems.registerRecipes(this);
        ImprovedStonecutterMechanic.register(this);
        getServer().getPluginManager().registerEvents(new MechanicsListener(this), this);
        getServer().getPluginManager().registerEvents(new ExperienceFlaskMechanic(this), this);
        getServer().getPluginManager().registerEvents(new SoulScytheMechanic(this), this);
        getServer().getPluginManager().registerEvents(new PetrifiedHeartMechanic(this), this);
        getServer().getPluginManager().registerEvents(new CombatGuitarMechanic(this), this);
        getServer().getPluginManager().registerEvents(new CountHeadMechanic(this), this);
        new NavigatorMechanic(this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("mechanics")) return false;

        if (args.length >= 1 && args[0].equalsIgnoreCase("give")) return giveItem(sender, args);
        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) return false;
        if (!sender.hasPermission("mechanics.reload")) {
            sender.sendMessage(ChatColor.RED + "У вас нет прав на перезагрузку конфигурации.");
            return true;
        }

        reloadConfig();
        sender.sendMessage(ChatColor.GREEN + "Конфигурация Mechanics перезагружена.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("mechanics")) return Collections.emptyList();
        if (args.length == 1) return List.of("reload", "give");
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) return List.of(
                MechanicsItems.WRENCH, MechanicsItems.GRASS, MechanicsItems.FLASK, MechanicsItems.HARDHAT,
                MechanicsItems.SOUL_SCYTHE, MechanicsItems.PETRIFIED_HEART, MechanicsItems.COUNT_HEAD,
                MechanicsItems.COMBAT_GUITAR, MechanicsItems.NAVIGATOR).stream().filter(id -> id.startsWith(args[1].toLowerCase())).toList();
        if (args.length == 1 && "reload".startsWith(args[0].toLowerCase())) {
            return Collections.singletonList("reload");
        }
        return Collections.emptyList();
    }

    private boolean giveItem(CommandSender sender, String[] args) {
        if (!sender.hasPermission("mechanics.give")) {
            sender.sendMessage(ChatColor.RED + "У вас нет прав на выдачу предметов.");
            return true;
        }
        if (args.length < 2) return false;
        List<String> ids = List.of(MechanicsItems.WRENCH, MechanicsItems.GRASS, MechanicsItems.FLASK, MechanicsItems.HARDHAT,
                MechanicsItems.SOUL_SCYTHE, MechanicsItems.PETRIFIED_HEART, MechanicsItems.COUNT_HEAD, MechanicsItems.COMBAT_GUITAR,
                MechanicsItems.NAVIGATOR);
        String id = args[1].toLowerCase();
        if (!ids.contains(id)) return false;
        Player target;
        if (args.length >= 3) target = getServer().getPlayerExact(args[2]);
        else target = sender instanceof Player player ? player : null;
        if (target == null) { sender.sendMessage(ChatColor.RED + "Игрок не найден."); return true; }
        target.getInventory().addItem(MechanicsItems.create(id)).values().forEach(item -> target.getWorld().dropItemNaturally(target.getLocation(), item));
        sender.sendMessage(ChatColor.GREEN + "Выдан предмет " + id + " игроку " + target.getName() + ".");
        return true;
    }
}
