package me.davidml16.acubelets.menus.admin.rewards;

import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.rewards.EditPermissionObjectRewardConversation;
import me.davidml16.acubelets.conversation.rewards.PermissionObjectRewardConversation;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.objects.rewards.PermissionObject;
import me.davidml16.acubelets.objects.rewards.Reward;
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

public class EditRewardPermissionsMenu extends Menu {

    public EditRewardPermissionsMenu(Main main, Player player) {

        super(main, player);

    }

    @Override
    public void OnPageOpened(int page) {

        Reward reward = (Reward) getAttribute(AttrType.REWARD_ATTR);

        List<PermissionObject> permissions = new java.util.ArrayList<>(reward.getPermissions());

        if(page > 0 && permissions.size() < (page * 21) + 1) {
            openPage(getPage() - 1);
            return;
        }

        Inventory gui = createInventory(45, me.davidml16.acubelets.localization.Text.ui("F7076f50e6a85").replaceAll("%reward%", reward.getId()));

        ItemStack edge = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack();
        ItemStack back = new ItemBuilder(XMaterial.ARROW.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuBackToConfiga")).toItemStack();

        ItemStack newCommand = new ItemBuilder(XMaterial.SUNFLOWER.parseItem()).setName(Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fdc8fe1816913"))).toItemStack();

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

        if (permissions.size() > (page + 1) * 21) {
            gui.setItem(26, new ItemBuilder(XMaterial.ENDER_PEARL.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuNextPagea")).toItemStack());
        } else {
            gui.setItem(26, new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack());
        }

        gui.setItem(39, newCommand);
        gui.setItem(41, back);

        if (permissions.size() > 21) permissions = permissions.subList(page * 21, ((page * 21) + 21) > permissions.size() ? permissions.size() : (page * 21) + 21);

        if(permissions.size() > 0) {

            for (PermissionObject permission : permissions) {

                gui.addItem(new ItemBuilder(XMaterial.PAPER.parseItem())
                        .setName(Utils.translate("&a" + permission.getId()))
                        .setLore(
                                "",
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("F79f70324aa7e") + permission.getPermission()),
                                "",
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fe6044b6b41b7")),
                                Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fa091e4f57278"))
                        ).toItemStack());

            }

        } else {

            gui.setItem(22, new ItemBuilder(XMaterial.RED_STAINED_GLASS_PANE.parseItem()).setName(Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ff5da1e0bf167"))).setLore(
                    "",
                    Utils.translate(me.davidml16.acubelets.localization.Text.ui("F2b191330b40a")),
                    Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fc1f36688553c")),
                    ""
            ).toItemStack());

        }

        openInventory();

    }

    @Override
    public void OnMenuClick(InventoryClickEvent event) {

        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.AIR) return;

        int slot = event.getRawSlot();

        Reward reward = (Reward) getAttribute(AttrType.REWARD_ATTR);
        CubeletType cubeletType = reward.getParentCubelet();

        Player player = getOwner();

        if (slot == 18 && event.getCurrentItem().getType() == XMaterial.ENDER_PEARL.parseMaterial()) {

            previousPage();

        } else if (slot == 26 && event.getCurrentItem().getType() == XMaterial.ENDER_PEARL.parseMaterial()) {

            nextPage();

        } else if (slot == 39) {

            player.closeInventory();

            new PermissionObjectRewardConversation(getMain()).getConversation(player, cubeletType, reward).begin();

            playSound(SoundType.ANVIL_USE);

        } else if (slot == 41) {

            RewardsMenu rewardsMenu = new RewardsMenu(getMain(), player);
            rewardsMenu.setAttribute(AttrType.CUSTOM_ID_ATTR, cubeletType.getId());
            rewardsMenu.open();

        } else if ((slot >= 10 && slot <= 16) || (slot >= 19 && slot <= 25) || (slot >= 28 && slot <= 34)) {

            if (reward.getPermissions().size() == 0) return;

            String permissionID = ChatColor.stripColor(event.getCurrentItem().getItemMeta().getDisplayName());
            PermissionObject permissionObject = reward.getPermission(permissionID);

            if(event.getClick() == ClickType.LEFT || event.getClick() == ClickType.SHIFT_LEFT) {

                reward.getPermissions().remove(permissionObject);
                reward.recreatePermissions();

                me.davidml16.acubelets.localization.Text.send(player,Utils.translate(getMain().getLanguageHandler().getPrefix()
                        + me.davidml16.acubelets.localization.Text.ui("Fbe70f162def7") + permissionObject.getId() + me.davidml16.acubelets.localization.Text.ui("F84cf23606d7d") + reward.getId()));

                reloadMenu();

            } else if(event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT) {

                player.closeInventory();

                new EditPermissionObjectRewardConversation(getMain()).getConversation(player, cubeletType, reward, permissionObject).begin();

                playSound(SoundType.ANVIL_USE);

            }

        }

    }

    @Override
    public void OnMenuClosed() {

        Reward reward = (Reward) getAttribute(AttrType.REWARD_ATTR);

        reward.getParentCubelet().saveType();

    }

}
