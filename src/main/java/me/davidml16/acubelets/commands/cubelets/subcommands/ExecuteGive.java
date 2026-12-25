package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.api.CubeletsAPI;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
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
                main.getLanguageHandler().send(sender,"Commands.NoPerms");
                return false;
            }
        }

        if (args.length == 1 || args.length == 2) {
            me.davidml16.acubelets.localization.Text.send(sender,"");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " give [player] [typeID] [amount]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return false;
        }

        String player = args[1];

        String id = args[2];
        if (!id.equalsIgnoreCase("random") && !main.getCubeletTypesHandler().getTypes().containsKey(id)) {
            main.getLanguageHandler().send(sender,"Admin.MissingCaseType");
            return false;
        }

        final int[] amount = {1};

        if(player.equalsIgnoreCase("*") || player.equalsIgnoreCase("all")) {

            if(args.length == 3) {

                for(Player iterator : Bukkit.getOnlinePlayers()) {

                    int finalAmount = amount[0];

                    CubeletsAPI.giveCubelet(iterator.getName(), id, 1, typeGived -> {

                        String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Give");
                        msg = msg.replaceAll("%amount%", Integer.toString(finalAmount));
                        msg = msg.replaceAll("%cubelet%",  typeGived.getName(sender instanceof org.bukkit.entity.Player view ? view : null));
                        msg = msg.replaceAll("%player%", iterator.getName());
                        me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                    });

                }

                return true;

            } else if(args.length == 4) {

                amount[0] = Integer.parseInt(args[3]);

                if(amount[0] > 0) {

                    for(Player iterator : Bukkit.getOnlinePlayers()) {

                        int finalAmount = amount[0];

                        CubeletsAPI.giveCubelet(iterator.getName(), id, finalAmount, typeGived -> {

                            String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Give");
                            msg = msg.replaceAll("%amount%", Integer.toString(finalAmount));
                            msg = msg.replaceAll("%cubelet%",  typeGived.getName(sender instanceof org.bukkit.entity.Player view ? view : null));
                            msg = msg.replaceAll("%player%", iterator.getName());
                            me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                        });

                    }

                    return true;

                } else {
                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(
                            main.getLanguageHandler().getPrefix(sender) + me.davidml16.acubelets.localization.Text.ui("F36afb186d830")));
                    return false;
                }
            }
        } else {

            try {

                main.getDatabaseHandler().hasName(player, name -> {

                    if(name == null) {

                        main.getLanguageHandler().send(sender,"Admin.PlayerMissing");

                    } else {

                        if(args.length == 3) {

                            int finalAmount = amount[0];

                            CubeletsAPI.giveCubelet(player, id, 1, typeGived -> {

                                String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Give");
                                msg = msg.replaceAll("%amount%", Integer.toString(finalAmount));
                                msg = msg.replaceAll("%cubelet%",  typeGived.getName(sender instanceof org.bukkit.entity.Player view ? view : null));
                                msg = msg.replaceAll("%player%", name);
                                me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                            });

                        } else if(args.length == 4) {

                            amount[0] = Integer.parseInt(args[3]);

                            if(amount[0] > 0) {

                                int finalAmount = amount[0];

                                CubeletsAPI.giveCubelet(player, id, finalAmount, typeGived -> {

                                    String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Give");
                                    msg = msg.replaceAll("%amount%", Integer.toString(finalAmount));
                                    msg = msg.replaceAll("%cubelet%",  typeGived.getName(sender instanceof org.bukkit.entity.Player view ? view : null));
                                    msg = msg.replaceAll("%player%", name);
                                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                                });

                            } else {

                                main.getLanguageHandler().send(sender,"Admin.PositiveAmount");

                            }
                        }

                    }

                });

            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }

        }

        return true;

    }

}
