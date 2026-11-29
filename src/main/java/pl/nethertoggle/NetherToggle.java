package pl.nethertoggle;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.java.JavaPlugin;

public class NetherToggle extends JavaPlugin implements Listener {

    private boolean netherEnabled = true;
    private boolean endEnabled = true;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        netherEnabled = getConfig().getBoolean("nether-enabled", true);
        endEnabled = getConfig().getBoolean("end-enabled", true);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("NetherToggle v2 wlaczony. Nether: "
                + (netherEnabled ? "ON" : "OFF")
                + " | End: " + (endEnabled ? "ON" : "OFF"));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("nethertoggle.admin")) {
            sender.sendMessage("§cBrak uprawnien!");
            return true;
        }
        if (args.length != 1) {
            sender.sendMessage("§eUzycie: /" + cmd.getName() + " <on|off>");
            return true;
        }

        String arg = args[0].toLowerCase();
        if (!arg.equals("on") && !arg.equals("off")) {
            sender.sendMessage("§eUzycie: /" + cmd.getName() + " <on|off>");
            return true;
        }
        boolean state = arg.equals("on");

        if (cmd.getName().equalsIgnoreCase("nether")) {
            netherEnabled = state;
            getConfig().set("nether-enabled", state);
            saveConfig();
            sender.sendMessage(state
                    ? "§aNether zostal WLACZONY!"
                    : "§cNether zostal WYLACZONY! Wejscie zablokowane.");
        } else if (cmd.getName().equalsIgnoreCase("end")) {
            endEnabled = state;
            getConfig().set("end-enabled", state);
            saveConfig();
            sender.sendMessage(state
                    ? "§aEnd zostal WLACZONY!"
                    : "§cEnd zostal WYLACZONY! Wejscie zablokowane.");
        }
        return true;
    }

    @EventHandler
    public void onPortal(PlayerPortalEvent e) {
        TeleportCause cause = e.getCause();
        if (!netherEnabled && cause == TeleportCause.NETHER_PORTAL) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("§cNether jest obecnie wylaczony!");
        } else if (!endEnabled && cause == TeleportCause.END_PORTAL) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("§cEnd jest obecnie wylaczony!");
        }
    }
}
