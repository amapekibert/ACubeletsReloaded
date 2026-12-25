package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.player.rewards.RewardsPreviewMenu;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecutePreview {

    private Main main;
    public ExecutePreview(Main main) {
        this.main = main;
    }

    public boolean executeCommand(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player)) {
            main.getLanguageHandler().send(sender,"Admin.PlayerOnly");
            return true;
        }

        if (args.length == 1) {
            me.davidml16.acubelets.localization.Text.send(sender,"");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " preview [typeID]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return true;
        }

        String id = args[1].toLowerCase();
        if (!main.getCubeletTypesHandler().getTypes().containsKey(id)) {
            main.getLanguageHandler().send(sender,"Admin.TypeMissing");
            return true;
        }

        RewardsPreviewMenu rewardsPreviewMenu = new RewardsPreviewMenu(Main.get(), (Player) sender);
        rewardsPreviewMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, id);
        rewardsPreviewMenu.setAttribute(Menu.AttrType.OPENED_EXTERNALLY_ATTR, Boolean.TRUE);
        rewardsPreviewMenu.open();

        return true;
    }

}
