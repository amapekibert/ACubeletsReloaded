package me.davidml16.acubelets.conversation.rarities;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.CommonPrompts;
import me.davidml16.acubelets.menus.admin.rewards.RaritiesMenu;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.objects.Rarity;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;

public class RarityConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public RarityConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType cubeletType) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("cubeletType", cubeletType);



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) { return getConversation(paramPlayer, null); }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RewardMenuOptions extends FixedSetPrompt {
        RewardMenuOptions() { super("1", "2", "3", "4", "5", "6"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CubeletType cubeletType = (CubeletType) param1ConversationContext.getSessionData("cubeletType");
            switch (param1String) {
                case "1":
                    return new CommonStringPrompt(main, this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F750a981617ee"), "rarityID");
                case "2":
                    return new CommonStringPrompt(main, this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("Ff42c779d6c13"), "rarityName");
                case "3":
                    return new NumericRangePrompt(main, this, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F34615e03a73b"), "rarityChance", Double.valueOf(0), Double.valueOf(100));
                case "4":
                    return new DuplicateRangeStringPrompt(main, this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F2b221e9f5cba"), "rarityDuplicate");
                case "5":
                    if(param1ConversationContext.getSessionData("rarityID") != null
                            && param1ConversationContext.getSessionData("rarityName") != null
                            && param1ConversationContext.getSessionData("rarityChance") != null
                            && param1ConversationContext.getSessionData("rarityDuplicate") != null) {
                        if (!rarityIdExist(cubeletType, (String) param1ConversationContext.getSessionData("rarityID"))) {
                            String rarityID = (String) param1ConversationContext.getSessionData("rarityID");
                            String rarityName = (String) param1ConversationContext.getSessionData("rarityName");
                            double rarityChance = (Double) param1ConversationContext.getSessionData("rarityChance");
                            String rarityDuplicate = (String) param1ConversationContext.getSessionData("rarityDuplicate");

                            Rarity rarity = new Rarity(rarityID, rarityName, rarityChance, rarityDuplicate);
                            cubeletType.getRarities().put(rarityID, rarity);
                            cubeletType.saveType();

                            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                    + me.davidml16.acubelets.localization.Text.ui("Fe957471442da") + rarity.getId() + me.davidml16.acubelets.localization.Text.ui("Fc6646708381e") + cubeletType.getId()));

                            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                            main.getMenuHandler().reloadAllMenus(RaritiesMenu.class);

                            Player player = (Player) param1ConversationContext.getSessionData("player");

                            RaritiesMenu raritiesMenu = new RaritiesMenu(main, player);
                            raritiesMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, cubeletType.getId());
                            raritiesMenu.open();

                            main.getConversationHandler().removeConversation(player);

                            return Prompt.END_OF_CONVERSATION;

                        } else {
                            return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F7eaa2a97a69c"));
                        }
                    } else {
                        return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fd2f8f6449928"));
                    }
                case "6":
                    return new ConfirmExitPrompt(main, this);
            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("Fdbf72ab10396");
            cadena += ChatColor.GREEN + " \n";
            if (param1ConversationContext.getSessionData("rarityID") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fe50341135bbc") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fe50341135bbc") + ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', (String)param1ConversationContext.getSessionData("rarityID")) + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("rarityName") == null) {
                cadena += ChatColor.RED + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F2c21fba7cea7") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F2c21fba7cea7") + ChatColor.YELLOW + param1ConversationContext.getSessionData("rarityName") + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("rarityChance") == null) {
                cadena += ChatColor.RED + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fecf722e73325") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fecf722e73325") + ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', String.valueOf((Double) param1ConversationContext.getSessionData("rarityChance"))) + "%" + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("rarityDuplicate") == null) {
                cadena += ChatColor.RED + "    4 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F3bc528453daa") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    4 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F3bc528453daa") + ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', String.valueOf(param1ConversationContext.getSessionData("rarityDuplicate"))) + ChatColor.GRAY + ")\n";
            }

            cadena += ChatColor.GREEN + "    5 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F487971bd6e6d");
            cadena += ChatColor.GREEN + "    6 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F5bc54a955f57");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GOLD + "" + ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F4008b329a915");
            cadena += ChatColor.GREEN + " \n";
            return cadena;
        }
    }

    private boolean rarityIdExist(CubeletType cubeletType, String rarityID) {
        return cubeletType.getRarities().containsKey(rarityID);
    }
}