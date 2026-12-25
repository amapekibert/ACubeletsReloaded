package me.davidml16.acubelets.menus.admin.crafting;

import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.crafting.CraftParentConversation;
import me.davidml16.acubelets.conversation.crafting.EditCraftParentConversation;
import me.davidml16.acubelets.menus.admin.options.OptionsMainMenu;
import me.davidml16.acubelets.objects.CraftParent;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class EditCraftingCraftsMenu extends Menu {

    public EditCraftingCraftsMenu(Main main, Player player) {

        super(main, player);

    }

    @Override
    public void OnPageOpened(int page) {

        List<CraftParent> craftParents = new java.util.ArrayList<>(getMain().getCubeletCraftingHandler().getCrafts());

        if(page > 0 && craftParents.size() < (page * 21) + 1) {
            openPage(getPage() - 1);
            return;
        }

        Inventory gui = createInventory(45, me.davidml16.acubelets.localization.Text.ui("F4bdef53049a9"));

        ItemStack edge = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack();
        ItemStack newReward = new ItemBuilder(XMaterial.SUNFLOWER.parseItem()).setName(Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fe9f4268cce00"))).toItemStack();

        ItemStack back = new ItemBuilder(XMaterial.ARROW.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuBacka")).toItemStack();

        fillBorders(edge);

        gui.setItem(38, newReward);
        gui.setItem(40, back);

        for (int i = 10; i <= 16; i++)
            gui.setItem(i, null);
        for (int i = 19; i <= 25; i++)
            gui.setItem(i, null);
        for (int i = 28; i <= 34; i++)
            gui.setItem(i, null);

        if (page > 0) {
            gui.setItem(36, new ItemBuilder(XMaterial.ENDER_PEARL.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuPreviousPagea")).toItemStack());
        } else {
            gui.setItem(36, new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack());
        }

        if (craftParents.size() > (page + 1) * 21) {
            gui.setItem(44, new ItemBuilder(XMaterial.ENDER_PEARL.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuNextPagea")).toItemStack());
        } else {
            gui.setItem(44, new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack());
        }

        if (craftParents.size() > 21) craftParents = craftParents.subList(page * 21, Math.min(((page * 21) + 21), craftParents.size()));

        if(craftParents.size() > 0) {

            for (CraftParent craftParent : craftParents) {

                gui.addItem(new ItemBuilder(getMain().getCubeletTypesHandler().getTypeBydId(craftParent.getCubeletType()).getIcon())
                        .setName(Utils.translate("&a" + craftParent.getCubeletType()))
                        .setLore(
                                "",
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("F213d9d419a78") + craftParent.getCubeletType() + " "),
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("F2f00dc336053") + craftParent.getSlot() + " "),
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("F1366471c47c3") + (craftParent.getIngrediens().size() > 0 ? "&6" : "&c") + craftParent.getIngrediens().size()),
                                "",
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ffb661c6cc3bc")),
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fd1133edd8d09")),
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fb3a01fe158ed"))
                        ).toItemStack());

            }

        } else {

            ItemStack noCreated = new ItemBuilder(XMaterial.RED_STAINED_GLASS_PANE.parseItem()).setName(Utils.translate(me.davidml16.acubelets.localization.Text.ui("F67b7a529a947"))).setLore(
                    "",
                    Utils.translate(me.davidml16.acubelets.localization.Text.ui("F2b191330b40a")),
                    Utils.translate(me.davidml16.acubelets.localization.Text.ui("F92f991b0f80f")),
                    ""
            ).toItemStack();

            for (int i = 10; i <= 16; i++)
                gui.setItem(i, noCreated);
            for (int i = 19; i <= 25; i++)
                gui.setItem(i, noCreated);
            for (int i = 28; i <= 34; i++)
                gui.setItem(i, noCreated);

        }

        openInventory();

    }

    @Override
    public void OnMenuClick(InventoryClickEvent event) {

        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.AIR) return;
        if (event.getClick() == ClickType.DOUBLE_CLICK) return;

        Player player = getOwner();
        int slot = event.getRawSlot();

        if (slot == 36 && event.getCurrentItem().getType() == XMaterial.ENDER_PEARL.parseMaterial()) {

            previousPage();

            playSound(SoundType.CLICK);

        } else if (slot == 44 && event.getCurrentItem().getType() == XMaterial.ENDER_PEARL.parseMaterial()) {

            nextPage();

            playSound(SoundType.CLICK);

        } else if (slot == 38) {

            player.closeInventory();

            new CraftParentConversation(getMain()).getConversation(player).begin();

            playSound(SoundType.ANVIL_USE);

        } else if (slot == 40) {

            new OptionsMainMenu(getMain(), player).open();

        } else if ((slot >= 10 && slot <= 16) || (slot >= 19 && slot <= 25) || (slot >= 28 && slot <= 34)) {

            if (event.getCurrentItem().getType() == Material.AIR) return;

            if (getMain().getCubeletCraftingHandler().getCrafts().size() == 0) return;

            String craftID = ChatColor.stripColor(event.getCurrentItem().getItemMeta().getDisplayName());
            CraftParent craftParent = getMain().getCubeletCraftingHandler().getCraftById(craftID);

            if(event.getClick() == ClickType.LEFT || event.getClick() == ClickType.SHIFT_LEFT) {

                EditCraftingIngredientsMenu editCraftingIngredientsMenu = new EditCraftingIngredientsMenu(getMain(), player);
                editCraftingIngredientsMenu.setAttribute(AttrType.CRAFT_PARENT_ATTR, craftParent);
                editCraftingIngredientsMenu.open();

            } else if(event.getClick() == ClickType.MIDDLE) {

                getMain().getCubeletCraftingHandler().getCrafts().remove(craftParent);
                getMain().getCubeletCraftingHandler().saveCrafting();

                playSound(SoundType.CLICK);

                reloadMenu();

            } else if(event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT) {

                player.closeInventory();

                new EditCraftParentConversation(getMain()).getConversation(player, craftParent).begin();

                playSound(SoundType.ANVIL_USE);

            }

        }

    }

    @Override
    public void OnMenuClosed() { }

}
