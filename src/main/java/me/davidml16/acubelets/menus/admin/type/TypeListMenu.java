package me.davidml16.acubelets.menus.admin.type;

import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.TimeAPI.TimeUtils;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TypeListMenu extends Menu {

    public TypeListMenu(Main main, Player player) {

        super(main, player);

    }

    @Override
    public void OnPageOpened(int page) {

        List<CubeletType> types = new ArrayList<>(getMain().getCubeletTypesHandler().getTypes().values());

        if(page > 0 && types.size() < (page * 21) + 1) {
            openPage(getPage() - 1);
            return;
        }

        Inventory gui = createInventory(45, getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuCubeletTypes"));

        ItemStack edge = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack();
        ItemStack close = new ItemBuilder(XMaterial.ARROW.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuClosea")).toItemStack();

        gui.setItem(40, close);

        fillBorders(edge);

        for (int i = 10; i <= 16; i++)
            gui.setItem(i, null);
        for (int i = 19; i <= 25; i++)
            gui.setItem(i, null);
        for (int i = 28; i <= 34; i++)
            gui.setItem(i, null);

        if (page > 0) {
            gui.setItem(18, new ItemBuilder(XMaterial.ENDER_PEARL.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuPreviousPagea")).toItemStack());
        } else {
            gui.setItem(18, new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack());
        }

        if (types.size() > (page + 1) * 21) {
            gui.setItem(26, new ItemBuilder(XMaterial.ENDER_PEARL.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuNextPagea")).toItemStack());
        } else {
            gui.setItem(26, new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack());
        }

        if (types.size() > 21) types = types.subList(page * 21, ((page * 21) + 21) > types.size() ? types.size() : (page * 21) + 21);

        if(types.size() > 0) {
            for (CubeletType cubeletType : types) {
                gui.addItem(new ItemBuilder(cubeletType.getIcon())
                        .setName(Utils.translate("&a" + cubeletType.getId()))
                        .setLore(
                                "",
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("F80ec692a0be1") + cubeletType.getName(getOwner()) + " "),
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("F4a09a561f959") + cubeletType.getRarities().size() + " "),
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("F3c1ab35258e0") + cubeletType.getAllRewards().size() + " "),
                                "",
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("F45e65253f6ab") + cubeletType.getAnimation() + " "),
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fd4577eeebf96") + (cubeletType.getExpireTime() >= 0 ? TimeUtils.millisToLongDHMS(getOwner(),cubeletType.getExpireTime()) : getMain().getLanguageHandler().getMessage(getOwner(),"AdminExtra.None")) + " "),
                                "",
                                Utils.translate(getMain().getLanguageHandler().getMessage(getOwner(),"AdminExtra.EditType").replace("%id%",cubeletType.getId()))
                        ).toItemStack());
            }
        } else {
            gui.setItem(22, new ItemBuilder(XMaterial.RED_STAINED_GLASS_PANE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuAnyTypeCreatedc")).setLore(
                    "",
                    Utils.translate(me.davidml16.acubelets.localization.Text.ui("F2b191330b40a")),
                    Utils.translate(me.davidml16.acubelets.localization.Text.ui("Faf7af5529145")),
                    ""
            ).toItemStack());
        }

        openInventory();

    }

    @Override
    public void OnMenuClick(InventoryClickEvent event) {

        if (event.getCurrentItem() == null) return;

        Player player = getOwner();
        int slot = event.getRawSlot();

        if (slot == 18 && event.getCurrentItem().getType() == XMaterial.ENDER_PEARL.parseMaterial()) {

            previousPage();

            playSound(SoundType.CLICK);

        } else if (slot == 26 && event.getCurrentItem().getType() == XMaterial.ENDER_PEARL.parseMaterial()) {

            nextPage();

            playSound(SoundType.CLICK);

        } else if ((slot >= 10 && slot <= 16) || (slot >= 19 && slot <= 25) || (slot >= 28 && slot <= 34)) {

            if (event.getCurrentItem().getType() == Material.AIR) return;

            String id = ChatColor.stripColor(event.getCurrentItem().getItemMeta().getDisplayName());

            if (getMain().getCubeletTypesHandler().getTypes().size() == 0) return;

            if(getMain().getCubeletTypesHandler().getTypes().keySet().contains(id)) {

                TypeConfigMenu typeConfigMenu = new TypeConfigMenu(getMain(), player);
                typeConfigMenu.setAttribute(AttrType.CUSTOM_ID_ATTR, id);
                typeConfigMenu.open();

            } else {

                player.closeInventory();

            }

        } else if(slot == 40) {

            player.closeInventory();

        }

    }

    @Override
    public void OnMenuClosed() { }

}
