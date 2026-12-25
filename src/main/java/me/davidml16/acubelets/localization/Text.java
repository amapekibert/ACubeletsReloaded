package me.davidml16.acubelets.localization;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import io.github.miniplaceholders.api.MiniPlaceholders;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.RegionTasks;
import java.util.regex.Pattern;
import java.util.Locale;

/** MiniMessage is preserved until the final Adventure component boundary. */
public final class Text {
    private static final LegacyComponentSerializer LEGACY=LegacyComponentSerializer.builder().character('§').hexColors().useUnusualXRepeatedCharacterHexFormat().build();
    private static final MiniMessage MINI=MiniMessage.miniMessage();
    private static final Pattern CODES=Pattern.compile("(?i)(?:[&§]x(?:[&§][0-9a-f]){6}|[&§]#[0-9a-f]{6}|\\{#[0-9a-f]{6}\\}|[&§][0-9a-fk-or])");
    private static final String[] COLORS={"black","dark_blue","dark_green","dark_aqua","dark_red","dark_purple","gold","gray","dark_gray","blue","green","aqua","red","light_purple","yellow","white"};
    private static final ThreadLocal<CommandSender> VIEWER=new ThreadLocal<>();
    private Text() {}
    public static String ui(String key){return Main.get().getLanguageHandler().getMessage(viewer(),"AdminUI."+key);}
    public static CommandSender viewer(){return VIEWER.get();}
    public static void withViewer(CommandSender viewer,Runnable action){
        CommandSender previous=VIEWER.get(); VIEWER.set(viewer);
        try{action.run();}finally{if(previous==null)VIEWER.remove();else VIEWER.set(previous);}
    }
    public static String markup(CommandSender viewer,String input){
        if(input==null)return "";
        var m=CODES.matcher(input);StringBuilder out=new StringBuilder();
        while(m.find()){
            String code=m.group().toLowerCase(Locale.ROOT);String tag;
            if(code.length()==2){int color=Character.digit(code.charAt(1),16);tag=color>=0?"<reset><"+COLORS[color]+">":switch(code.charAt(1)){
                case 'k'->"<obfuscated>";case 'l'->"<bold>";case 'm'->"<strikethrough>";case 'n'->"<underlined>";case 'o'->"<italic>";default->"<reset>";};
            }else{String hex=code.charAt(1)=='x'?code.substring(2).replace("&","").replace("§",""):code.substring(2,8);tag="<reset><#"+hex+">";}
            m.appendReplacement(out,java.util.regex.Matcher.quoteReplacement(tag));
        }
        return m.appendTail(out).toString();
    }
    public static Component component(CommandSender viewer,String input) {
        String source=markup(viewer,input); if(source.isEmpty())return Component.empty();
        if(viewer==null)viewer=VIEWER.get();
        if(Bukkit.getPluginManager().isPluginEnabled("MiniPlaceholders")){
            if(viewer instanceof Player p&&!Bukkit.isOwnedByCurrentRegion(p))return MINI.deserialize(source);
            return MiniHook.parse(viewer,source);
        }
        return MINI.deserialize(source);
    }
    public static Component item(String input){return component(viewer(),input).decorationIfAbsent(TextDecoration.ITALIC,TextDecoration.State.FALSE);}
    public static String plain(String input){return PlainTextComponentSerializer.plainText().serialize(MINI.deserialize(markup(null,input)));}
    public static String serialize(Component input){return MINI.serialize(input);}
    public static String resolvedMarkup(CommandSender viewer,String input){return serialize(component(viewer,input));}
    /** Only for external APIs that cannot accept Components. */
    public static String legacy(CommandSender viewer,String input){return LEGACY.serialize(component(viewer,input));}
    public static void send(CommandSender sender,String input){
        if(sender instanceof Player p && !Bukkit.isOwnedByCurrentRegion(p)){RegionTasks.entity(Main.get(),p,()->send(p,input));return;}
        sender.sendMessage(component(sender,input));
    }
    public static void send(CommandSender sender,Component input){
        if(sender instanceof Player p && !Bukkit.isOwnedByCurrentRegion(p)){RegionTasks.entity(Main.get(),p,()->send(p,input));return;}
        sender.sendMessage(input);
    }
    public static void send(CommandSender sender,String... lines){for(String line:lines)send(sender,line);}
    private static final class MiniHook {
        static Component parse(CommandSender viewer,String input){
            if(viewer==null)return MINI.deserialize(input,MiniPlaceholders.globalPlaceholders());
            return MINI.deserialize(input,viewer,MiniPlaceholders.globalPlaceholders(),MiniPlaceholders.audiencePlaceholders());
        }
    }
}
