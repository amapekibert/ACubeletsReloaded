package me.davidml16.acubelets.conversation.rewards;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.CommonPrompts;
import me.davidml16.acubelets.menus.admin.rewards.EditRewardPermissionsMenu;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.objects.rewards.PermissionObject;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;

public class EditPermissionObjectRewardConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public EditPermissionObjectRewardConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType cubeletType, Reward reward, PermissionObject permissionObject) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("permissionObject", permissionObject);
        conversation.getContext().setSessionData("reward", reward);
        conversation.getContext().setSessionData("permission", permissionObject.getPermission());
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
                    return new CommonStringPrompt(main,this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("Ffe6412e86af1"), "permission");
                case "2":
                    if(param1ConversationContext.getSessionData("permissionObject") != null) {
                        String rewardPermission = (String) param1ConversationContext.getSessionData("permission");

                        PermissionObject permissionObject = (PermissionObject) param1ConversationContext.getSessionData("permissionObject");
                        permissionObject.setPermission(rewardPermission);

                        cubeletType.saveType();

                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                + me.davidml16.acubelets.localization.Text.ui("Ff484cc6c820f") + permissionObject.getId() + me.davidml16.acubelets.localization.Text.ui("F7e81cddf5d5e") + cubeletType.getId()));

                        Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                        Reward reward = (Reward) param1ConversationContext.getSessionData("reward");

                        main.getMenuHandler().reloadAllMenus(EditRewardPermissionsMenu.class);

                        Player player = (Player) param1ConversationContext.getSessionData("player");

                        EditRewardPermissionsMenu editRewardPermissionsMenu = new EditRewardPermissionsMenu(main, player);
                        editRewardPermissionsMenu.setAttribute(Menu.AttrType.REWARD_ATTR, reward);
                        editRewardPermissionsMenu.open();

                        main.getConversationHandler().removeConversation(player);

                        return Prompt.END_OF_CONVERSATION;

                    } else {
                        return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fd3b84445ab45"));
                    }
                case "3":
                    return new ConfirmExitPrompt(main, this);
            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("Fd72332c31de4");
            cadena += ChatColor.GREEN + " \n";

            if (param1ConversationContext.getSessionData("permissionObject") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F44ce783cc8d6") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F44ce783cc8d6") + ChatColor.YELLOW + param1ConversationContext.getSessionData("permission") + ChatColor.GRAY + ")\n";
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