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

public class CommandObjectRewardConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public CommandObjectRewardConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType cubeletType, Reward reward) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("reward", reward);
        conversation.getContext().setSessionData("cubeletType", cubeletType);



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) { return getConversation(paramPlayer, null, null); }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RewardMenuOptions extends FixedSetPrompt {
        RewardMenuOptions() { super("1", "2", "3"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CubeletType cubeletType = (CubeletType) param1ConversationContext.getSessionData("cubeletType");
            switch (param1String) {
                case "1":
                    return new CommonStringPrompt(main,this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F25c5d619056f"), "rewardCommand");
                case "2":
                    if(param1ConversationContext.getSessionData("rewardCommand") != null) {
                        String rewardCommand = (String) param1ConversationContext.getSessionData("rewardCommand");

                        Reward reward = (Reward) param1ConversationContext.getSessionData("reward");
                        reward.getCommands().add(new CommandObject("command-" + reward.getCommands().size(), rewardCommand));

                        cubeletType.saveType();

                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                + me.davidml16.acubelets.localization.Text.ui("Fe1a8a6819f29") + reward.getId() + me.davidml16.acubelets.localization.Text.ui("Fa7871bb1b647") + cubeletType.getId()));

                        Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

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
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("F4269fe44378d");
            cadena += ChatColor.GREEN + " \n";

            if (param1ConversationContext.getSessionData("rewardCommand") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F1e85d70c07d5") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F1e85d70c07d5") + ChatColor.YELLOW + param1ConversationContext.getSessionData("rewardCommand") + ChatColor.GRAY + ")\n";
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