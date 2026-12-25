package me.davidml16.acubelets.utils;

import com.cryptomorin.xseries.XItemStack;
import me.davidml16.acubelets.localization.Text;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import net.kyori.adventure.text.minimessage.MiniMessage;

/** Preserve native item components at the XSeries YAML boundary. */
public final class ComponentItems {
    private ComponentItems() {}
    public static ItemStack deserialize(ConfigurationSection section) {
        ItemStack item = XItemStack.deserialize(section);
        if (item == null || section == null) return item;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        String name = section.getString("name");
        if (name != null) meta.displayName(Text.item(name));
        if (section.isList("lore")) meta.lore(section.getStringList("lore").stream().map(Text::item).toList());
        item.setItemMeta(meta);
        return item;
    }
    public static void serialize(ItemStack item, ConfigurationSection section) {
        XItemStack.serialize(item, section);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        if (meta.hasDisplayName() && meta.displayName() != null) section.set("name", Text.serialize(meta.displayName()));
        if (meta.hasLore() && meta.lore() != null) section.set("lore", meta.lore().stream().map(Text::serialize).toList());
    }
}
