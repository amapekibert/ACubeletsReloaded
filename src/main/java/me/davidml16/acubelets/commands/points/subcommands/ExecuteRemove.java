package me.davidml16.acubelets.commands.points.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.api.PointsAPI;
import me.davidml16.acubelets.objects.Profile;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.UUID;

public class ExecuteRemove {

    private Main main;
    public ExecuteRemove(Main main) {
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
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " remove [player] [amount]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return false;
        }

        String player = args[1];

        try {

            main.getDatabaseHandler().hasName(player, name -> {

                if(name == null) {

                    main.getLanguageHandler().send(sender,"Admin.PlayerMissing");

                } else {

                    if(Bukkit.getPlayer(player) != null) {
                        Profile profile = main.getPlayerDataHandler().getData(Bukkit.getPlayer(player));
                        long actualBalance = profile.getLootPoints();

                        if(args.length == 2) {

                            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " remove [player] [amount]");

                        } else if(args.length == 3) {

                            int amount = Integer.parseInt(args[2]);

                            if(amount > 0) {

                                if(actualBalance >= amount) {

                                    PointsAPI.remove(player, amount);

                                    String msg = main.getLanguageHandler().getMessage(sender,"Commands.Points.Remove.Removed");
                                    msg = msg.replaceAll("%amount%", Integer.toString(amount));
                                    msg = msg.replaceAll("%player%", name);
                                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                                } else {

                                    String msg = main.getLanguageHandler().getMessage(sender,"Commands.Points.Remove.NoBalance");
                                    msg = msg.replaceAll("%amount%", Integer.toString(amount));
                                    msg = msg.replaceAll("%balance%", Long.toString(actualBalance));
                                    msg = msg.replaceAll("%player%", name);
                                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                                }

                            } else {

                                main.getLanguageHandler().send(sender,"Admin.PositiveAmount");

                            }
                        }
                    } else {

                        try {

                            main.getDatabaseHandler().getPlayerUUID(player, result -> {

                                UUID uuid = UUID.fromString(result);

                                main.getDatabaseHandler().getPlayerLootPoints(uuid, actualBalance -> {

                                    if(args.length == 2) {

                                        main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " remove [player] [amount]");

                                    } else if(args.length == 3) {

                                        int amount = Integer.parseInt(args[2]);

                                        if(amount > 0) {

                                            if(actualBalance >= amount) {

                                                PointsAPI.remove(player, amount);

                                                String msg = main.getLanguageHandler().getMessage(sender,"Commands.Points.Remove.Removed");
                                                msg = msg.replaceAll("%amount%", Integer.toString(amount));
                                                msg = msg.replaceAll("%player%", name);
                                                me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                                            } else {

                                                String msg = main.getLanguageHandler().getMessage(sender,"Commands.Points.Remove.NoBalance");
                                                msg = msg.replaceAll("%amount%", Integer.toString(amount));
                                                msg = msg.replaceAll("%balance%", Long.toString(actualBalance));
                                                msg = msg.replaceAll("%player%", name);
                                                me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                                            }
                                        } else {

                                            me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(
                                                    main.getLanguageHandler().getPrefix(sender) + me.davidml16.acubelets.localization.Text.ui("F36afb186d830")));

                                        }
                                    }

                                });

                            });

                        } catch (SQLException throwables) {
                            throwables.printStackTrace();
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
