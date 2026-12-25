package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.conversation.RegionConversation;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ConversationHandler implements Listener {
    private final Main main;
    private final ConcurrentHashMap<UUID,RegionConversation> conversations=new ConcurrentHashMap<>();
    public ConversationHandler(Main main){this.main=main;main.getServer().getPluginManager().registerEvents(this,main);}
    public void start(Player player,RegionConversation session){var old=conversations.put(player.getUniqueId(),session);if(old!=null)old.close();}
    public boolean haveConversation(Player player){return conversations.containsKey(player.getUniqueId());}
    public boolean isCurrent(Player player,RegionConversation session){return conversations.get(player.getUniqueId())==session;}
    public void end(Player player,RegionConversation session){if(conversations.remove(player.getUniqueId(),session))session.close();}
    public void refreshLanguage(Player player){var session=conversations.get(player.getUniqueId());if(session!=null)session.refreshLanguage();}
    public void removeConversation(Player player){var session=conversations.remove(player.getUniqueId());if(session!=null)session.close();}
    public void close(){conversations.values().forEach(RegionConversation::close);conversations.clear();}
    @EventHandler(priority=EventPriority.LOWEST)
    public void chat(AsyncChatEvent event){
        var player=event.getPlayer();var session=conversations.get(player.getUniqueId());if(session==null)return;
        event.setCancelled(true);
        String input=PlainTextComponentSerializer.plainText().serialize(event.message());
        player.getScheduler().run(main,t->{if(!main.getPluginHandler().isReloading()&&isCurrent(player,session))session.input(input);},null);
    }
}
