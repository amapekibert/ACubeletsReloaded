package me.davidml16.acubelets.menus.admin;

import me.davidml16.acubelets.utils.RegionTasks;
import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.effects.SimpleParticle;
import me.davidml16.acubelets.enums.Rotation;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.GUILayout;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.CollectionUtils;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.SkullUtils;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class EditMachineMenu extends Menu {

    public EditMachineMenu(Main main, Player player) {

        super(main, player);

    }

    @Override
    public void OnPageOpened(int page) {

        Player player = getOwner();

        player.updateInventory();

        CubeletMachine cubeletMachine = (CubeletMachine) getAttribute(AttrType.CUBELET_BOX_ATTR);

        Inventory gui = createInventory(36, getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuMachineEditor"));
        ItemStack edge = new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).setName("").toItemStack();

        ItemStack upArrow = SkullUtils.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTk5YWFmMjQ1NmE2MTIyZGU4ZjZiNjI2ODNmMmJjMmVlZDlhYmI4MWZkNWJlYTFiNGMyM2E1ODE1NmI2NjkifX19");
        ItemStack downArrow = SkullUtils.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzkxMmQ0NWIxYzc4Y2MyMjQ1MjcyM2VlNjZiYTJkMTU3NzdjYzI4ODU2OGQ2YzFiNjJhNTQ1YjI5YzcxODcifX19");
        ItemStack remove = SkullUtils.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGVkNjc5OTE0OTc4OGI5ZTkwMTY4MTFkM2EzZDBlZDFmNTUyNTMwZDY3Zjk4Njk0NTAzMmQ2ZTQzOWZhODk5ZCJ9fX0=");

        gui.setItem(10, new ItemBuilder(XMaterial.ANVIL.parseMaterial()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuChangeHologramHeighta"))
                .setLore("", Utils.translate(me.davidml16.acubelets.localization.Text.ui("F75f4f516a05c") + String.format("%.3f", cubeletMachine.getBlockHeight())), "", Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fd67bd4980430")), Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fe608a558a902")), "", Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fb56f912d9280")), Utils.translate(me.davidml16.acubelets.localization.Text.ui("F4fbe43dfe42f")))
                .toItemStack());
        gui.setItem(12, new ItemBuilder(XMaterial.HEART_OF_THE_SEA.parseMaterial()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuModifyIdleAnimationa"))
                .setLore("", Utils.translate(me.davidml16.acubelets.localization.Text.ui("F45e65253f6ab") + cubeletMachine.getBlockEffectModel()
                        .name()), Utils.translate(me.davidml16.acubelets.localization.Text.ui("F0a98cc321c81") + cubeletMachine.getBlockEffectParticle()
                        .particle()
                        .name()), "", Utils.translate(me.davidml16.acubelets.localization.Text.ui("F9d35638a2172")), Utils.translate(me.davidml16.acubelets.localization.Text.ui("F89f6ec99f8ca")))
                .toItemStack());
        gui.setItem(14, new ItemBuilder(XMaterial.COMPASS.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuChangeDirectiona"))
                .setLore("", Utils.translate(" " + (cubeletMachine.getRotation() == Rotation.NORTH ? me.davidml16.acubelets.localization.Text.ui("F88f0b251a56d") : me.davidml16.acubelets.localization.Text.ui("F7dc2ffe7260b"))), Utils.translate(" " + (cubeletMachine.getRotation() == Rotation.SOUTH ? me.davidml16.acubelets.localization.Text.ui("F804414555b03") : me.davidml16.acubelets.localization.Text.ui("Ff9d541882786"))), Utils.translate(" " + (cubeletMachine.getRotation() == Rotation.EAST ? me.davidml16.acubelets.localization.Text.ui("F616096c03598") : me.davidml16.acubelets.localization.Text.ui("F38d8fa9d7398"))), Utils.translate(" " + (cubeletMachine.getRotation() == Rotation.WEST ? me.davidml16.acubelets.localization.Text.ui("F406c3ce44b0b") : me.davidml16.acubelets.localization.Text.ui("Fff61e746e5fb"))), "", Utils.translate(me.davidml16.acubelets.localization.Text.ui("F8b9137cf23d7")))
                .toItemStack());
        gui.setItem(16, new ItemBuilder(remove).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuRemoveCubeletMachinec"))
                .setLore("", Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fba6b24e1bf78")))
                .toItemStack());

        fillPage(edge);

        GUILayout guiLayout = getMain().getLayoutHandler().getLayout("opencubelet");
        ItemStack back = new ItemBuilder(XMaterial.matchXMaterial(guiLayout.getMessage("Items.Close.Material"))
                .get()
                .parseItem()).setName(guiLayout.getMessage("Items.Close.Name"))
                .setLore(guiLayout.getMessageList("Items.Close.Lore"))
                .toItemStack();
        gui.setItem(31, back);

        openInventory();

    }

    @Override
    public void OnMenuClick(InventoryClickEvent event) {

        Player player = getOwner();

        if (event.getCurrentItem() == null) return;

        int slot = event.getRawSlot();

        CubeletMachine cubeletMachine = (CubeletMachine) getAttribute(AttrType.CUBELET_BOX_ATTR);

        if (slot == 10) {

            if (event.getClick() == ClickType.LEFT) {

                cubeletMachine.setBlockHeight(cubeletMachine.getBlockHeight() + 0.015);
                getMain().getHologramImplementation().moveHologram(cubeletMachine);

                playSound(SoundType.CLICK);

                reloadMyMenu();

            } else if (event.getClick() == ClickType.RIGHT) {

                cubeletMachine.setBlockHeight(cubeletMachine.getBlockHeight() - 0.015);
                getMain().getHologramImplementation().moveHologram(cubeletMachine);

                playSound(SoundType.CLICK);

                reloadMyMenu();

            } else if (event.getClick() == ClickType.MIDDLE) {

                cubeletMachine.setBlockHeight(cubeletMachine.getPermanentBlockHeight());

                playSound(SoundType.CHICKEN_EGG_POP);

                reloadMyMenu();

                getMain().getHologramImplementation().moveHologram(cubeletMachine);
                RegionTasks.regionLater(getMain(), cubeletMachine.getOriginalLocation(), () -> getMain().getHologramImplementation()
                                .moveHologram(cubeletMachine), 5L);

            } else if (event.getClick() == ClickType.SHIFT_RIGHT || event.getClick() == ClickType.SHIFT_LEFT) {

                cubeletMachine.setPermanentBlockHeight(cubeletMachine.getBlockHeight());

                playSound(SoundType.CHICKEN_EGG_POP);

                reloadMyMenu();

            }

        } else if (slot == 12) {

            if (event.getClick() == ClickType.LEFT) {

                cubeletMachine.setBlockEffectModel(CollectionUtils.next(cubeletMachine.getBlockEffectModel()));
                playSound(SoundType.CLICK);
                reloadMyMenu();

            } else if (event.getClick() == ClickType.RIGHT) {

                Particle particle = CollectionUtils.next(cubeletMachine.getBlockEffectParticle().particle());
                SimpleParticle simpleParticle = SimpleParticle.of(particle).parseData("");

                cubeletMachine.setBlockEffectParticle(simpleParticle);
                playSound(SoundType.CLICK);
                reloadMyMenu();

            }

        } else if (slot == 14) {

            if (event.getClick() != ClickType.DOUBLE_CLICK) {

                if (cubeletMachine.getRotation() == Rotation.NORTH) cubeletMachine.setRotation(Rotation.SOUTH);
                else if (cubeletMachine.getRotation() == Rotation.SOUTH) cubeletMachine.setRotation(Rotation.EAST);
                else if (cubeletMachine.getRotation() == Rotation.EAST) cubeletMachine.setRotation(Rotation.WEST);
                else if (cubeletMachine.getRotation() == Rotation.WEST) cubeletMachine.setRotation(Rotation.NORTH);

                playSound(SoundType.CLICK);
                reloadMyMenu();

            }

        } else if (slot == 16) {

            if (getMain().getCubeletBoxHandler().getMachines().containsKey(cubeletMachine.getLocation())) {

                if(!getMain().getCubeletBoxHandler().removeMachine(cubeletMachine.getOriginalLocation())){getMain().getLanguageHandler().send(player,"Admin.MachineBusy");return;}

                playSound(SoundType.ANVIL_USE);

                me.davidml16.acubelets.localization.Text.send(player,Utils.translate(getMain().getLanguageHandler()
                        .getPrefix() + me.davidml16.acubelets.localization.Text.ui("Fb5aec86f37a1") + " &aX: &e" + cubeletMachine.getLocation()
                        .getBlockX() + ", &aY: &e" + cubeletMachine.getLocation()
                        .getBlockY() + ", &aZ: &e" + cubeletMachine.getLocation().getBlockZ()));

                String menuClassType = this.getClass().getName();

                for (Menu menu : getMain().getMenuHandler().getOpenedMenus().values()) {

                    if (!menu.getClass().getName().equalsIgnoreCase(menuClassType)) continue;

                    if (!menu.getAttribute(AttrType.CUBELET_BOX_ATTR).equals(cubeletMachine)) continue;

                    me.davidml16.acubelets.utils.RegionTasks.entity(getMain(),menu.getOwner(),()->menu.getOwner().closeInventory());

                }

            } else {

                me.davidml16.acubelets.localization.Text.send(player,Utils.translate(getMain().getLanguageHandler()
                        .getPrefix() + me.davidml16.acubelets.localization.Text.ui("F7beb17ea8d0e")));

            }

        } else if (slot == 31) {

            player.closeInventory();

        }

    }

    @Override
    public void OnMenuClosed() {

        getMain().getCubeletBoxHandler().saveMachines();

    }

}