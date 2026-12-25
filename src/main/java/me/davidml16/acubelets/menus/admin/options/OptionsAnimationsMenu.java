package me.davidml16.acubelets.menus.admin.options;

import com.cryptomorin.xseries.XMaterial;
import io.github.bananapuncher714.nbteditor.NBTEditor;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.AnimationHandler;
import me.davidml16.acubelets.animations.AnimationSettings;
import me.davidml16.acubelets.objects.GUILayout;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OptionsAnimationsMenu extends Menu {

	public OptionsAnimationsMenu(Main main, Player player) {

		super(main, player);

	}

	@Override
	public void OnPageOpened(int page) {

		Player player = getOwner();

		player.updateInventory();

		List<AnimationSettings> animations = new ArrayList<>(getMain().getAnimationHandler().getAnimations().values());
		Collections.sort(animations);

		if (page < 0) {
			openPage(0);
			return;
		}

		if (page > 0 && animations.size() < (page * 21) + 1) {
			openPage(getPage() - 1);
			return;
		}

		if (animations.size() > 21)
			animations = animations.subList(page * 21, Math.min(((page * 21) + 21), animations.size()));

		GUILayout guiLayout = getMain().getLayoutHandler().getLayout("animations");

		Inventory gui = createInventory(45, me.davidml16.acubelets.localization.Text.ui("Fb963e7ee666f"));

		ItemStack back = new ItemBuilder(XMaterial.ARROW.parseItem()).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuBackToOptionsa"))
				.toItemStack();
		back = NBTEditor.set(back, "back", NBTEditor.CUSTOM_DATA, "action");

		ItemStack filler = XMaterial.GRAY_STAINED_GLASS_PANE.parseItem();
		fillBorders(filler);

		if (page > 0) {

			ItemStack item = new ItemBuilder(XMaterial.ENDER_PEARL.parseMaterial(), 1).setName(getMain().getLanguageHandler().getMessage(getOwner(),"Admin.MenuPreviousPagea"))
					.toItemStack();

			item = NBTEditor.set(item, "previous", NBTEditor.CUSTOM_DATA, "action");

			gui.setItem(18, item);

		}

		if (getMain().getAnimationHandler().getAnimations().size() > (page + 1) * 21) {

			ItemStack item = new ItemBuilder(XMaterial.ENDER_PEARL.parseMaterial(), 1).setName(Utils.translate(me.davidml16.acubelets.localization.Text.ui("F7b2775c182ab")))
					.toItemStack();

			item = NBTEditor.set(item, "next", NBTEditor.CUSTOM_DATA, "action");

			gui.setItem(26, item);

		}

		gui.setItem(40, back);

		for (AnimationSettings animation : animations) {

			ItemStack item = new ItemBuilder(animation.getDisplayItem()).hideAttributes()
					.setName(Utils.translate((animation.isEnabled() ? "&a" : "&c") + me.davidml16.acubelets.localization.Text.ui("Faf47cc1549d5") + animation.getAnimationNumber()))
					.setLore("", Utils.translate(" &7ID: &6" + animation.getId() + " "), Utils.translate(me.davidml16.acubelets.localization.Text.ui("F52e3f4795be5") + animation.getDisplayName(getOwner()) + " "), Utils.translate(me.davidml16.acubelets.localization.Text.ui("F73efb1d8d69d") + (animation.isEnabled() ? me.davidml16.acubelets.localization.Text.ui("F03d9e67bede8") : me.davidml16.acubelets.localization.Text.ui("Fd6911dde4466")) + " "), Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fd6b0337e1a18") + (AnimationHandler.DEFAULT_ANIMATION.equalsIgnoreCase(animation.getId()) ? me.davidml16.acubelets.localization.Text.ui("F03d9e67bede8") : me.davidml16.acubelets.localization.Text.ui("Fd6911dde4466")) + " "), "", Utils.translate(me.davidml16.acubelets.localization.Text.ui("Fd9d40d2306a4")))
					.toItemStack();

			item = NBTEditor.set(item, animation.getId(), NBTEditor.CUSTOM_DATA, "animation");
			item = NBTEditor.set(item, "animation", NBTEditor.CUSTOM_DATA, "action");

			gui.addItem(item);

		}

		openInventory();

	}

	@Override
	public void OnMenuClick(InventoryClickEvent event) {

		if (event.getCurrentItem() == null) return;
		if (event.getCurrentItem().getType() == Material.AIR) return;
		if (event.getClick() == ClickType.DOUBLE_CLICK) return;

		String action = NBTEditor.getString(event.getCurrentItem(), NBTEditor.CUSTOM_DATA, "action");

		if (action == null) return;

		Player player = getOwner();

		switch (action) {

			case "previous":
				previousPage();
				break;

			case "next":
				nextPage();
				break;

			case "animation":

				String animation = NBTEditor.getString(event.getCurrentItem(), NBTEditor.CUSTOM_DATA, "animation");

				AnimationSettings animationSettings = getMain().getAnimationHandler().getAnimationSetting(animation);

				if (animationSettings == null) return;

				OptionsAnimationMenu optionsAnimationMenu = new OptionsAnimationMenu(getMain(), player);
				optionsAnimationMenu.setAttribute(AttrType.ANIMATION_SETTINGS_ATTR, animationSettings);
				optionsAnimationMenu.open();

				break;

			case "back":
				new OptionsMainMenu(getMain(), player).open();
				break;

		}

	}

	@Override
	public void OnMenuClosed() {
	}

}