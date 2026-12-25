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

public class EditRarityConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public EditRarityConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType cubeletType, Rarity rarity) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("cubeletType", cubeletType);
        conversation.getContext().setSessionData("rarity", rarity);
        conversation.getContext().setSessionData("rarityID", rarity.getId());
        conversation.getContext().setSessionData("rarityName", rarity.getName());
        conversation.getContext().setSessionData("rarityChance", rarity.getChance());
        conversation.getContext().setSessionData("rarityDuplicate", rarity.getDuplicatePointsRange());



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) { return getConversation(paramPlayer, null, null); }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RewardMenuOptions extends FixedSetPrompt {
        RewardMenuOptions() { super("1", "2", "3", "4", "5"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CubeletType cubeletType = (CubeletType) param1ConversationContext.getSessionData("cubeletType");
            switch (param1String) {
                case "1":
                    return new CommonStringPrompt(main, this, true, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("Facb74ce9b91d"), "rarityName");
                case "2":
                    return new NumericRangePrompt(main, this, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F267f88e44eaa"), "rarityChance", Double.valueOf(0), Double.valueOf(100));
                case "3":
                    return new DuplicateRangeStringPrompt(main, this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F2ef60acef806"), "rarityDuplicate");
                case "4":
                    if(param1ConversationContext.getSessionData("rarityID") != null
                            && param1ConversationContext.getSessionData("rarityName") != null
                            && param1ConversationContext.getSessionData("rarityChance") != null
                            && param1ConversationContext.getSessionData("rarityDuplicate") != null) {
                        if (rarityIdExist(cubeletType, (String) param1ConversationContext.getSessionData("rarityID"))) {
                            String rarityID = (String) param1ConversationContext.getSessionData("rarityID");
                            String rarityName = (String) param1ConversationContext.getSessionData("rarityName");
                            double rarityChance = (Double) param1ConversationContext.getSessionData("rarityChance");
                            String rarityDuplicate = (String) param1ConversationContext.getSessionData("rarityDuplicate");

                            Rarity rarity = (Rarity) param1ConversationContext.getSessionData("rarity");
                            rarity.setName(rarityName);
                            rarity.setChance(rarityChance);
                            rarity.setDuplicatePointsRange(rarityDuplicate);
                            cubeletType.saveType();

                            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                    + me.davidml16.acubelets.localization.Text.ui("F3fd266351f96") + rarity.getId() + me.davidml16.acubelets.localization.Text.ui("F025d91990494") + cubeletType.getId()));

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
                            main.getConversationHandler().removeConversation((Player) param1ConversationContext.getSessionData("player"));
                            return Prompt.END_OF_CONVERSATION;
                        }
                    } else {
                        return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fd2f8f6449928"));
                    }
                case "5":
                    return new ConfirmExitPrompt(main, this);
            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("Ffde9b7e7951f");
            cadena += ChatColor.GREEN + " \n";

            if (param1ConversationContext.getSessionData("rarityName") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fb85e504c1001") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fb85e504c1001") + ChatColor.YELLOW + param1ConversationContext.getSessionData("rarityName") + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("rarityChance") == null) {
                cadena += ChatColor.RED + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fb137be873fa1") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fb137be873fa1") + ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', String.valueOf((Double) param1ConversationContext.getSessionData("rarityChance"))) + "%" + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("rarityDuplicate") == null) {
                cadena += ChatColor.RED + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F8b4c6958d87b") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F8b4c6958d87b") + ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', String.valueOf(param1ConversationContext.getSessionData("rarityDuplicate"))) + ChatColor.GRAY + ")\n";
            }

            cadena += ChatColor.GREEN + "    4 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F487971bd6e6d");
            cadena += ChatColor.GREEN + "    5 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F5bc54a955f57");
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