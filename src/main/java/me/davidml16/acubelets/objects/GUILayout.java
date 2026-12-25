package me.davidml16.acubelets.objects;

import me.clip.placeholderapi.PlaceholderAPI;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GUILayout {

    private Player viewer;
    public GUILayout localized(Main main,String layout,Player player) {
        var copy=new GUILayout(new HashMap<>(messages),new HashMap<>(messageList));
        copy.viewer=player;
        for(String key:messages.keySet()) {
            if(!(key.endsWith(".Name") || key.endsWith(".Title") || key.endsWith(".NoAfford") || key.endsWith(".NoneExpiration") || key.contains(".Messages.") || key.contains(".Ingredient.") || key.contains(".Status."))) continue;
            Object v=main.getLanguageHandler().value(player,"GUI."+layout+"."+key);
            if(v instanceof String text) copy.messages.put(key,text);
        }
        for(String key:messageList.keySet()) {
            Object v=main.getLanguageHandler().value(player,"GUI."+layout+"."+key);
            if(v instanceof List<?> list) copy.messageList.put(key,list.stream().filter(String.class::isInstance).map(String.class::cast).toList());
        }
        return copy;
    }
    private HashMap<String, String> messages;
    private HashMap<String, List<String>> messageList;

    public GUILayout(HashMap<String, String> messages, HashMap<String, List<String>> messageList) {
        this.messages = messages;
        this.messageList = messageList;
    }

    public GUILayout() {
        this(new HashMap<String, String>(), new HashMap<String, List<String>>());
    }

    public HashMap<String, String> getMessages() {
        return messages;
    }

    public void setMessages(HashMap<String, String> messages) {
        this.messages = messages;
    }

    public HashMap<String, List<String>> getMessageList() {
        return messageList;
    }

    public void setMessageList(HashMap<String, List<String>> messageList) {
        this.messageList = messageList;
    }

    public int getSlot(String path) {
        return Integer.parseInt(messages.get("Layout.Items." + path + ".Slot"));
    }

    public String getMessage(String path) {
        return me.davidml16.acubelets.localization.Text.markup(viewer,messages.get("Layout." + path));
    }

    public boolean getBoolean(String path) { return Boolean.parseBoolean(messages.get("Layout." + path)); }

    public int getInteger(String path) { return Integer.parseInt(messages.get("Layout." + path)); }

    public List<String> getMessageList(String message) {
        List<String> lines = new ArrayList<>();
        for(String line : messageList.getOrDefault("Layout." + message,List.of())) {
            lines.add(me.davidml16.acubelets.localization.Text.markup(viewer,line));
        }
        return lines;
    }

    public List<String> getMessageListPlaceholders(Player player, String message) {
        List<String> lines = new ArrayList<>();
        for(String line : messageList.getOrDefault("Layout." + message,List.of())) {
            if(!Main.get().isSetting("placeholderapi"))
                lines.add(me.davidml16.acubelets.localization.Text.markup(viewer,line));
            else
                lines.add(me.davidml16.acubelets.localization.Text.markup(player,PlaceholderAPI.setPlaceholders(player, line)));
        }
        return lines;
    }

}
