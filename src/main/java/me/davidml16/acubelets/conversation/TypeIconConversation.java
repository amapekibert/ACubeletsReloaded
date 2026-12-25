package me.davidml16.acubelets.conversation;

import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.utils.ComponentItems;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.admin.type.TypeConfigMenu;
import me.davidml16.acubelets.menus.admin.type.TypeSettingsMenu;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Menu;
import me.davidml16.acubelets.utils.SkullUtils;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.conversations.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class TypeIconConversation implements ConversationAbandonedListener, CommonPrompts {

    private final Main main;

    public TypeIconConversation(Main main) {
        this.main = main;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer, CubeletType type) {
        me.davidml16.acubelets.conversation.RegionConversation conversation = new me.davidml16.acubelets.conversation.RegionConversation(main,paramPlayer,new RenameMenuOptions());
        conversation.getContext().setSessionData("player", paramPlayer);
        conversation.getContext().setSessionData("type", type);
        if (main.getCubeletTypesHandler().getConfig(type.getId()).contains("type.icon.texture"))
            conversation.getContext()
                    .setSessionData("texture", main.getCubeletTypesHandler()
                            .getConfig(type.getId())
                            .get("type.icon.texture"));
        else conversation.getContext().setSessionData("icon", type.getIcon());



        return conversation;
    }

    public me.davidml16.acubelets.conversation.RegionConversation getConversation(Player paramPlayer) {
        return getConversation(paramPlayer, null);
    }

    public void conversationAbandoned(ConversationAbandonedEvent paramConversationAbandonedEvent) {
    }

    public class RenameMenuOptions extends FixedSetPrompt {
        RenameMenuOptions() {
            super("1", "2", "3", "4", "5", "6", "7");
        }

        protected Prompt acceptValidatedInput(ConversationContext param1ConversationContext, String param1String) {
            CubeletType cubeletType = (CubeletType) param1ConversationContext.getSessionData("type");
            Player player = (Player) param1ConversationContext.getSessionData("player");
            switch (param1String) {
                case "1":
                    Player p = (Player) param1ConversationContext.getSessionData("player");
                    ItemStack hand = p.getInventory().getItemInMainHand();

                    if (hand == null || hand.getType().isAir()) {
                        me.davidml16.acubelets.localization.Text.send(p,"<red>" + me.davidml16.acubelets.localization.Text.ui("Fe3477fa7edb8"));
                        Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                                ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                        return this;
                    }

                    param1ConversationContext.setSessionData("icon", hand.clone());
                    param1ConversationContext.setSessionData("method", "item");

                    param1ConversationContext.setSessionData("texture", null);

                    me.davidml16.acubelets.localization.Text.send(p,"<green>" + me.davidml16.acubelets.localization.Text.ui("Ffb3ec6e837b7"));
                    Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                            ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
                    return this;
                case "2":
                    param1ConversationContext.setSessionData("method", "base64");
                    return new SkullStringPrompt(main, this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F97241e1fffa9"), "texture");

                case "3":
                    param1ConversationContext.setSessionData("method", "uuid");
                    return new SkullStringPrompt(main, this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F792f484d1204"), "texture");

                case "4":
                    param1ConversationContext.setSessionData("method", "name");
                    return new SkullStringPrompt(main, this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F5301e6b2c54d"), "texture");

                case "5":
                    param1ConversationContext.setSessionData("method", "url");
                    return new MineSkinStringPrompt(main, this, false, () -> ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F22608e2ff4ee"), "texture");

                case "6":
                    final String method = (String) param1ConversationContext.getSessionData("method");

                    main.getCubeletTypesHandler().getConfig(cubeletType.getId()).set("type.icon", null);

                    if (!method.equalsIgnoreCase("item")) {
                        final String texture = (String) param1ConversationContext.getSessionData("texture");

                        if (!method.equalsIgnoreCase("url")) {

                            main.getCubeletTypesHandler()
                                    .getConfig(cubeletType.getId())
                                    .set("type.icon.texture", method + ":" + texture);

                            switch (method) {

                                case "base64":
                                    cubeletType.setIcon(SkullUtils.itemFromBase64(texture));
                                    break;

                                case "uuid":
                                    cubeletType.setIcon(SkullUtils.itemFromUUID(UUID.fromString(texture)));
                                    break;

                                case "name":
                                    cubeletType.setIcon(SkullUtils.itemFromName(texture));
                                    break;

                            }

                            main.getCubeletTypesHandler().saveConfig(cubeletType.getId());
                            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler()
                                            .getPrefix() + me.davidml16.acubelets.localization.Text.ui("F5b395c278984") + cubeletType.getId() + me.davidml16.acubelets.localization.Text.ui("F57f90207fed7")));

                            Sounds.playSound(player, player.getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                            main.getMenuHandler().reloadAllMenus(TypeConfigMenu.class);
                            main.getMenuHandler().reloadAllMenus(TypeSettingsMenu.class);

                            TypeSettingsMenu typeSettingsMenu = new TypeSettingsMenu(main, player);
                            typeSettingsMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, cubeletType.getId());
                            typeSettingsMenu.open();

                        } else {

                            RegionTasks.async(main, () -> {

                                DataOutputStream out = null;
                                BufferedReader reader = null;

                                try {

                                    URL target = new URL("https://api.mineskin.org/generate/url");
                                    HttpURLConnection con = (HttpURLConnection) target.openConnection();
                                    con.setRequestMethod("POST");
                                    con.setDoOutput(true);
                                    con.setConnectTimeout(1000);
                                    con.setReadTimeout(30000);
                                    out = new DataOutputStream(con.getOutputStream());
                                    out.writeBytes("url=" + URLEncoder.encode(texture, StandardCharsets.UTF_8));
                                    out.close();
                                    reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                                    JSONObject output = (JSONObject) new JSONParser().parse(reader);
                                    JSONObject data = (JSONObject) output.get("data");
                                    JSONObject texture1 = (JSONObject) data.get("texture");
                                    String textureEncoded = (String) texture1.get("value");
                                    con.disconnect();

                                    RegionTasks.entity(main, player, () -> {

                                        main.getCubeletTypesHandler()
                                                .getConfig(cubeletType.getId())
                                                .set("type.icon.texture", "base64:" + textureEncoded);
                                        cubeletType.setIcon(SkullUtils.itemFromBase64(textureEncoded));

                                        main.getCubeletTypesHandler().saveConfig(cubeletType.getId());
                                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler()
                                                        .getPrefix() + me.davidml16.acubelets.localization.Text.ui("F5b395c278984") + cubeletType.getId() + me.davidml16.acubelets.localization.Text.ui("F57f90207fed7")));

                                        Sounds.playSound(player, player.getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                                        main.getMenuHandler().reloadAllMenus(TypeConfigMenu.class);
                                        main.getMenuHandler().reloadAllMenus(TypeSettingsMenu.class);

                                        TypeSettingsMenu typeSettingsMenu = new TypeSettingsMenu(main, player);
                                        typeSettingsMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, cubeletType.getId());
                                        typeSettingsMenu.open();

                                    });

                                } catch (Throwable t) {
                                    t.printStackTrace();
                                } finally {
                                    if (out != null) {
                                        try {
                                            out.close();
                                        } catch (IOException e) {
                                        }
                                    }
                                    if (reader != null) {
                                        try {
                                            reader.close();
                                        } catch (IOException e) {
                                        }
                                    }
                                }

                            });

                        }
                    } else {
                        final ItemStack icon = (ItemStack) param1ConversationContext.getSessionData("icon");

                        ComponentItems.serialize(icon, Utils.getConfigurationSection(main.getCubeletTypesHandler()
                                .getConfig(cubeletType.getId()), "type.icon"));

                        main.getCubeletTypesHandler().saveConfig(cubeletType.getId());
                        me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler()
                                        .getPrefix() + me.davidml16.acubelets.localization.Text.ui("F68c269c6db92") + cubeletType.getId() + me.davidml16.acubelets.localization.Text.ui("F57f90207fed7")));

                        Sounds.playSound(player, player.getLocation(), Sounds.MySound.ANVIL_USE, 10, 3);

                        main.getMenuHandler().reloadAllMenus(TypeConfigMenu.class);
                        main.getMenuHandler().reloadAllMenus(TypeSettingsMenu.class);

                        TypeSettingsMenu typeSettingsMenu = new TypeSettingsMenu(main, player);
                        typeSettingsMenu.setAttribute(Menu.AttrType.CUSTOM_ID_ATTR, cubeletType.getId());
                        typeSettingsMenu.open();
                    }

                    main.getConversationHandler().removeConversation(player);

                    return Prompt.END_OF_CONVERSATION;

                case "7":
                    return new CommonPrompts.ConfirmExitPrompt(main, this);

            }
            return null;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String cadena = "";
            cadena += ChatColor.GOLD + "" + ChatColor.BOLD + me.davidml16.acubelets.localization.Text.ui("F0d8f7cac09b8");
            cadena += ChatColor.GREEN + " \n ";
            cadena += ChatColor.GREEN + "    1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F8635659aeafc");
            cadena += ChatColor.GREEN + "    2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fc87efd4a9f25");
            cadena += ChatColor.GREEN + "    3 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F27b3b978aeab");
            cadena += ChatColor.GREEN + "    4 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fe4aea0933aa5");
            cadena += ChatColor.GREEN + "    5 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fca9e7b594724");
            cadena += ChatColor.GREEN + " \n ";
            cadena += ChatColor.GOLD + "    6 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F06820f208a2f");
            cadena += ChatColor.GOLD + "    7 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("Fd6cb6a18fb0d");
            cadena += ChatColor.GREEN + "\n ";
            cadena += ChatColor.GOLD + "" + ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F7878468989ba");
            return cadena;
        }
    }

}