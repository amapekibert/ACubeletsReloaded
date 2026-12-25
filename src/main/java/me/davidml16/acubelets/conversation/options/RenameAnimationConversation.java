package me.davidml16.acubelets.conversation.options;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.AnimationSettings;
import me.davidml16.acubelets.conversation.CommonPrompts;
import me.davidml16.acubelets.menus.admin.options.OptionsAnimationsMenu;
import me.davidml16.acubelets.objects.Menu;
import org.bukkit.ChatColor;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;

public class RenameAnimationConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public RenameAnimationConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, AnimationSettings animationSettings) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RenameMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("animationSettings", animationSettings);
        conversation.getContext().setSessionData("animationName", animationSettings.getDisplayName());



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) { return getConversation(paramPlayer, null); }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RenameMenuOptions extends FixedSetPrompt {
        RenameMenuOptions() { super("1", "2"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {

            AnimationSettings animationSettings = (AnimationSettings) param1ConversationContext.getSessionData("animationSettings");
            Player player = (Player) param1ConversationContext.getSessionData("player");

            switch (param1String) {

                case "1":

                    return new CommonStringPrompt(main, this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F96d96007d1cf"), "animationName");

                case "2":

                    String name = (String) param1ConversationContext.getSessionData("animationName");
                    animationSettings.setDisplayName(name);

                    main.getAnimationHandler().saveAnimations();

                    main.getMenuHandler().reloadAllMenus(OptionsAnimationsMenu.class);

                    OptionsAnimationsMenu optionsAnimationsMenu = new OptionsAnimationsMenu(main, player);
                    optionsAnimationsMenu.setAttribute(Menu.AttrType.ANIMATION_SETTINGS_ATTR, animationSettings);
                    optionsAnimationsMenu.open();

                    main.getConversationHandler().removeConversation(player);

                    return Prompt.END_OF_CONVERSATION;

            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {

            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("F70a86b848393");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F8aaafd8059a3") + ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', (String) param1ConversationContext.getSessionData("animationName")) + ChatColor.GRAY + ")\n";
            cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fcb7c863f2d01");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GOLD + "" + ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F4008b329a915");
            cadena += ChatColor.GREEN + " \n";

            return cadena;

        }
    }

}