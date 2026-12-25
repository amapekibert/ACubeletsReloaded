package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.EditMachineMenu;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class ExecuteBox {

    private Main main;
    public ExecuteBox(Main main) {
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
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " machine [create/remove/edit]");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return false;
        }

        if (args[1].equalsIgnoreCase("create")) {

            Block block = ((Player)sender).getTargetBlock(null, 5);

            if(block.getType().isBlock() && block.getType() != Material.AIR) {

                if (!main.getCubeletBoxHandler().getMachines().containsKey(block.getLocation())) {

                    org.bukkit.Location position=block.getLocation();
                    Player player=(Player)sender;
                    RegionTasks.region(main,position,()->{
                        Block owned=position.getBlock();
                        if(owned.getType().isAir()||main.getCubeletBoxHandler().getMachines().containsKey(position))return;
                        double height=Math.max(0.125,owned.getBoundingBox().getMaxY()-position.getBlockY());
                        main.getCubeletBoxHandler().createMachine(position,height);
                        RegionTasks.entity(main,player,()->{
                            Sounds.playSound(player,player.getLocation(),Sounds.MySound.ANVIL_USE,10,3);
                            main.getLanguageHandler().send(player,"Admin.MachineCreated");
                        });
                    });

                    return true;

                } else {

                    main.getLanguageHandler().send(sender,"Admin.MachineExists");

                    return false;

                }

            } else {

                main.getLanguageHandler().send(sender,"Admin.MachineBlock");

                return false;

            }
        }

        if (args[1].equalsIgnoreCase("remove")) {

            Block block = ((Player) sender).getTargetBlock(null, 5);

            if(block.getType().isBlock() && block.getType() != Material.AIR) {

                if (main.getCubeletBoxHandler().getMachines().containsKey(block.getLocation())) {

                    if(!main.getCubeletBoxHandler().removeMachine(block.getLocation())){main.getLanguageHandler().send(sender,"Admin.MachineBusy");return false;}

                    Sounds.playSound(((Player)sender), ((Player)sender).getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                    me.davidml16.acubelets.localization.Text.send(sender,main.getLanguageHandler().getMessage(sender,"Admin.MachineRemoved")
                        .replace("%x%",Integer.toString(block.getX())).replace("%y%",Integer.toString(block.getY())).replace("%z%",Integer.toString(block.getZ())));

                    return true;

                } else {

                    main.getLanguageHandler().send(sender,"Admin.MachineMissing");

                    return false;

                }

            } else {

                main.getLanguageHandler().send(sender,"Admin.MachineBlock");

                return false;

            }

        }

        if (args[1].equalsIgnoreCase("edit")) {

            Block block = ((Player) sender).getTargetBlock(null, 5);

            if(block.getType().isBlock() && block.getType() != Material.AIR) {

                if (main.getCubeletBoxHandler().getMachines().containsKey(block.getLocation())) {

                    EditMachineMenu editMachineMenu = new EditMachineMenu(main, (Player) sender);
                    editMachineMenu.setAttribute(Menu.AttrType.CUBELET_BOX_ATTR, main.getCubeletBoxHandler().getMachineByLocation(block.getLocation()));
                    editMachineMenu.open();

                    return true;

                } else {

                    main.getLanguageHandler().send(sender,"Admin.MachineMissing");

                    return false;

                }

            } else {

                main.getLanguageHandler().send(sender,"Admin.MachineBlock");

                return false;

            }

        }

        return true;
    }

}
