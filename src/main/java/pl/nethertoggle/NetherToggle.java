package pl.nethertoggle;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class NetherToggle extends JavaPlugin implements Listener {

    private boolean netherEnabled = true;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        netherEnabled = getConfig().getBoolean("nether-enabled", true);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("NetherToggle wlaczony. Nether: " + (netherEnabled ? "ON" : "OFF"));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("nethertoggle.admin")) {
            sender.sendMessage("§cBrak uprawnien!");
            return true;
        }
        if (args.length != 1) {
            sender.sendMessage("§eUzycie: /nether <on|off>");
            return true;
        }
        if (args[0].equalsIgnoreCase("off")) {
            netherEnabled = false;
            getConfig().set("nether-enabled", false);
            saveConfig();
            sender.sendMessage("§cNether zostal WYLACZONY! Wejscie zablokowane.");
        } else if (args[0].equalsIgnoreCase("on")) {
            netherEnabled = true;
            getConfig().set("nether-enabled", true);
            saveConfig();
            sender.sendMessage("§aNether zostal WLACZONY!");
        } else {
            sender.sendMessage("§eUzycie: /nether <on|off>");
        }
        return true;
    }

    @EventHandler
    public void onPortal(PlayerPortalEvent e) {
        if (netherEnabled) return;
        if (e.getCause() == PlayerPortalEvent.TeleportCause.NETHER_PORTAL) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("§cNether jest obecnie wylaczony!");
        }
    }
}
