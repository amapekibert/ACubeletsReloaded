package me.davidml16.acubelets.menus.admin.type;

import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.AnimationsMenu;
import me.davidml16.acubelets.menus.admin.rewards.RaritiesMenu;
import me.davidml16.acubelets.menus.admin.rewards.RewardsMenu;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class TypeConfigMenu extends Menu {

    public TypeConfigMenu(Main main, Player player) {

        super(main, player);

    }

    @Override
    public void OnPageOpened(int page) {

        String id = (String) getAttribute(AttrType.CUSTOM_ID_ATTR);

        Inventory gui = createInventory(45, me.davidml16.acubelets.localization.Text.ui("Ff474d081e8a3").replaceAll("%cubelet_type%", id));
        ItemStack edge = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack();

        CubeletType type = getMain().getCubeletTypesHandler().getTypeBydId(id);
        gui.setItem(4, new ItemBuilder(type.getIcon().clone()).setName(Utils.translate(type.getName(getOwner()))).toItemStack());

        gui.setItem(19, new ItemBuilder(XMaterial.ARMOR_STAND.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuAnimationsa"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F541f9164fb9a")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F20ec2675506c")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F0e9916903421")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fc5184f2587ce"))
                ).toItemStack());

        gui.setItem(21, new ItemBuilder(XMaterial.ITEM_FRAME.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuRaritiesa"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fe38fddd1ccc4")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F0635a653e0de")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F0e9916903421")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F1bc1473b1a59")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F508408d2fb43")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fc5e9020d2763"))
                ).toItemStack());

        gui.setItem(23, new ItemBuilder(XMaterial.GOLD_NUGGET.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuRewardsa"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F75b1e24c0556")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F498071501469")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F0a507898ebbc")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8131d02a6975")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F508408d2fb43")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fec8dab268ba8"))
                ).toItemStack());

        gui.setItem(25, new ItemBuilder(XMaterial.CHEST.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuSettingsa"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F5477214dc015")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F749e32077703")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F4d35033c6cb5")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8f85cd42b546")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F4b41f01393e9")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F64a9ae1cb1ed"))
                )
                .toItemStack());

        gui.setItem(40, new ItemBuilder(XMaterial.BARRIER.parseItem())
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuReloadConfigurationc"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F2afae1781991")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F79cf942f2a1e")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F38dadc831c33"))
                )
                .toItemStack());

        fillPage(edge);

        openInventory();

    }

    @Override
    public void OnMenuClick(InventoryClickEvent event) {

        if (event.getCurrentItem() == null) return;

        int slot = event.getRawSlot();

        Player player = getOwner();
        String id = (String) getAttribute(AttrType.CUSTOM_ID_ATTR);

        CubeletType type = getMain().getCubeletTypesHandler().getTypeBydId(id);

        if (slot == 19) {

            AnimationsMenu animationsMenu = new AnimationsMenu(getMain(), player);
            animationsMenu.setAttribute(AttrType.CUBELET_TYPE_ATTR, type);
            animationsMenu.open();

        } else if (slot == 21) {

            RaritiesMenu raritiesMenu = new RaritiesMenu(getMain(), player);
            raritiesMenu.setAttribute(AttrType.CUSTOM_ID_ATTR, id);
            raritiesMenu.open();

        } else if (slot == 23) {

            RewardsMenu rewardsMenu = new RewardsMenu(getMain(), player);
            rewardsMenu.setAttribute(AttrType.CUSTOM_ID_ATTR, id);
            rewardsMenu.open();

        } else if (slot == 25) {

            TypeSettingsMenu typeSettingsMenu = new TypeSettingsMenu(getMain(), player);
            typeSettingsMenu.setAttribute(AttrType.CUSTOM_ID_ATTR, id);
            typeSettingsMenu.open();

        } else if (slot == 40) {

            getMain().getPluginHandler().reloadAll();

            if(!getMain().getLanguageHandler().isEmptyMessage("Commands.Reload"))
                getMain().getLanguageHandler().send(player,"Commands.Reload");

            playSound(SoundType.ANVIL_USE);

        }

    }

    @Override
    public void OnMenuClosed() { }

}