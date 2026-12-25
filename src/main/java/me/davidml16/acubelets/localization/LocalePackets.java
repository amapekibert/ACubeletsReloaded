package me.davidml16.acubelets.localization;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.*;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientSettings;
import com.github.retrooper.packetevents.wrapper.configuration.client.WrapperConfigClientSettings;
import me.davidml16.acubelets.Main;
import org.bukkit.entity.Player;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import java.util.ArrayList;

public final class LocalePackets extends PacketListenerAbstract {
    private final Main main;
    public LocalePackets(Main main) { this.main=main; }
    public void register() { PacketEvents.getAPI().getEventManager().registerListener(this); }
    public void close() { PacketEvents.getAPI().getEventManager().unregisterListener(this); KeyLocalization.clear(); }
    public static void refresh(Main main,Player p){
        if(main.getPluginHandler().isReloading())return;
        KeyLocalization.refresh(p);
        var menu=main.getMenuHandler().getOpenedMenu(p);
        if(menu!=null)menu.reloadMyMenu();
        main.getHologramImplementation().reloadHolograms(p);
    }
    public static void languageChanged(Main main,Player p){
        if(main.getPluginHandler().isReloading())return;
        main.getConversationHandler().refreshLanguage(p);
        refresh(main,p);
    }
    @Override public void onPacketSend(PacketSendEvent event){
        var id=event.getUser().getUUID();if(id==null)return;
        var type=event.getPacketType();
        if(type==PacketType.Play.Server.WINDOW_ITEMS){
            var packet=new WrapperPlayServerWindowItems(event);boolean changed=false;
            var items=new ArrayList<com.github.retrooper.packetevents.protocol.item.ItemStack>();
            for(var item:packet.getItems()){var next=KeyLocalization.packet(id,item);items.add(next);changed|=next!=item;}
            if(changed)packet.setItems(items);
            var carried=packet.getCarriedItem().orElse(null);var next=KeyLocalization.packet(id,carried);
            if(next!=carried){packet.setCarriedItem(next);changed=true;}
            if(changed)event.markForReEncode(true);
        }else if(type==PacketType.Play.Server.SET_SLOT){
            var packet=new WrapperPlayServerSetSlot(event);var item=packet.getItem();var next=KeyLocalization.packet(id,item);
            if(next!=item){packet.setItem(next);event.markForReEncode(true);}
        }else if(type==PacketType.Play.Server.SET_CURSOR_ITEM){
            var packet=new WrapperPlayServerSetCursorItem(event);var item=packet.getStack();var next=KeyLocalization.packet(id,item);
            if(next!=item){packet.setStack(next);event.markForReEncode(true);}
        }else if(type==PacketType.Play.Server.SET_PLAYER_INVENTORY){
            var packet=new WrapperPlayServerSetPlayerInventory(event);var item=packet.getStack();var next=KeyLocalization.packet(id,item);
            if(next!=item){packet.setStack(next);event.markForReEncode(true);}
        }
    }
    @Override public void onPacketReceive(PacketReceiveEvent event) {
        String locale;
        if(event.getPacketType()==PacketType.Play.Client.CLIENT_SETTINGS) locale=new WrapperPlayClientSettings(event).getLocale();
        else if(event.getPacketType()==PacketType.Configuration.Client.CLIENT_SETTINGS) locale=new WrapperConfigClientSettings(event).getLocale();
        else return;
        var id=event.getUser().getUUID();
        if(id==null) return;
        if(!main.getLanguageHandler().setClient(id,locale)) return;
        if(event.getPlayer() instanceof Player p) p.getScheduler().run(main,task->languageChanged(main,p),null);
    }
}
