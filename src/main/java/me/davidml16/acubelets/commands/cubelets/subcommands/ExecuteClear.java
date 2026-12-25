package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.player.CubeletsMenu;
import me.davidml16.acubelets.menus.player.LootHistoryMenu;
import me.davidml16.acubelets.menus.player.crafting.CraftingMenu;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.UUID;

public class ExecuteClear {

    private Main main;
    public ExecuteClear(Main main) {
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
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " clear [player]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return true;
        }

        String player = args[1];

        try {

            main.getDatabaseHandler().hasName(player, name -> {

                if(name == null) {

                    main.getLanguageHandler().send(sender,"Admin.PlayerMissing");

                } else {

                    try{
                        main.getDatabaseHandler().getPlayerUUID(player,result->{
                            UUID uuid=UUID.fromString(result);
                            if(main.getCubeletOpenHandler().isPending(uuid)||main.getCubeletCraftingHandler().isPending(uuid)){main.getLanguageHandler().send(sender,"Admin.TransactionBusy");return;}
                            main.getDatabaseHandler().clearPlayerCasesAndHistory(uuid).whenComplete((ok,error)->{
                                if(error!=null||!Boolean.TRUE.equals(ok)){main.getLanguageHandler().send(sender,"Admin.TransactionFailed");return;}

                                Player online=Bukkit.getPlayer(uuid);if(online!=null)RegionTasks.entity(main,online,()->{
                                    main.getMenuHandler().reloadAllMenus(online,CubeletsMenu.class);main.getMenuHandler().reloadAllMenus(online,CraftingMenu.class);main.getMenuHandler().reloadAllMenus(online,LootHistoryMenu.class);main.getHologramImplementation().reloadHolograms(online);
                                });
                                me.davidml16.acubelets.localization.Text.send(sender,main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.Clear").replace("%player%",name));
                            });
                        });
                    }catch(SQLException error){main.getLanguageHandler().send(sender,"Admin.TransactionFailed");}

                }

            });

        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }

        return true;
    }

}
