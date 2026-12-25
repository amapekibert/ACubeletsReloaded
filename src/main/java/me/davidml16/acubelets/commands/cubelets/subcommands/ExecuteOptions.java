package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.options.OptionsMainMenu;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteOptions {

    private Main main;
    public ExecuteOptions(Main main) {
        this.main = main;
    }

    public boolean executeCommand(CommandSender sender, String label, String[] args) {

        if (!(sender instanceof Player)) {
            main.getLanguageHandler().send(sender,"Admin.PlayerOnly");
            return true;
        }

        if (!main.playerHasPermission((Player) sender, "acubelets.admin")) {
            main.getLanguageHandler().send(sender,"Commands.NoPerms");
            return false;
        }

        new OptionsMainMenu(main, (Player) sender).open();

        return true;

    }

}
