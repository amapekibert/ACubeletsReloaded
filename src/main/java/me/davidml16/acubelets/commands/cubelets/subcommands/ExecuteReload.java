package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteReload {

    private Main main;
    public ExecuteReload(Main main) {
        this.main = main;
    }

    public boolean executeCommand(CommandSender sender, String label, String[] args) {
        if ((sender instanceof Player)) {
            if (!main.playerHasPermission((Player) sender, "acubelets.admin")) {
                main.getLanguageHandler().send(sender,"Commands.NoPerms");
                return false;
            }
        }

        main.getPluginHandler().requestReload(sender);

        return true;
    }

}
