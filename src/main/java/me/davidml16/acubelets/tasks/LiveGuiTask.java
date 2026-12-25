package me.davidml16.acubelets.tasks;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.player.CubeletsMenu;
import me.davidml16.acubelets.objects.*;
import me.davidml16.acubelets.utils.*;
import me.davidml16.acubelets.utils.TimeAPI.TimeUtils;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import java.util.*;
public class LiveGuiTask {
    private final Main main;
    private ScheduledTask task;
    public LiveGuiTask(Main main){this.main=main;}
    public int getId(){return task==null?0:1;}
    public void start(){stop();task=Bukkit.getGlobalRegionScheduler().runAtFixedRate(main,t->{
        for(Menu menu:main.getMenuHandler().getOpenedMenus().values()) if(menu instanceof CubeletsMenu) {
            var player=menu.getOwner();
            player.getScheduler().run(main,ignored->{
                if(main.getPluginHandler().isReloading()||main.getMenuHandler().getOpenedMenu(player)!=menu)return;
                Object items=menu.getAttribute(Menu.AttrType.CUBELET_DISPLAYED_CUBELETS_ATTR);
                if(!(items instanceof List<?> displayed))return;
                var layout=main.getLayoutHandler().getLayout("opencubelet",player);
                for(Object o:displayed) if(o instanceof DisplayedCubelet d){
                    var cubelet=d.getCubelet(); var type=cubelet.getCubeletType(); if(type==null)continue;
                    long now=System.currentTimeMillis();
                    boolean available=cubelet.getExpire()<0||cubelet.getExpire()>now;
                    List<String> lore=new ArrayList<>();
                    for(String line:available?type.getLoreAvailable(player):type.getLoreExpired(player)) {
                        if(line.equals("%description%")){lore.addAll(type.getDescription(player));continue;}
                        lore.add(Utils.translate(line.replace("%received%",TimeUtils.millisToLongDHMS(player,now-cubelet.getReceived())).replace("%expires%",cubelet.getExpire()<0?layout.getMessage("NoneExpiration"):TimeUtils.millisToLongDHMS(player,cubelet.getExpire()-now))));
                    }
                    final org.bukkit.inventory.ItemStack[] rendered={null};
                    me.davidml16.acubelets.localization.Text.withViewer(player,()->rendered[0]=new ItemBuilder(d.getItem()).setLore(lore).toItemStack());
                    var item=rendered[0]; d.setItem(item);
                    var inventory=player.getOpenInventory().getTopInventory();
                    if(d.getSlot()>=0&&d.getSlot()<inventory.getSize()) inventory.setItem(d.getSlot(),item);
                }
            },null);
        }
    },1,20);}
    public void stop(){if(task!=null){task.cancel();task=null;}}
}
