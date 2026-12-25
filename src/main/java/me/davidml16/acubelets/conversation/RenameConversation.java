package me.davidml16.acubelets.conversation;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.type.TypeConfigMenu;
import me.davidml16.acubelets.menus.admin.type.TypeSettingsMenu;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;

public class RenameConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public RenameConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType type) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RenameMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("type", type);
        conversation.getContext().setSessionData("typeName", type.getName());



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
                    return new CommonStringPrompt(main, this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F0ac67918e791"), "typeName");
                case "2":
                    String name = (String) param1ConversationContext.getSessionData("typeName");
                    type.setName(name);
                    main.getCubeletTypesHandler().getConfig(type.getId()).set("type.name", name);
                    main.getCubeletTypesHandler().saveConfig(type.getId());
                    me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                            + me.davidml16.acubelets.localization.Text.ui("F414cf160ebd0") + type.getId() + me.davidml16.acubelets.localization.Text.ui("F57f90207fed7")));
                    Sounds.playSound(player, player.getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                    main.getMenuHandler().reloadAllMenus(TypeConfigMenu.class);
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
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("Fcf7b69e874a2");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fe3bb7b6873cf") + ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', (String)param1ConversationContext.getSessionData("typeName")) + ChatColor.GRAY + ")\n";
            cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fcb7c863f2d01");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GOLD + "" + ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F4008b329a915");
            cadena += ChatColor.GREEN + " \n";
            return cadena;
        }
    }

}