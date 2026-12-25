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

public class EditRewardConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public EditRewardConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType cubeletType, Reward reward) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("cubeletType", cubeletType);

        conversation.getContext().setSessionData("rewardID", reward.getId());
        conversation.getContext().setSessionData("rewardName", reward.getName());
        conversation.getContext().setSessionData("rewardRarity", reward.getRarity().getId());
        conversation.getContext().setSessionData("rewardIcon", reward.getIcon());
        conversation.getContext().setSessionData("bypassDuplication", reward.isBypassDuplicationSystem());



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) { return getConversation(paramPlayer, null, null); }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RewardMenuOptions extends FixedSetPrompt {
        RewardMenuOptions() { super("1", "2", "3", "4", "5", "6"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CubeletType cubeletType = (CubeletType) param1ConversationContext.getSessionData("cubeletType");
            switch (param1String) {
                case "1":
                    return new UncoloredStringPrompt(main, this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F1c89e578557b"), "rewardName");
                case "2":
                    return new CommonStringPrompt(main,this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F960c05b42b37") + cubeletType.getRaritiesIDs() + "\n\n ", "rewardRarity");
                case "3":
                     Player p = (Player) param1ConversationContext.getSessionData("player");
                     ItemStack itemHand = p.getInventory().getItemInHand();

                    if(itemHand == null || itemHand.getType() == Material.AIR) {
                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F737b1f990d19"));
                        Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                        return this;
                    }

                    param1ConversationContext.setSessionData("rewardIcon", itemHand);
                    me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),
                            ChatColor.GREEN + me.davidml16.acubelets.localization.Text.ui("F86182113e4e1"));
                    Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                            ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);

                    return this;
                case "4":
                    return new BooleanPrompt(main,this, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F9ca5c97fe349") + "\n\n ", "bypassDuplication");
                case "5":
                    if(param1ConversationContext.getSessionData("rewardName") != null
                            && param1ConversationContext.getSessionData("rewardRarity") != null
                            && param1ConversationContext.getSessionData("rewardIcon") != null) {
                        if(cubeletType.getRarities().containsKey((String) param1ConversationContext.getSessionData("rewardRarity"))) {
                            if (rewardsIdExist(cubeletType, (String) param1ConversationContext.getSessionData("rewardID"))) {
                                String rewardID = (String) param1ConversationContext.getSessionData("rewardID");
                                String rewardName = (String) param1ConversationContext.getSessionData("rewardName");
                                String rewardRarity = (String) param1ConversationContext.getSessionData("rewardRarity");
                                boolean bypassDuplication = (boolean) param1ConversationContext.getSessionData("bypassDuplication");
                                ItemStack rewardIcon = (ItemStack) param1ConversationContext.getSessionData("rewardIcon");

                                Reward permissionReward = cubeletType.getReward(rewardID);
                                permissionReward.setName(rewardName);
                                permissionReward.setRarity(cubeletType.getRarities().get(rewardRarity));
                                permissionReward.setIcon(rewardIcon.clone());
                                permissionReward.setBypassDuplicationSystem(bypassDuplication);

                                cubeletType.saveType();

                                main.getCubeletRewardHandler().loadReward(cubeletType);

                                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                        + me.davidml16.acubelets.localization.Text.ui("Fb0d38a5ee24f") + permissionReward.getId() + me.davidml16.acubelets.localization.Text.ui("Ff9668111eda6") + cubeletType.getId()));

                                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                                main.getMenuHandler().reloadAllMenus(RewardsMenu.class);

                                Player player = (Player) param1ConversationContext.getSessionData("player");

                                RewardsMenu rewardsMenu = new RewardsMenu(main, player);
                                rewardsMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, cubeletType.getId());
                                rewardsMenu.open();

                                main.getConversationHandler().removeConversation(player);

                                return Prompt.END_OF_CONVERSATION;

                            } else {
                                main.getConversationHandler().removeConversation((Player) param1ConversationContext.getSessionData("player"));
                                return Prompt.END_OF_CONVERSATION;
                            }
                        } else {
                            return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fb98c2da45bd7"));
                        }
                    } else {
                        return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F75c9b9bd9ecc"));
                    }
                case "6":
                    return new ConfirmExitPrompt(main, this);
            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("Faa7e73329fdd");
            cadena += ChatColor.GREEN + " \n";
            if (param1ConversationContext.getSessionData("rewardName") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Ff0548cd54317") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Ff0548cd54317") + ChatColor.YELLOW + param1ConversationContext.getSessionData("rewardName") + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("rewardRarity") == null) {
                cadena += ChatColor.RED + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F3c3f996eb190") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F3c3f996eb190") + ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', (String)param1ConversationContext.getSessionData("rewardRarity")) + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("rewardIcon") == null) {
                cadena += ChatColor.RED + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Ff56d68cb0d4e") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                ItemStack icon = (ItemStack) param1ConversationContext.getSessionData("rewardIcon");
                cadena += ChatColor.GREEN + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Ff56d68cb0d4e") + ChatColor.YELLOW + icon.getType().name() + ChatColor.GRAY + ")\n";
            }

            cadena += ChatColor.GREEN + "    4 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F47d5f615db20") + ChatColor.YELLOW + (boolean) param1ConversationContext.getSessionData("bypassDuplication") + ChatColor.GRAY + ")\n";

            cadena += ChatColor.GREEN + "    5 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F487971bd6e6d");
            cadena += ChatColor.GREEN + "    6 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F5bc54a955f57");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GOLD + "" + ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F4008b329a915");
            cadena += ChatColor.GREEN + " \n";
            return cadena;
        }
    }

    private boolean rewardsIdExist(CubeletType cubeletType, String rewardID) {
        for(Reward reward : cubeletType.getAllRewards()) {
            if(reward.getId().equalsIgnoreCase(rewardID)) return true;
        }
        return false;
    }
}