package me.davidml16.acubelets.commands.cubelets.subcommands;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.AnimationsMenu;
import me.davidml16.acubelets.menus.admin.rewards.RaritiesMenu;
import me.davidml16.acubelets.menus.admin.rewards.RewardsMenu;
import me.davidml16.acubelets.menus.admin.type.TypeConfigMenu;
import me.davidml16.acubelets.menus.admin.type.TypeListMenu;
import me.davidml16.acubelets.menus.player.CubeletsMenu;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

public class ExecuteType {

    private List<String> templates;

    private Main main;
    public ExecuteType(Main main) {
        this.main = main;
        this.templates = main.getTemplates();
    }

    public boolean executeCommand(CommandSender sender, String label, String[] args) {
        if(sender instanceof Player) {
            if (!main.playerHasPermission((Player) sender, "acubelets.admin")) {
                main.getLanguageHandler().send(sender,"Commands.NoPerms");
                return false;
            }
        }

        if(args.length == 1) {
            me.davidml16.acubelets.localization.Text.send(sender,"");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " type create [id] [name]");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " type remove [id]");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " type template [name]");
            main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " type list");
            me.davidml16.acubelets.localization.Text.send(sender,"");
            return false;
        }

        if(args[1].equalsIgnoreCase("list")) {
            if(sender instanceof Player)
                new TypeListMenu(main, (Player) sender).open();
            return true;
        } else if(args[1].equalsIgnoreCase("create")) {

             if (args.length <= 3) {
                main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " type create [id] [name]");
                return false;
            }

            String id = args[2].toLowerCase();

            StringBuilder name = new StringBuilder();
            for(int i = 3; i < args.length; i++) {
                name.append(args[i]).append(args.length - 1 > i ? " " : "");
            }

            if (id.equalsIgnoreCase("random")) {
                main.getLanguageHandler().send(sender,"Admin.TypeInvalid");
                return true;
            }

            if (main.getCubeletTypesHandler().typeExist(id)) {
                main.getLanguageHandler().send(sender,"Admin.TypeExists");
                return true;
            }

            if (!Character.isDigit(id.charAt(0))) {
                if (main.getCubeletTypesHandler().createType(id)) {
                    FileConfiguration config = main.getCubeletTypesHandler().getConfig(id);
                    config.set("type.name", name.toString());
                    config.set("type.animation", "animation1");
                    config.set("type.expiration", "2w");
                    config.set("type.icon.texture", "base64:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWYyMmI2YTNhMGYyNGJkZWVhYjJhNmFjZDliMWY1MmJiOTU5NGQ1ZjZiMWUyYzA1ZGRkYjIxOTQxMGM4In19fQ==");

                    List<String> description = main.getLanguageHandler().getMessageList(null,"TypeDefaults.Description");

                    config.set("type.description", description);

                    List<String> loreAvailable = main.getLanguageHandler().getMessageList(null,"TypeDefaults.Available");
                    config.set("type.lore.opening.available", loreAvailable);

                    List<String> loreExpired = main.getLanguageHandler().getMessageList(null,"TypeDefaults.Expired");
                    config.set("type.lore.opening.expired", loreExpired);
                    for(String locale:main.getLanguageHandler().availableLocales()){
                        config.set("type.translations."+locale+".description",main.getLanguageHandler().getMessageListForLocale(locale,"TypeDefaults.Description"));
                        config.set("type.translations."+locale+".key.name",main.getLanguageHandler().getMessageForLocale(locale,"TypeDefaults.KeyName").replace("%type%",name.toString()));
                        config.set("type.translations."+locale+".key.lore",main.getLanguageHandler().getMessageListForLocale(locale,"TypeDefaults.KeyLore"));
                        config.set("type.translations."+locale+".lore.opening.available",main.getLanguageHandler().getMessageListForLocale(locale,"TypeDefaults.Available"));
                        config.set("type.translations."+locale+".lore.opening.expired",main.getLanguageHandler().getMessageListForLocale(locale,"TypeDefaults.Expired"));
                    }

                    config.set("type.rarities", new ArrayList<>());
                    config.set("type.rewards", new ArrayList<>());
                    main.getCubeletTypesHandler().saveConfig(id);

                    main.getPluginHandler().reloadAll();

                    me.davidml16.acubelets.localization.Text.send(sender,main.getLanguageHandler().getMessage(sender,"Admin.TypeCreated").replace("%id%",id).replace("%name%",name));
                    return true;
                }
            } else {
                main.getLanguageHandler().send(sender,"Admin.InvalidCaseTypeId");
                return false;
            }
        } else if(args[1].equalsIgnoreCase("remove")) {
            if (args.length < 3) {
                main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " type remove [id]");
                return false;
            }

            String id = args[2].toLowerCase();

            if (!main.getCubeletTypesHandler().typeExist(id)) {
                main.getLanguageHandler().send(sender,"Admin.TypeMissing");
                return true;
            }

            if(main.getCubeletOpenHandler().hasPending()||main.getCubeletCraftingHandler().hasPending()||!main.getAnimationHandler().getTasks().isEmpty()){main.getLanguageHandler().send(sender,"Admin.ReloadBusy");return false;}
            if (!Character.isDigit(id.charAt(0))) {

                if (main.getCubeletTypesHandler().removeType(id)) {

                    for(Player p : Bukkit.getServer().getOnlinePlayers()) {
                        me.davidml16.acubelets.utils.RegionTasks.entity(main,p,()->{
                        if(main.getMenuHandler().hasOpenedMenu(p, CubeletsMenu.class)) p.closeInventory();
                        if(main.getMenuHandler().hasOpenedMenu(p, TypeConfigMenu.class)) p.closeInventory();
                        if(main.getMenuHandler().hasOpenedMenu(p, RewardsMenu.class)) p.closeInventory();
                        if(main.getMenuHandler().hasOpenedMenu(p, RaritiesMenu.class)) p.closeInventory();
                        if(main.getMenuHandler().hasOpenedMenu(p, AnimationsMenu.class)) p.closeInventory();
                        });
                    }

                    main.getCubeletTypesHandler().getTypes().remove(id);

                    main.getDatabaseHandler().removeCubelet(id);

                    for(Player p : Bukkit.getServer().getOnlinePlayers()) {

                        var profile=main.getPlayerDataHandler().getData(p);if(profile!=null)profile.getCubelets().removeIf(cubelet -> cubelet.getType().equalsIgnoreCase(id));

                    }

                    me.davidml16.acubelets.localization.Text.send(sender,main.getLanguageHandler().getMessage(sender,"Admin.TypeRemoved").replace("%id%",id));
                    return true;

                }
            } else {
                main.getLanguageHandler().send(sender,"Admin.InvalidCaseTypeId");
                return false;
            }
        } else if(args[1].equalsIgnoreCase("template")) {
            if (args.length < 3) {
                me.davidml16.acubelets.localization.Text.send(sender,"");
                main.getLanguageHandler().sendArgs(sender,"Admin.Usage",label + " type template [name]");
                me.davidml16.acubelets.localization.Text.send(sender,"");
                me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(me.davidml16.acubelets.localization.Text.ui("F408410f8dd00") + templates));
                me.davidml16.acubelets.localization.Text.send(sender,"");
                return false;
            }

            String template = args[2].toLowerCase();

            if(!template.equalsIgnoreCase("*")) {

                if (!templates.contains(template.toLowerCase())) {
                    me.davidml16.acubelets.localization.Text.send(sender,"");
                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fb7d80f641bc3")));
                    me.davidml16.acubelets.localization.Text.send(sender,"");
                    me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(me.davidml16.acubelets.localization.Text.ui("F408410f8dd00") + templates));
                    me.davidml16.acubelets.localization.Text.send(sender,"");
                    return false;
                }

                me.davidml16.acubelets.localization.Text.send(sender,"");
                donwloadTemplate(sender, template);
                me.davidml16.acubelets.localization.Text.send(sender,"");
                me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(me.davidml16.acubelets.localization.Text.ui("F68b694a8e7ed") + label + me.davidml16.acubelets.localization.Text.ui("F2d626574a451")));
                me.davidml16.acubelets.localization.Text.send(sender,"");


            } else {

                me.davidml16.acubelets.localization.Text.send(sender,"");
                for(String temp : templates) donwloadTemplate(sender, temp);
                me.davidml16.acubelets.localization.Text.send(sender,"");
                me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(me.davidml16.acubelets.localization.Text.ui("F68b694a8e7ed") + label + me.davidml16.acubelets.localization.Text.ui("F2d626574a451")));
                me.davidml16.acubelets.localization.Text.send(sender,"");

            }

        }
        return true;
    }

    public void donwloadTemplate(CommandSender sender, String template) {
        File file = new File(main.getDataFolder() + "/types/" + template + ".yml");

        if(file.exists())
            file.delete();

        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);

        Map<String, Object> msgDefaults = new LinkedHashMap<String, Object>();

        InputStreamReader input = new InputStreamReader(main.getResource("type_templates/" + template + ".yml"));
        FileConfiguration data = YamlConfiguration.loadConfiguration(input);

        for(String key : data.getKeys(true)) {
            if(!(data.get(key) instanceof MemorySection)) {
                msgDefaults.put(key, data.get(key));
            }
        }

        for (String key : msgDefaults.keySet()) {
            if (!cfg.isSet(key)) {
                cfg.set(key, msgDefaults.get(key));
            }
        }

        for(String key : cfg.getKeys(true)) {
            if(!(cfg.get(key) instanceof MemorySection)) {
                if (!data.isSet(key)) {
                    cfg.set(key, null);
                }
            }
        }

        try {
            cfg.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }

        me.davidml16.acubelets.localization.Text.send(sender,Utils.translate(me.davidml16.acubelets.localization.Text.ui("F1d875b5674aa") + template + me.davidml16.acubelets.localization.Text.ui("F925d785bcdd5")));

    }

}
