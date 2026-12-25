package me.davidml16.acubelets.conversation.crafting;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.CommonPrompts;
import me.davidml16.acubelets.menus.admin.crafting.EditCraftingIngredientsMenu;
import me.davidml16.acubelets.objects.CraftIngredient;
import me.davidml16.acubelets.objects.CraftParent;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class EditCraftIngredientCubeletConversation implements ConversationAbandonedListener, CommonPrompts {

    private Main main;
    public EditCraftIngredientCubeletConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CraftParent craftParent, CraftIngredient craftIngredient) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RewardMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("craftParent", craftParent);
        conversation.getContext().setSessionData("craftIngredient", craftIngredient);
        conversation.getContext().setSessionData("cubeletType", craftIngredient.getName());
        conversation.getContext().setSessionData("amount", craftIngredient.getAmount());



        return conversation;
    }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {}

    public class RewardMenuOptions extends FixedSetPrompt {
        RewardMenuOptions() { super("1", "2", "3", "4"); }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            switch (param1String) {
                case "1":
                    List<String> cubelets = new ArrayList<>(main.getCubeletTypesHandler().getTypes().keySet());

                    return new CommonStringPrompt(main,this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F25efe277b16a") + cubelets + "\n\n ", "cubeletType");
                case "2":
                    return new IntegerPrompt(main,this, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F193bb5091e13"), "amount");
                case "3":
                    if(param1ConversationContext.getSessionData("cubeletType") != null
                            && param1ConversationContext.getSessionData("amount") != null) {
                        String cubeletType = (String) param1ConversationContext.getSessionData("cubeletType");
                        int amount = (int) param1ConversationContext.getSessionData("amount");
                        CraftIngredient craftIngredient = (CraftIngredient) param1ConversationContext.getSessionData("craftIngredient");
                        CraftParent craftParent = (CraftParent) param1ConversationContext.getSessionData("craftParent");

                        craftIngredient.setName(cubeletType);
                        craftIngredient.setAmount(amount);
                        main.getCubeletCraftingHandler().saveCrafting();

                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                                + me.davidml16.acubelets.localization.Text.ui("F552599ca7efa") + craftIngredient.getParentType()));

                        Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                        main.getMenuHandler().reloadAllMenus(EditCraftingIngredientsMenu.class);

                        Player player = (Player) param1ConversationContext.getSessionData("player");

                        EditCraftingIngredientsMenu editCraftingIngredientsMenu = new EditCraftingIngredientsMenu(main, player);
                        editCraftingIngredientsMenu.setAttribute(Menu.AttrType.CRAFT_PARENT_ATTR, craftParent);
                        editCraftingIngredientsMenu.open();

                        main.getConversationHandler().removeConversation(player);

                        return Prompt.END_OF_CONVERSATION;

                    } else {
                        return new ErrorPrompt(main, this, () -> "\n" + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F40d78efdf3e6"));
                    }
                case "4":
                    return new ConfirmExitPrompt(main, this);
            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("Fb8e9c50a9956");
            cadena += ChatColor.GREEN + " \n";

            if (param1ConversationContext.getSessionData("cubeletType") == null) {
                cadena += ChatColor.RED + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F7426f7e33657") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F7426f7e33657") + ChatColor.YELLOW + param1ConversationContext.getSessionData("cubeletType") + ChatColor.GRAY + ")\n";
            }

            if (param1ConversationContext.getSessionData("amount") == null) {
                cadena += ChatColor.RED + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fc797215eb75e") + ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Unset") + ChatColor.GRAY + ")\n";
            } else {
                cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fc797215eb75e") + ChatColor.YELLOW + param1ConversationContext.getSessionData("amount") +  ChatColor.GRAY + ")\n";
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