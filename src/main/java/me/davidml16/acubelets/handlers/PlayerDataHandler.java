package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.AnimationHandler;
import me.davidml16.acubelets.objects.Profile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

public class PlayerDataHandler {

	public ConcurrentHashMap<UUID, Profile> data = new ConcurrentHashMap<UUID, Profile>();

	public ConcurrentHashMap<UUID, Long> disconnectCacheTime = new ConcurrentHashMap<UUID, Long>();

	private Main main;
	public PlayerDataHandler(Main main) {
		this.main = main;
	}

	public ConcurrentHashMap<UUID, Profile> getPlayersData() {
		return data;
	}

	public ConcurrentHashMap<UUID, Long> getDisconnectCacheTime() {
		return disconnectCacheTime;
	}

	public Profile getData(Player p) {
		return data.get(p.getUniqueId());
	}

	public Profile getData(UUID uuid) {
		return data.get(uuid);
	}

	public Long getDisconnectTime(UUID uuid) {
		return disconnectCacheTime.get(uuid);
	}

	public synchronized void addDisconnectTime(UUID uuid, Long time) {
		disconnectCacheTime.put(uuid, time);
	}

    public synchronized void expireDisconnected(UUID uuid, long now) {
        Long disconnected = disconnectCacheTime.get(uuid);
        if (loading.contains(uuid) || main.getCubeletOpenHandler().isDeliveringKeyRefunds(uuid) || main.getCubeletOpenHandler().isPending(uuid) || main.getCubeletCraftingHandler().isPending(uuid) || main.getAnimationHandler().getTasks().stream().anyMatch(a -> {var opener=a.getCubeletBox().getPlayerOpening();return opener!=null&&uuid.equals(opener.getUuid());})) return;
        if (disconnected != null && now - disconnected >= 60000 && disconnectCacheTime.remove(uuid, disconnected)){data.remove(uuid);skins.remove(uuid);}
    }

	public boolean playerExists(Player p) {
		return data.containsKey(p.getUniqueId());
	}

    private final ConcurrentHashMap<UUID,com.destroystokyo.paper.profile.PlayerProfile> skins=new ConcurrentHashMap<>();
    public com.destroystokyo.paper.profile.PlayerProfile skin(UUID id){var value=skins.get(id);return value==null?null:value.clone();}
    private final java.util.Set<UUID> loading=ConcurrentHashMap.newKeySet();
    public synchronized void publishLoaded(UUID id,Profile profile){data.putIfAbsent(id,profile);}
    public synchronized void loadPlayerData(Player p) {
        UUID id=p.getUniqueId(); String name=p.getName();skins.put(id,p.getPlayerProfile().clone());
        disconnectCacheTime.remove(id);
        // Keep the same object on quick reconnect: outstanding operations refer to it.
        Profile existing=data.get(id);
        if(existing!=null){existing.setPlayerName(name);main.getDatabaseHandler().saveProfileAsync(existing);notifyLoaded(p,existing);return;}
        if(!loading.add(id))return;
        main.getDatabaseHandler().loadProfile(id,name).whenComplete((profile,error)->{
            if(error!=null){loading.remove(id);main.getLogger().severe("Profile load failed for "+id+": "+error);RegionTasks.entity(main,p,()->main.getLanguageHandler().send(p,"Admin.ProfileLoadFailed"));return;}
            synchronized(this){data.putIfAbsent(id,profile);loading.remove(id);}
            Player online=Bukkit.getPlayer(id);
            if(online!=null){Profile loaded=data.get(id);if(loaded!=null)notifyLoaded(online,loaded);}
        });
    }
    private void notifyLoaded(Player p,Profile profile){
        RegionTasks.entity(main,p,()->{
            if(data.get(profile.getUuid())!=profile)return;
            main.getHologramImplementation().reloadHolograms(p);
            me.davidml16.acubelets.localization.KeyLocalization.refresh(p);
            main.getCubeletOpenHandler().deliverKeyRefunds(p);
            if(main.isSetting("LoginReminder")&&!profile.getCubelets().isEmpty())for(String line:main.getLanguageHandler().getMessageList(p,"Cubelet.LoginReminder"))
                me.davidml16.acubelets.localization.Text.send(p,line.replace("%amount%",Integer.toString(profile.getCubelets().size())).replace("%player%",p.getName()));
        });
    }

	public void loadAllPlayerData() {
		// Preserve cached objects across reconnects and reloads.
		for (Player p : Bukkit.getServer().getOnlinePlayers()) {
			RegionTasks.entity(main, p, () -> loadPlayerData(p));
		}
	}

	public void saveAllPlayerDataAsync() {
		for(Profile profile:data.values())main.getDatabaseHandler().saveProfileAsync(profile);
	}

	public void saveAllPlayerDataSync() {
		for (Player p : Bukkit.getServer().getOnlinePlayers()) {
			main.getDatabaseHandler().saveProfileSync(getData(p));
		}
	}

}
