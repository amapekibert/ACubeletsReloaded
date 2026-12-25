package me.davidml16.acubelets.conversation.crafting;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.CommonPrompts;
import me.davidml16.acubelets.menus.admin.crafting.EditCraftingCraftsMenu;
import me.davidml16.acubelets.objects.CraftParent;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class EditCraftParentConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public EditCraftParentConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CraftParent craftParent) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("cubeletType", craftParent.getCubeletType());
        conversation.getContext().setSessionData("slot", craftParent.getSlot());
        conversation.getContext().setSessionData("craftParent", craftParent);



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) { return getConversation(paramPlayer, null); }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RewardMenuOptions extends FixedSetPrompt {
        RewardMenuOptions() { super("1", "2", "3", "4"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CraftParent craftParent = (CraftParent) param1ConversationContext.getSessionData("craftParent");
            switch (param1String) {
                case "1":
                    List<String> cubelets = new ArrayList<>(main.getCubeletTypesHandler().getTypes().keySet());

                    return new CommonStringPrompt(main,this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("Fd267c797ed3d") + cubelets + "\n\n ", "cubeletType");
                case "2":
                    return new NumericIntegerRangePrompt(main, this, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F68504e982fbe") + (main.getCubeletCraftingHandler().getInventorySizeRows() - 1) * 9 + "\n\n ", "slot", 0, (main.getCubeletCraftingHandler().getInventorySizeRows() - 1) * 9);
                case "3":
                    if(param1ConversationContext.getSessionData("cubeletType") != null
                            && param1ConversationContext.getSessionData("slot") != null) {
                        String cubeletType = (String) param1ConversationContext.getSessionData("cubeletType");
                        int slot = (int) param1ConversationContext.getSessionData("slot");

                        if(main.getCubeletTypesHandler().getTypeBydId(cubeletType) == null) {
                            return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F8ac5dd46b047"));
                        }

                        craftParent.setCubeletType(cubeletType);
                        craftParent.setSlot(slot);
                        main.getCubeletCraftingHandler().saveCrafting();

                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                + me.davidml16.acubelets.localization.Text.ui("F768711850ee9") + craftParent.getCubeletType()));

                        Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);


                        main.getMenuHandler().reloadAllMenus(EditCraftingCraftsMenu.class);

                        Player player = (Player) param1ConversationContext.getSessionData("player");

                        new EditCraftingCraftsMenu(main, player).open();

                        main.getConversationHandler().removeConversation(player);

                        return Prompt.END_OF_CONVERSATION;

                    } else {
                        return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F487c5333c1e2"));
                    }
                case "4":
                    return new ConfirmExitPrompt(main, this);
            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("Fabab4c9e4a66");
            cadena += ChatColor.GREEN + " \n";

            if (param1ConversationContext.getSessionData("cubeletType") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F45fed746d772") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F45fed746d772") + ChatColor.YELLOW + param1ConversationContext.getSessionData("cubeletType") + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("slot") == null) {
                cadena += ChatColor.RED + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fb64474a2f6aa") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fb64474a2f6aa") + ChatColor.YELLOW + param1ConversationContext.getSessionData("slot") +  ChatColor.GRAY + ")\n";
            }

            cadena += ChatColor.GREEN + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F487971bd6e6d");
            cadena += ChatColor.GREEN + "    4 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F5bc54a955f57");
            cadena += ChatColor.GREEN + " \n";
            cadena += ChatColor.GOLD + "" + ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F4008b329a915");
            cadena += ChatColor.GREEN + " \n";
            return cadena;
        }
    }

}