package me.davidml16.acubelets.menus.admin.options;

import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.AnimationSettings;
import me.davidml16.acubelets.conversation.options.RenameAnimationConversation;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class OptionsAnimationMenu extends Menu {

    public OptionsAnimationMenu(Main main, Player player) {

        super(main, player);

    }

    @Override
    public void OnPageOpened(int page) {

        AnimationSettings animation = (AnimationSettings) getAttribute(AttrType.ANIMATION_SETTINGS_ATTR);

        Inventory gui = createInventory(45, me.davidml16.acubelets.localization.Text.ui("F86439e9487c2") + animation.getId());
        ItemStack edge = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack();

        gui.setItem(40, new ItemBuilder(XMaterial.BOOK.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuBackToAnimationsa")).toItemStack());

        fillPage(edge);

        if(animation.isEnabled()) {

            gui.setItem(10, new ItemBuilder(XMaterial.LIME_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleEnabledStatusa"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F22e63a7c7d3c")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fbeb678a7dfe2")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8f376493d41d")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F30be5960100c"))
                    )
                    .toItemStack());

        } else {

            gui.setItem(10, new ItemBuilder(XMaterial.RED_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleEnabledStatusa"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F22e63a7c7d3c")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fbeb678a7dfe2")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fed62ca1f9baf")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ffe4bf5151497"))
                    )
                    .toItemStack());

        }

        if(animation.isNeedPermission()) {

            gui.setItem(19, new ItemBuilder(XMaterial.LIME_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleRequirePermissiona"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F638373b32f5b")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ff304ffb1eb47")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8f376493d41d")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F30be5960100c"))
                    )
                    .toItemStack());

        } else {

            gui.setItem(19, new ItemBuilder(XMaterial.RED_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleRequirePermissiona"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F638373b32f5b")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ff304ffb1eb47")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fed62ca1f9baf")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ffe4bf5151497"))
                    )
                    .toItemStack());

        }

        if(animation.isOutlineParticles()) {

            gui.setItem(12, new ItemBuilder(XMaterial.LIME_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleOutlineParticlesa"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F638373b32f5b")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fa0d6325733d1")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8f376493d41d")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F30be5960100c"))
                    )
                    .toItemStack());

        } else {

            gui.setItem(12, new ItemBuilder(XMaterial.RED_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleOutlineParticlesa"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F638373b32f5b")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fa0d6325733d1")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fed62ca1f9baf")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ffe4bf5151497"))
                    )
                    .toItemStack());

        }

        if(animation.isFloorParticles()) {

            gui.setItem(22, new ItemBuilder(XMaterial.LIME_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleFloorParticlesa"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F638373b32f5b")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F34fbf96c3d53")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8f376493d41d")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F30be5960100c"))
                    )
                    .toItemStack());

        } else {

            gui.setItem(22, new ItemBuilder(XMaterial.RED_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleFloorParticlesa"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F638373b32f5b")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F34fbf96c3d53")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fed62ca1f9baf")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ffe4bf5151497"))
                    )
                    .toItemStack());

        }

        if(animation.isAroundParticles()) {

            gui.setItem(14, new ItemBuilder(XMaterial.LIME_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleAroundParticlesa"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F638373b32f5b")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F15dd94b57edd")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F30498364dea8")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8f376493d41d")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F30be5960100c"))
                    )
                    .toItemStack());

        } else {

            gui.setItem(14, new ItemBuilder(XMaterial.RED_DYE.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuToggleAroundParticlesa"))
                    .setLore(
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F638373b32f5b")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F15dd94b57edd")),
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("F30498364dea8")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fed62ca1f9baf")),
                            "",
                            Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ffe4bf5151497"))
                    )
                    .toItemStack());

        }

        gui.setItem(16, new ItemBuilder(animation.getDisplayItem().clone()).hideAttributes().setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuChangeAnimationIcona"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F1d6ef0cc4f08")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fb27e1ac8ce04")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F5a1ecd44057f")),
                        ""
                )
                .toItemStack());

        gui.setItem(25, new ItemBuilder(XMaterial.NAME_TAG.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuChangeAnimationDisplayNamea"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F2e25e9a85ee4")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F832b6dfa81fe")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ffbd1409f1822"))
                )
                .toItemStack());

        openInventory();

    }

    @Override
    public void OnMenuClick(InventoryClickEvent event) {

        if (event.getCurrentItem() == null) return;
        if (event.getCurrentItem().getType() == Material.AIR) return;
        if (event.getClick() == ClickType.DOUBLE_CLICK) return;

        int slot = event.getRawSlot();

        Player player = getOwner();
        AnimationSettings animationSettings = (AnimationSettings) getAttribute(AttrType.ANIMATION_SETTINGS_ATTR);

        if(animationSettings == null) return;

        if (slot == 10) {

            animationSettings.setEnabled(!animationSettings.isEnabled());

            reloadMenu();

        } else if (slot == 19) {

            animationSettings.setNeedPermission(!animationSettings.isNeedPermission());

            reloadMenu();

        } else if (slot == 12) {

            animationSettings.setOutlineParticles(!animationSettings.isOutlineParticles());

            reloadMenu();

        } else if (slot == 22) {

            animationSettings.setFloorParticles(!animationSettings.isFloorParticles());

            reloadMenu();

        } else if (slot == 14) {

            animationSettings.setAroundParticles(!animationSettings.isAroundParticles());

            reloadMenu();

        } else if (slot == 25) {

            player.closeInventory();

            new RenameAnimationConversation(getMain()).getConversation(player, animationSettings).begin();

            playSound(SoundType.ANVIL_USE);

        } else if (slot == 40) {

            new OptionsAnimationsMenu(getMain(), player).open();

        } else if (slot >= 45 && slot <= 80) {

            if (event.getCurrentItem().getType() == Material.AIR) return;

            ItemStack clickedItem = event.getCurrentItem();
            animationSettings.setDisplayItem(clickedItem);

            reloadMenu();

        }

        getMain().getAnimationHandler().saveAnimations();

    }

    @Override
    public void OnMenuClosed() { }

}