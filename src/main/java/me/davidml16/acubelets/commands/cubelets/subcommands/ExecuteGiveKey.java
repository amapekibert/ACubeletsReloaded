package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ExecuteGiveKey {

    private Main main;
    public ExecuteGiveKey(Main main) {
        this.main = main;
    }

    public boolean executeCommand(CommandSender sender, String label, String[] args) {

        if(sender instanceof Player) {
            if (!main.playerHasPermission((Player) sender, "acubelets.admin")) {
                main.getLanguageHandler().send(sender,"Commands.NoPerms");
                return false;
            }
        }

        if(!main.isSetting("UseKeys")) return true;

        if (args.length == 1 || args.length == 2) {
            me.davidml16.acubelets.localization.Text.send(sender,"");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " givekey [player] [typeID] [amount]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return false;
        }

        String player = args[1];

        String id = args[2];
        if (!main.getCubeletTypesHandler().getTypes().containsKey(id)) {
            main.getLanguageHandler().send(sender,"Admin.MissingCaseType");
            return false;
        }

        int amount = 1;
        CubeletType cubeletType = main.getCubeletTypesHandler().getTypeBydId(id);

        if(player.equalsIgnoreCase("*") || player.equalsIgnoreCase("all")) {
            if(args.length == 3) {
                for(Player iterator : Bukkit.getOnlinePlayers()) {
                    giveKey(sender, iterator, cubeletType, amount);
                }
                return true;
            } else if(args.length == 4) {
                amount = Integer.parseInt(args[3]);
                if(amount > 0) {
                    for(Player iterator : Bukkit.getOnlinePlayers()) {
                        giveKey(sender, iterator, cubeletType, amount);
                    }
                    return true;
                } else {
                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(
                            main.getLanguageHandler().getPrefix(sender) + me.davidml16.acubelets.localization.Text.ui("F36afb186d830")));
                    return false;
                }
            }
        } else {

            Player target = Bukkit.getPlayer(player);
            if(target == null) {
                main.getLanguageHandler().sendArgs(sender,"Admin.PlayerOffline",player);
                return false;
            }

            if(args.length == 3) {
                giveKey(sender, target, cubeletType, amount);
                return true;
            } else if(args.length == 4) {
                amount = Integer.parseInt(args[3]);
                if(amount > 0) {
                    giveKey(sender, target, cubeletType, amount);
                    return true;
                } else {
                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(
                            main.getLanguageHandler().getPrefix(sender) + me.davidml16.acubelets.localization.Text.ui("F36afb186d830")));
                    return false;
                }
            }
        }


        return true;
    }

    private void giveKey(CommandSender sender, Player target, CubeletType cubeletType, int amount) {

        me.davidml16.acubelets.utils.RegionTasks.entity(main,target,()->{
        ItemStack key = cubeletType.getKeyNBT(target);
        for(int remaining=amount;remaining>0;){
            ItemStack stack=key.clone();int count=Math.min(remaining,stack.getMaxStackSize());stack.setAmount(count);remaining-=count;
            for(ItemStack overflow:target.getInventory().addItem(stack).values())target.getWorld().dropItemNaturally(target.getLocation(),overflow);
        }

        String msg = main.getLanguageHandler().getMessage(sender,"Commands.Cubelets.GiveKey.Give");
        msg = msg.replaceAll("%amount%", Integer.toString(amount));
        msg = msg.replace("%cubelet%", cubeletType.getName(sender instanceof Player p ? p : null));
        msg = msg.replaceAll("%player%", target.getName());
        me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(msg));

        String msgReceived = main.getLanguageHandler().getMessage(target,"Commands.Cubelets.GiveKey.Received");
        msgReceived = msgReceived.replaceAll("%amount%", Integer.toString(amount));
        msgReceived = msgReceived.replace("%cubelet%", cubeletType.getName(target));
        me.davidml16.acubelets.localization.Text.send(target,Utils.translate(msgReceived));
        });

    }

}
