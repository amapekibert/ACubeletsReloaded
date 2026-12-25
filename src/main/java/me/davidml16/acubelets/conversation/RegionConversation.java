package me.davidml16.acubelets.conversation;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.localization.Text;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.entity.Player;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.HashMap;

/** Reuse the old prompt graph without Bukkit ConversationFactory's global timeout or raw chat delivery. */
public final class RegionConversation {
    private final Main main;
    private final Player player;
    private final ConversationContext context;
    private Prompt prompt;
    private ScheduledTask timeout;
    public RegionConversation(Main main,Player player,Prompt first){this.main=main;this.player=player;this.prompt=first;context=new ConversationContext(main,player,new HashMap<>());}
    public ConversationContext getContext(){return context;}
    public void begin(){
        main.getConversationHandler().start(player,this);
        Text.withViewer(player,()->{renew();display();});
    }
    private void renew(){
        if(timeout!=null)timeout.cancel();
        timeout=player.getScheduler().runDelayed(main,t->main.getConversationHandler().end(player,this),null,72000L);
    }
    public void input(String input){
        if(!main.getConversationHandler().isCurrent(player,this))return;
        Text.withViewer(player,()->{
            try{renew();prompt=prompt.acceptInput(context,input);display();}
            catch(RuntimeException e){main.getLogger().warning("Admin prompt failed: "+e);main.getConversationHandler().end(player,this);}
        });
    }
    public void refreshLanguage(){
        if(main.getConversationHandler().isCurrent(player,this))Text.withViewer(player,this::display);
    }
    private void display(){
        for(int i=0;i<64;i++){
            if(prompt==null||prompt==Prompt.END_OF_CONVERSATION||!main.getConversationHandler().isCurrent(player,this)){main.getConversationHandler().end(player,this);return;}
            Text.send(player,prompt.getPromptText(context));
            if(prompt.blocksForInput(context))return;
            prompt=prompt.acceptInput(context,null);
        }
        main.getConversationHandler().end(player,this);
    }
    public void close(){if(timeout!=null){timeout.cancel();timeout=null;}}
}
