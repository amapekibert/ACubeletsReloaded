package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.type.TypeConfigMenu;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteSetup {

    private Main main;
    public ExecuteSetup(Main main) {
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

        if (args.length == 1) {
            me.davidml16.acubelets.localization.Text.send(sender,"");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " setup [typeID]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return true;
        }

        String id = args[1].toLowerCase();
        if (!main.getCubeletTypesHandler().getTypes().containsKey(id)) {
            main.getLanguageHandler().send(sender,"Admin.TypeMissing");
            return true;
        }

        TypeConfigMenu typeConfigMenu = new TypeConfigMenu(main, (Player) sender);
        typeConfigMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, id);
        typeConfigMenu.open();

        return true;
    }

}
