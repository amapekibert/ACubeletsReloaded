package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.localization.Text;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Immutable catalog snapshots; locale selection is per recipient, never global. */
public final class LanguageHandler {
    private final Main main;
    private volatile String language;
    private volatile boolean clientLocale=true;
    private volatile Map<String, YamlConfiguration> catalogs = Map.of();
    private final Map<UUID, String> clients = new ConcurrentHashMap<>();
    public LanguageHandler(Main main, String language) { this.main=main; setLanguage(language); }
    public static String normalize(String s) { return s == null ? "" : s.toLowerCase(Locale.ROOT).replace('-', '_'); }
    public String getLanguage() { return language; }
    public void setLanguage(String s) { language=normalize(s); if(language.isBlank())language="en"; clientLocale=main.getConfig().getBoolean("ClientLocale",true); }
    public boolean setClient(UUID id, String locale) { if(id==null || locale==null) return false; String n=normalize(locale); return !n.equals(clients.put(id,n)); }
    public void initializeClient(UUID id,String locale){if(id!=null&&locale!=null)clients.putIfAbsent(id,normalize(locale));}
    public void forget(UUID id) { clients.remove(id); }
    public List<String> candidates(CommandSender sender) {
        LinkedHashSet<String> keys = new LinkedHashSet<>();
        if (clientLocale && sender instanceof Player p) {
            String raw=clients.get(p.getUniqueId());
            if(raw==null)raw=org.bukkit.Bukkit.isOwnedByCurrentRegion(p)?normalize(p.locale().toLanguageTag()):language;
            keys.add(raw); keys.add(raw.split("_",2)[0]);
        }
        keys.add(language); keys.add(language.split("_",2)[0]); keys.add("en"); keys.remove("");
        return List.copyOf(keys);
    }
    public String checkLanguage(String lang) { String n=normalize(lang); return catalogs.containsKey(n)?n:"en"; }
    public FileConfiguration getConfig() { return catalogs.getOrDefault(language,catalogs.getOrDefault("en",new YamlConfiguration())); }
    public Object value(CommandSender sender,String key) {
        var snapshot=catalogs;
        for(String l:candidates(sender)) { var c=snapshot.get(l); if(c!=null && c.isSet(key)) return c.get(key); }
        return null;
    }
    private String format(CommandSender sender,String s) {
        Object prefix=value(sender,"Prefix");
        return Text.markup(sender,withPrefix(s,prefix));
    }
    private String withPrefix(String text,Object prefix) {
        String p=prefix instanceof String str?str:"";

        return text.replace("%prefix%",p);
    }
    public void send(CommandSender sender,String key) {
        if(sender instanceof Player p&&!org.bukkit.Bukkit.isOwnedByCurrentRegion(p)){me.davidml16.acubelets.utils.RegionTasks.entity(main,p,()->send(p,key));return;}
        Object value=value(sender,key); if(!(value instanceof String text)||text.isEmpty())return;
        Object prefix=value(sender,"Prefix");
        Text.send(sender,withPrefix(text,prefix));
    }
    public void sendArgs(CommandSender sender,String key,String args){Text.send(sender,getMessage(sender,key).replace("%args%",net.kyori.adventure.text.minimessage.MiniMessage.miniMessage().escapeTags(args)));}
    public String getPrefix() { return getMessage(Text.viewer(),"Prefix"); }
    public String getPrefix(CommandSender sender) { return getMessage(sender,"Prefix"); }
    public String getMessage(String key) { return getMessage(Text.viewer(),key); }
    public String getMessage(CommandSender sender,String key) { Object v=value(sender,key); return v instanceof String s?format(sender,s):""; }
    public boolean isEmptyMessage(String key) { return getMessage(key).isEmpty(); }
    public List<String> getMessageList(String key) { return getMessageList(Text.viewer(),key); }
    public List<String> getMessageList(CommandSender sender,String key) {
        Object v=value(sender,key); if(v instanceof String s) return List.of(format(sender,s));
        if(!(v instanceof List<?> list)) return List.of();
        return list.stream().filter(String.class::isInstance).map(String.class::cast).map(s->format(sender,s)).toList();
    }
    public Set<String> availableLocales(){return Set.copyOf(catalogs.keySet());}
    private Object valueForLocale(String locale,String key){
        var snapshot=catalogs;var keys=new LinkedHashSet<String>();String normalized=normalize(locale);
        keys.add(normalized);keys.add(normalized.split("_",2)[0]);keys.add(language);keys.add(language.split("_",2)[0]);keys.add("en");
        for(String candidate:keys){var catalog=snapshot.get(candidate);if(catalog!=null&&catalog.isSet(key))return catalog.get(key);}
        return null;
    }
    public String getMessageForLocale(String locale,String key){
        Object value=valueForLocale(locale,key);return value instanceof String text?Text.markup(null,text):"";
    }
    public List<String> getMessageListForLocale(String locale,String key){
        Object value=valueForLocale(locale,key);return value instanceof List<?> list?list.stream().filter(String.class::isInstance).map(String.class::cast).map(v->Text.markup(null,v)).toList():List.of();
    }
    public void loadLanguage(String lang) {
        if(!lang.matches("[a-zA-Z0-9_-]+")) return;
        String path="language/messages_"+lang+".yml";
        File file=new File(main.getDataFolder(),path);
        try(InputStream in=main.getResource(path)) {
            if(in==null) return;
            if(!file.exists()) { main.saveResource(path,false); return; }
            var defaults=YamlConfiguration.loadConfiguration(new InputStreamReader(in,StandardCharsets.UTF_8));
            var existing=YamlConfiguration.loadConfiguration(file);
            boolean changed=false;
            for(String key:defaults.getKeys(true)) if(!defaults.isConfigurationSection(key) && !existing.isSet(key)) { existing.set(key,defaults.get(key)); changed=true; }
            if(changed) existing.save(file);
        } catch(IOException e) { main.getLogger().warning("Language resource: "+e.getMessage()); }
    }
    public void pushMessages() {
        // Bundled languages are listed in a resource, not in Java. Any messages_*.yml is discovered.
        try(InputStream in=main.getResource("language/bundled.txt")) {
            if(in!=null) try(var reader=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))) { reader.lines().filter(s->!s.isBlank()).forEach(this::loadLanguage); }
        } catch(IOException e) { main.getLogger().warning(e.toString()); }
        Map<String,YamlConfiguration> loaded=new HashMap<>();
        File[] files=new File(main.getDataFolder(),"language").listFiles();
        if(files!=null) for(File f:files) if(f.isFile() && f.getName().matches("messages_[a-zA-Z0-9_-]+\\.yml")) {
            try { var c=new YamlConfiguration(); c.load(f); loaded.put(normalize(f.getName().substring(9,f.getName().length()-4)),c); }
            catch(Exception e) { main.getLogger().warning("Invalid locale file "+f+": "+e.getMessage()); }
        }
        catalogs=Map.copyOf(loaded);
        main.getLogger().info("Loaded locales: "+catalogs.keySet());
    }
}
