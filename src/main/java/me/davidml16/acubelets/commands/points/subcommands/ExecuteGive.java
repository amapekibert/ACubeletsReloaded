package me.davidml16.acubelets.commands.points.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.api.PointsAPI;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;

public class ExecuteGive {

    private Main main;
    public ExecuteGive(Main main) {
        this.main = main;
    }

    public boolean executeCommand(CommandSender sender, String label, String[] args) {

        if(sender instanceof Player) {
            if (!main.playerHasPermission((Player) sender, "acubelets.admin")) {
                if(!main.getLanguageHandler().isEmptyMessage("Commands.NoPerms"))
                    main.getLanguageHandler().send(sender,"Commands.NoPerms");
                return false;
            }
        }

        if (args.length == 1) {
            me.davidml16.acubelets.localization.Text.send(sender,"");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " give [player] [amount]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return false;
        }

        String player = args[1];

        try {

            main.getDatabaseHandler().hasName(player, name -> {

                if(name == null) {

                    main.getLanguageHandler().send(sender,"Admin.PlayerMissing");

                } else {

                    if(args.length == 2) {

                        main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " give [player] [amount]");

                    } else if(args.length == 3) {

                        int amount = Integer.parseInt(args[2]);

                        if(amount > 0) {

                            PointsAPI.give(player, amount);

                            String msg = main.getLanguageHandler().getMessage(sender,"Commands.Points.Give");
                            msg = msg.replaceAll("%amount%", Integer.toString(amount));
                            msg = msg.replaceAll("%player%", name);
                            me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                        } else {

                            main.getLanguageHandler().send(sender,"Admin.PositiveAmount");

                        }
                    }

                }

            });

        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }

        return false;

    }

}
