package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.player.gifts.GiftMenu;
import me.davidml16.acubelets.objects.GiftGuiSession;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.UUID;

public class ExecuteGift {

    private Main main;
    public ExecuteGift(Main main) {
        this.main = main;
    }

    public boolean executeCommand(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player)) {
            main.getLanguageHandler().send(sender,"Admin.PlayerOnly");
            return true;
        }

        if(!main.isSetting("GiftCubeletsCommand")) return true;

        if (args.length == 1) {
            me.davidml16.acubelets.localization.Text.send(sender,"");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " gift [player]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return true;
        }

        String player = args[1];

        if(sender.getName().equalsIgnoreCase(player)) {
            me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Gift.Yourself")));
            return false;
        }

        try {

            main.getDatabaseHandler().hasName(player, name -> {

                if(name == null) {

                    main.getLanguageHandler().send(sender,"Admin.PlayerMissing");

                } else {

                    try {

                        main.getDatabaseHandler().getPlayerUUID(player, result -> {

                            UUID uuid = UUID.fromString(result);

                            GiftGuiSession giftGuiSession = new GiftGuiSession(((Player) sender).getUniqueId(), uuid, name, true);

                            GiftMenu giftMenu = new GiftMenu(main, (Player) sender);
                            giftMenu.setAttribute(Menu.AttrType.GIFT_GUISESSION_ATTR, giftGuiSession);
                            giftMenu.open();

                        });

                    } catch (SQLException throwables) {
                        throwables.printStackTrace();
                    }

                }

            });

        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }

        return true;
    }

}
