package me.davidml16.acubelets.menus.admin.options;

import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.crafting.EditCraftingCraftsMenu;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class OptionsMainMenu extends Menu {

    public OptionsMainMenu(Main main, Player player) {

        super(main, player);

    }

    @Override
    public void OnPageOpened(int page) {

        Inventory gui = createInventory(45, me.davidml16.acubelets.localization.Text.ui("Fc4e7a3550d18"));
        ItemStack edge = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack();

        gui.setItem(4, new ItemBuilder(XMaterial.NAME_TAG.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuOptionsMenua"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F9ebe3aefa6e0")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F010d8433539a")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8a28b76e3d05")),
                        ""
                ).toItemStack());

        gui.setItem(19, new ItemBuilder(XMaterial.ARMOR_STAND.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuAnimationsa"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F541f9164fb9a")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F930d3951e08e")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fc5184f2587ce"))
                ).toItemStack());

        int available = getMain().getCubeletCraftingHandler().getCrafts().size();
        gui.setItem(21, new ItemBuilder(XMaterial.ITEM_FRAME.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuCraftinga"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8bdbf9bf30f1")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F7ede8688a0b0")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F856062f0043a") + (available > 0 ? "&6" : "&c") + available),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fa8c4eecd0f02"))
                ).toItemStack());

        gui.setItem(23, new ItemBuilder(XMaterial.RED_STAINED_GLASS_PANE.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuComingSoon4l"))
                .toItemStack());

        gui.setItem(25, new ItemBuilder(XMaterial.RED_STAINED_GLASS_PANE.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuComingSoon4l"))
                .toItemStack());

        gui.setItem(40, new ItemBuilder(XMaterial.BOOK.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuClosea")).toItemStack());

        fillPage(edge);

        openInventory();

    }

    @Override
    public void OnMenuClick(InventoryClickEvent event) {

        if (event.getCurrentItem() == null) return;

        Player player = getOwner();
        int slot = event.getRawSlot();

        if (slot == 19) {

            new OptionsAnimationsMenu(getMain(), player).open();

        } else if (slot == 21) {

            new EditCraftingCraftsMenu(getMain(), player).open();

        } else if (slot == 40) {

            player.closeInventory();

        }

    }

    @Override
    public void OnMenuClosed() { }

}