package me.davidml16.acubelets.menus.admin.type;

import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.RenameConversation;
import me.davidml16.acubelets.conversation.TypeIconConversation;
import me.davidml16.acubelets.conversation.TypeKeyConversation;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TypeSettingsMenu extends Menu {

    public TypeSettingsMenu(Main main, Player player) {

        super(main, player);

    }

    @Override
    public void OnPageOpened(int page) {

        String id = (String) getAttribute(AttrType.CUSTOM_ID_ATTR);

        Inventory gui = createInventory(45, me.davidml16.acubelets.localization.Text.ui("Fe6773ff3a25e").replaceAll("%cubelet_type%", id));
        ItemStack edge = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack();
        ItemStack back = new ItemBuilder(XMaterial.ARROW.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuBackToConfiga")).toItemStack();

        CubeletType type = getMain().getCubeletTypesHandler().getTypeBydId(id);
        List<String> lore = new ArrayList<>();
        for(String line : type.getLoreAvailable()) {
            lore.add(Utils.translate(line));
        }
        gui.setItem(13, new ItemBuilder(XMaterial.NAME_TAG.parseItem()).setName(Utils.translate(type.getName())).setLore(lore).toItemStack());
        gui.setItem(22, new ItemBuilder(type.getIcon()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuCubeletTypeIcona"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ff67bcbe52dab")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F92939a80e048")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F0510d69780bf")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F82033d13b503"))
                )
                .toItemStack());

        gui.setItem(20, new ItemBuilder(XMaterial.ANVIL.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuCubeletTypeNamea"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F7fab960db8c6")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F80a00991b70f")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F09b3af78363d")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Ff2d7309535dd")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fd03abe5a7460"))
                )
                .toItemStack());

        gui.setItem(24, new ItemBuilder(XMaterial.TRIPWIRE_HOOK.parseItem())
                .addGlow()
                .setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuCubeletKeya"))
                .setLore(
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F43983be98c15")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fa11c1bcae6ef")),
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F751a32e01819")),
                        "",
                        Utils.translate(me.davidml16.acubelets.localization.Text.ui("F436a5b7b8ebe"))
                ).toItemStack());

        gui.setItem(40, back);

        fillPage(edge);

        openInventory();

    }

    @Override
    public void OnMenuClick(InventoryClickEvent event) {

        if (event.getCurrentItem() == null) return;

        Player player = getOwner();

        int slot = event.getRawSlot();
        String id = (String) getAttribute(AttrType.CUSTOM_ID_ATTR);

        CubeletType type = getMain().getCubeletTypesHandler().getTypeBydId(id);

        if (slot == 20) {

            player.closeInventory();

            new RenameConversation(getMain()).getConversation(player, type).begin();

            playSound(SoundType.ANVIL_USE);

        } else if (slot == 22) {

            player.closeInventory();

            new TypeIconConversation(getMain()).getConversation(player, type).begin();

            playSound(SoundType.ANVIL_USE);

        } else if (slot == 24) {

            player.closeInventory();

            new TypeKeyConversation(getMain()).getConversation(player, type).begin();

            playSound(SoundType.ANVIL_USE);

        } else if (slot == 40) {

            TypeConfigMenu typeConfigMenu = new TypeConfigMenu(getMain(), player);
            typeConfigMenu.setAttribute(AttrType.CUSTOM_ID_ATTR, id);
            typeConfigMenu.open();

        }

    }

    @Override
    public void OnMenuClosed() { }

}