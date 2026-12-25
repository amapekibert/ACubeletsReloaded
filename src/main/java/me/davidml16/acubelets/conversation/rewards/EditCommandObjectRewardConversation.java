package me.davidml16.acubelets.conversation.rewards;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.CommonPrompts;
import me.davidml16.acubelets.menus.admin.rewards.EditRewardCommandsMenu;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.objects.rewards.CommandObject;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;

public class EditCommandObjectRewardConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public EditCommandObjectRewardConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType cubeletType, Reward reward, CommandObject commandObject) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("commandObject", commandObject);
        conversation.getContext().setSessionData("reward", reward);
        conversation.getContext().setSessionData("command", commandObject.getCommand());
        conversation.getContext().setSessionData("cubeletType", cubeletType);



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) { return getConversation(paramPlayer, null, null,null); }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RewardMenuOptions extends FixedSetPrompt {
        RewardMenuOptions() { super("1", "2", "3"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CubeletType cubeletType = (CubeletType) param1ConversationContext.getSessionData("cubeletType");
            switch (param1String) {
                case "1":
                    return new CommonStringPrompt(main,this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F3d6a746551ac"), "command");
                case "2":
                    if(param1ConversationContext.getSessionData("commandObject") != null) {
                        String rewardCommand = (String) param1ConversationContext.getSessionData("command");

                        CommandObject commandObject = (CommandObject) param1ConversationContext.getSessionData("commandObject");
                        commandObject.setCommand(rewardCommand);

                        cubeletType.saveType();

                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                + me.davidml16.acubelets.localization.Text.ui("Ff484cc6c820f") + commandObject.getId() + me.davidml16.acubelets.localization.Text.ui("F89aaa5abf8bb") + cubeletType.getId()));

                        Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                        Reward reward = (Reward) param1ConversationContext.getSessionData("reward");

                        main.getMenuHandler().reloadAllMenus(EditRewardCommandsMenu.class);

                        Player player = (Player) param1ConversationContext.getSessionData("player");

                        EditRewardCommandsMenu editRewardCommandsMenu = new EditRewardCommandsMenu(main, player);
                        editRewardCommandsMenu.setAttribute(Menu.AttrType.REWARD_ATTR, reward);
                        editRewardCommandsMenu.open();

                        main.getConversationHandler().removeConversation(player);

                        return Prompt.END_OF_CONVERSATION;

                    } else {
                        return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fb58fbf150591"));
                    }
                case "3":
                    return new ConfirmExitPrompt(main, this);
            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("F25ce0fdfde75");
            cadena += ChatColor.GREEN + " \n";

            if (param1ConversationContext.getSessionData("commandObject") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fe7e5d9191ea1") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fe7e5d9191ea1") + ChatColor.YELLOW + param1ConversationContext.getSessionData("command") + ChatColor.GRAY + ")\n";
            }

            cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F487971bd6e6d");
            cadena += ChatColor.GREEN + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F5bc54a955f57");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GOLD + "" + ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F4008b329a915");
            cadena += ChatColor.GREEN + " \n";
            return cadena;
        }
    }

}