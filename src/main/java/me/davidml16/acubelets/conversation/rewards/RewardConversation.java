package me.davidml16.acubelets.conversation.rewards;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.CommonPrompts;
import me.davidml16.acubelets.menus.admin.rewards.RewardsMenu;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class RewardConversation implements ConversationAbandonedListener, CommonPrompts {

    private final Main main;

    public RewardConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType cubeletType) {

        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("cubeletType", cubeletType);

        conversation.getContext().setSessionData("bypassDuplication", false);



        return conversation;

    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) {
        return getConversation(paramPlayer, null);
    }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {
    }

    private boolean rewardsIdExist(CubeletType cubeletType, String rewardID) {
        for (Reward reward : cubeletType.getAllRewards()) {
            if (reward.getId().equalsIgnoreCase(rewardID)) return true;
        }
        return false;
    }

    public class RewardMenuOptions extends FixedSetPrompt {
        RewardMenuOptions() {
            super("1", "2", "3", "4", "5", "6");
        }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CubeletType cubeletType = (CubeletType) param1ConversationContext.getSessionData("cubeletType");
            Player p = (Player) param1ConversationContext.getSessionData("player");

            switch (param1String) {
                case "1":
                    return new UncoloredStringPrompt(main, this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F10c846bee8b3"), "rewardName");
                case "2":
                    return new CommonStringPrompt(main, this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("Fe4996b9834cd") + cubeletType.getRaritiesIDs() + "\n\n ", "rewardRarity");
                case "3":
                    ItemStack itemHand = p.getInventory().getItemInHand();
                    if (itemHand == null || itemHand.getType() == Material.AIR) {
                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F737b1f990d19"));
                        Sounds.playSound(p, p.getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                        return this;
                    }
                    param1ConversationContext.setSessionData("rewardIcon", itemHand.clone());
                    me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.GREEN + me.davidml16.acubelets.localization.Text.ui("F86182113e4e1"));
                    Sounds.playSound(p, p.getLocation(), Sounds.MySound.CLICK, 10, 2);
                    return this;

                case "4": // Toggle Bypass Duplication
                    boolean currentBypass = (boolean) param1ConversationContext.getSessionData("bypassDuplication");
                    param1ConversationContext.setSessionData("bypassDuplication", !currentBypass);
                    Sounds.playSound(p, p.getLocation(), Sounds.MySound.CLICK, 10, 2);
                    return this;

                case "5": // Save
                    if (param1ConversationContext.getSessionData("rewardName") != null
                            && param1ConversationContext.getSessionData("rewardRarity") != null
                            && param1ConversationContext.getSessionData("rewardIcon") != null) {

                        if (cubeletType.getRarities().containsKey((String) param1ConversationContext.getSessionData("rewardRarity"))) {
                            String rewardID = "reward_" + cubeletType.getAllRewards().size();
                            String rewardName = (String) param1ConversationContext.getSessionData("rewardName");
                            String rewardRarity = (String) param1ConversationContext.getSessionData("rewardRarity");
                            ItemStack rewardIcon = (ItemStack) param1ConversationContext.getSessionData("rewardIcon");
                            boolean bypass = (boolean) param1ConversationContext.getSessionData("bypassDuplication");

                            Reward reward = new Reward(rewardID, rewardName, cubeletType.getRarities().get(rewardRarity), rewardIcon.clone(), cubeletType);

                            reward.setBypassDuplicationSystem(bypass);

                            cubeletType.addReward(rewardRarity, reward);
                            cubeletType.saveType();

                            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                    + me.davidml16.acubelets.localization.Text.ui("F72f91b2bea8b") + reward.getId() + me.davidml16.acubelets.localization.Text.ui("Fb938c2b1cd34") + cubeletType.getId()));

                            Sounds.playSound(p, p.getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);
                            main.getMenuHandler().reloadAllMenus(RewardsMenu.class);

                            RewardsMenu rewardsMenu = new RewardsMenu(main, p);
                            rewardsMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, cubeletType.getId());
                            rewardsMenu.open();
                            main.getConversationHandler().removeConversation(p);

                            return Prompt.END_OF_CONVERSATION;
                        } else {
                            return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fb98c2da45bd7"));
                        }
                    } else {
                        return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fabfb09884279"));
                    }
                case "6":
                    return new ConfirmExitPrompt(main, this);
            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            StringBuilder cadena = new StringBuilder();
            cadena.append(ChatColor.GOLD).append(ChatColor.BOLD).append(me.davidml16.acubelets.localization.Text.ui("Fca61687a4bc3"));
            cadena.append(ChatColor.GREEN).append(" \n");

            if (param1ConversationContext.getSessionData("rewardName") == null) {
                cadena.append(ChatColor.RED).append("    1 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("F9f7fa413524c")).append(ChatColor.RED).append(me.davidml16.acubelets.localization.Text.ui("Unset")).append(ChatColor.GRAY).append(")\n");
            } else {
                cadena.append(ChatColor.GREEN).append("    1 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("F9f7fa413524c")).append(ChatColor.YELLOW).append(param1ConversationContext.getSessionData("rewardName")).append(ChatColor.GRAY).append(")\n");
            }

            if (param1ConversationContext.getSessionData("rewardRarity") == null) {
                cadena.append(ChatColor.RED).append("    2 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("Fc2a99c94b610")).append(ChatColor.RED).append(me.davidml16.acubelets.localization.Text.ui("Unset")).append(ChatColor.GRAY).append(")\n");
            } else {
                cadena.append(ChatColor.GREEN).append("    2 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("Fc2a99c94b610")).append(ChatColor.YELLOW).append(ChatColor.translateAlternateColorCodes('&', (String) param1ConversationContext.getSessionData("rewardRarity"))).append(ChatColor.GRAY).append(")\n");
            }

            if (param1ConversationContext.getSessionData("rewardIcon") == null) {
                cadena.append(ChatColor.RED).append("    3 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("Fc1d1cdc34726")).append(ChatColor.RED).append(me.davidml16.acubelets.localization.Text.ui("Unset")).append(ChatColor.GRAY).append(")\n");
            } else {
                ItemStack icon = (ItemStack) param1ConversationContext.getSessionData("rewardIcon");
                cadena.append(ChatColor.GREEN).append("    3 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("Fc1d1cdc34726")).append(ChatColor.YELLOW).append(icon.getType().name()).append(ChatColor.GRAY).append(")\n");
            }

            boolean bypass = (boolean) param1ConversationContext.getSessionData("bypassDuplication");
            cadena.append(ChatColor.GREEN).append("    4 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("F171a72ab3353"))
                    .append(bypass ? ChatColor.GREEN + me.davidml16.acubelets.localization.Text.ui("BooleanTrue") : ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("BooleanFalse")).append("\n");

            cadena.append(ChatColor.GREEN).append("    5 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("F487971bd6e6d"));
            cadena.append(ChatColor.GREEN).append("    6 ").append(ChatColor.GRAY).append(me.davidml16.acubelets.localization.Text.ui("F5bc54a955f57"));
            cadena.append(ChatColor.GREEN).append(" \n");
            cadena.append(ChatColor.GOLD).append(ChatColor.YELLOW).append(me.davidml16.acubelets.localization.Text.ui("F4008b329a915"));

            return cadena.toString();
        }
    }
}