package me.davidml16.acubelets.conversation;

import me.davidml16.acubelets.utils.ComponentItems;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.type.TypeSettingsMenu;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.ItemStack64;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class TypeKeyConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public TypeKeyConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType type) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RenameMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("type", type);
        conversation.getContext().setSessionData("typeKey", type.getKey());



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) { return getConversation(paramPlayer, null); }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RenameMenuOptions extends FixedSetPrompt {
        RenameMenuOptions() { super("1", "2"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CubeletType type = (CubeletType) param1ConversationContext.getSessionData("type");
            Player player = (Player) param1ConversationContext.getSessionData("player");
            switch (param1String) {
                case "1":
                    Player p = (Player) param1ConversationContext.getSessionData("player");
                    ItemStack itemHand = p.getInventory().getItemInHand();

                    if(itemHand == null || itemHand.getType() == Material.AIR) {
                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F737b1f990d19"));
                        Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                        return this;
                    }

                    param1ConversationContext.setSessionData("typeKey", itemHand);
                    me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),
                            ChatColor.GREEN + me.davidml16.acubelets.localization.Text.ui("F5f86377a0a1c"));
                    Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                            ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);

                    return this;
                case "2":
                    ItemStack key = (ItemStack) param1ConversationContext.getSessionData("typeKey");

                    type.setKey(key);

                    FileConfiguration config = main.getCubeletTypesHandler().getConfig(type.getId());

                    config.set("type.key", null);

                    if(!main.isSetting("SerializeBase64"))
                        ComponentItems.serialize(key, Utils.getConfigurationSection(config, "type.key"));
                    else
                        config.set("type.key", ItemStack64.itemStackToBase64(key));

                    main.getCubeletTypesHandler().saveConfig(type.getId());

                    me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                            + me.davidml16.acubelets.localization.Text.ui("Fd259e0729a16") + type.getId() + me.davidml16.acubelets.localization.Text.ui("F57f90207fed7")));
                    Sounds.playSound(player, player.getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                    main.getMenuHandler().reloadAllMenus(TypeSettingsMenu.class);

                    TypeSettingsMenu typeSettingsMenu = new TypeSettingsMenu(main, player);
                    typeSettingsMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, type.getId());
                    typeSettingsMenu.open();

                    main.getConversationHandler().removeConversation(player);

                    return Prompt.END_OF_CONVERSATION;

            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("F63ec55103a2c");
            cadena += ChatColor.GREEN + " \n";

            if (param1ConversationContext.getSessionData("typeKey") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Ff56d68cb0d4e") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                ItemStack key = (ItemStack) param1ConversationContext.getSessionData("typeKey");
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fd1363e977b4b") + ChatColor.YELLOW + key.getType().name() + ChatColor.GRAY + ")\n";
            }

            cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fcb7c863f2d01");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GOLD + "" + ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F4008b329a915");
            cadena += ChatColor.GREEN + " \n";
            return cadena;
        }
    }

}