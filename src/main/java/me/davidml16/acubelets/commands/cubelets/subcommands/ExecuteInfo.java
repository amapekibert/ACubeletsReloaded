package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.objects.Cubelet;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;

public class ExecuteInfo {

    private Main main;
    public ExecuteInfo(Main main) {
        this.main = main;
    }

    public boolean executeCommand(CommandSender sender, String label, String[] args) {
        if(sender instanceof Player) {
            if (!main.playerHasPermission((Player) sender, "acubelets.admin")) {
                main.getLanguageHandler().send(sender,"Commands.NoPerms");
                return false;
            }
        }

        if (args.length == 1) {
            me.davidml16.acubelets.localization.Text.send(sender,"");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " info [player]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return true;
        }

        String player = args[1];

        try {

            main.getDatabaseHandler().hasName(player, name -> {

                if(name == null) {

                    main.getLanguageHandler().send(sender,"Admin.PlayerMissing");

                } else {

                    if(Bukkit.getPlayer(player) == null || main.getPlayerDataHandler().getData(Bukkit.getPlayer(player))==null) {

                        try {

                            main.getDatabaseHandler().getPlayerUUID(player, result -> {

                                UUID uuid = UUID.fromString(result);

                                me.davidml16.acubelets.localization.Text.send(sender,"");

                                main.getDatabaseHandler().getCubelets(uuid).thenAccept(list -> {

                                    if (list.size() == 0) {

                                        String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Info.NotHave");
                                        msg = msg.replaceAll("%player%", Matcher.quoteReplacement(name));
                                        me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                                    } else {

                                        String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Info.Have.Header");
                                        msg = msg.replaceAll("%player%", Matcher.quoteReplacement(name));
                                        me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                                        for (CubeletType type : main.getCubeletTypesHandler().getTypes().values()) {
                                            long amount = list.stream().filter(cubelet -> cubelet.getType().equalsIgnoreCase(type.getId())).count();
                                            if (amount > 0) {
                                                String msgList = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Info.Have.List");
                                                msgList = msgList.replaceAll("%player%", Matcher.quoteReplacement(name));
                                                msgList = msgList.replaceAll("%cubelet%", Matcher.quoteReplacement(type.getName(sender instanceof org.bukkit.entity.Player view ? view : null)));
                                                msgList = msgList.replaceAll("%amount%", Matcher.quoteReplacement(Long.toString(amount)));
                                                me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msgList));
                                            }
                                        }

                                        me.davidml16.acubelets.localization.Text.send(sender,"");

                                    }

                                });

                            });

                        } catch (SQLException throwables) {
                            throwables.printStackTrace();
                        }

                    } else {

                        Player target = Bukkit.getPlayer(player);

                        me.davidml16.acubelets.localization.Text.send(sender,"");

                        List<Cubelet> list = main.getPlayerDataHandler().getData(target).getCubelets();

                        if (list.size() == 0) {

                            String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Info.NotHave");
                            msg = msg.replaceAll("%player%", Matcher.quoteReplacement(name));
                            me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                        } else {

                            String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Info.Have.Header");
                            msg = msg.replaceAll("%player%", Matcher.quoteReplacement(name));
                            me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

                            for (CubeletType type : main.getCubeletTypesHandler().getTypes().values()) {
                                long amount = list.stream().filter(cubelet -> cubelet.getType().equalsIgnoreCase(type.getId())).count();
                                if (amount > 0) {
                                    String msgList = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Info.Have.List");
                                    msgList = msgList.replaceAll("%player%", Matcher.quoteReplacement(name));
                                    msgList = msgList.replaceAll("%cubelet%", Matcher.quoteReplacement(type.getName(sender instanceof org.bukkit.entity.Player view ? view : null)));
                                    msgList = msgList.replaceAll("%amount%", Matcher.quoteReplacement(Long.toString(amount)));
                                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msgList));
                                }
                            }

                            me.davidml16.acubelets.localization.Text.send(sender,"");

                        }


                    }

                }

            });

        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }

        return true;
    }

}
