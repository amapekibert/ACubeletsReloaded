package me.davidml16.acubelets.handlers;

import org.bukkit.Bukkit;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.Animation;
import me.davidml16.acubelets.animations.AnimationHandler;
import me.davidml16.acubelets.animations.AnimationSettings;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.CubeletOpener;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Profile;
import org.bukkit.entity.Player;

public class CubeletOpenHandler {

	private final Main main;

	public CubeletOpenHandler(Main main) {
		this.main = main;
	}

	private final java.util.concurrent.ConcurrentHashMap<java.util.UUID, Integer> pending=new java.util.concurrent.ConcurrentHashMap<>();
    public boolean isPending(java.util.UUID id){return id!=null&&pending.containsKey(id);}
    public boolean hasPending(){return !pending.isEmpty();}
    private boolean acquire(java.util.UUID id){if(id==null)return false;pending.merge(id,1,Integer::sum);return true;}
    public boolean claimReconciliation(java.util.UUID id){
        if(id==null||!main.isEnabled()||main.getPluginHandler().isReloading()||pending.putIfAbsent(id,1)!=null)return false;
        if(main.getCubeletCraftingHandler().isPending(id)||isDeliveringKeyRefunds(id)){release(id);return false;}
        return true;
    }
    public void release(java.util.UUID id){if(id==null)return;pending.computeIfPresent(id,(k,v)->v>1?v-1:null);if(!main.isEnabled())return;Player p=Bukkit.getPlayer(id);if(p!=null)me.davidml16.acubelets.utils.RegionTasks.entity(main,p,()->me.davidml16.acubelets.localization.KeyLocalization.refresh(p));}
    public void openCase(Player p,Profile profile,me.davidml16.acubelets.objects.Cubelet item,CubeletType type){
        var id=p.getUniqueId();var box=profile.getBoxOpened();
        if(main.getPluginHandler().isReloading()||type==null||box==null||!box.isWaiting()||main.getCubeletCraftingHandler().isPending(id)||!acquire(id))return;
        synchronized(profile){if(!profile.getCubelets().contains(item)){release(id);return;}}
        var op=java.util.UUID.randomUUID();var db=main.getDatabaseHandler();
        Runnable refund=()->db.refundOpen(op).whenComplete((ok,error)->{if(!Boolean.TRUE.equals(ok)) main.getLogger().severe("Opening refund needs reconciliation: "+op+" "+error);release(id);});
        db.reserveOpen(op,id,item).whenComplete((ok,error)->{
            if(error!=null){main.getLogger().severe("Opening reservation needs reconciliation: "+op+" "+error);release(id);return;}
            if(!Boolean.TRUE.equals(ok)){release(id);return;}
            if(!main.isEnabled()){refund.run();return;}
            schedulePlayer(p,()->{
                startAnimation(p,box,type,false,op,refund);
            },refund);
        });
    }
    /** Physical keys are returned through the durable physical-item mailbox. */
    public void openKey(Player p, Profile profile, CubeletMachine box, CubeletType type, org.bukkit.inventory.ItemStack clicked){
        var id=p.getUniqueId();
        if(type==null||box==null||clicked==null||!box.isWaiting()||type.getAllRewards().isEmpty()||main.getPluginHandler().isReloading()||main.getCubeletCraftingHandler().isPending(id)||!acquire(id))return;
        var expected=clicked.clone();expected.setAmount(1);
        int slot=p.getInventory().getHeldItemSlot();
        var op=java.util.UUID.randomUUID();var db=main.getDatabaseHandler();
        var credit=new me.davidml16.acubelets.objects.Cubelet(type);credit.setExpire(-1L);
        Runnable uncertain=()->{release(id);main.getLogger().severe("Physical key operation requires reconciliation: "+op);main.getLanguageHandler().send(p,"Cubelet.KeyReconciliation");};
        Runnable cancel=()->db.cancelKeyOpen(op).whenComplete((ok,error)->{if(error!=null||!Boolean.TRUE.equals(ok))uncertain.run();else release(id);});
        Runnable refund=()->db.refundOpen(op).whenComplete((ok,error)->{
            if(error!=null||!Boolean.TRUE.equals(ok)){uncertain.run();return;}
            release(id);main.getLanguageHandler().send(p,"Cubelet.KeyRefundQueued");
            deliverKeyRefunds(p);
        });
        String payload;try{payload=java.util.Base64.getEncoder().encodeToString(expected.serializeAsBytes());}catch(RuntimeException error){release(id);main.getLogger().warning("Could not serialize key: "+error);return;}
        db.prepareKeyOpen(op,id,credit,payload).whenComplete((ok,error)->{
            if(error!=null||!Boolean.TRUE.equals(ok)){uncertain.run();return;}
            if(!main.isEnabled()){cancel.run();return;}
            schedulePlayer(p,()->{
                var current=p.getInventory().getItem(slot);
                if(main.getPluginHandler().isReloading()||!box.isWaiting()||!p.getWorld().equals(box.getOriginalLocation().getWorld())||p.getLocation().distanceSquared(box.getOriginalLocation())>64||p.getInventory().getHeldItemSlot()!=slot||current==null||current.getAmount()<1||!current.isSimilar(expected)){cancel.run();return;}
                if(current.getAmount()==1)p.getInventory().setItem(slot,null);
                else{var remainder=current.clone();remainder.setAmount(current.getAmount()-1);p.getInventory().setItem(slot,remainder);}
                db.confirmKeyOpen(op).whenComplete((confirmed,failure)->{
                    if(failure!=null||!Boolean.TRUE.equals(confirmed)){uncertain.run();return;}
                    if(!main.isEnabled()){refund.run();return;}
                    schedulePlayer(p,()->{
                        startAnimation(p,box,type,true,op,refund);
                    },refund);
                });
            },cancel,uncertain);
        });
    }
    private final java.util.Set<java.util.UUID> deliveringKeys=java.util.concurrent.ConcurrentHashMap.newKeySet();
    public boolean isDeliveringKeyRefunds(java.util.UUID player){return deliveringKeys.contains(player);}
    /** Called on join, inventory close and immediately after a refund. One claim at a time per player. */
    public void deliverKeyRefunds(Player p){
        var id=p.getUniqueId();if(!main.isEnabled()||!deliveringKeys.add(id))return;
        var db=main.getDatabaseHandler();
        db.keyRefunds(id).whenComplete((rows,error)->{
            if(error!=null||rows==null||rows.isEmpty()){deliveringKeys.remove(id);return;}
            deliverNext(p,rows.iterator());
        });
    }
    private void deliverNext(Player p,java.util.Iterator<me.davidml16.acubelets.database.DatabaseHandler.KeyRefund> rows){
        var id=p.getUniqueId();var db=main.getDatabaseHandler();
        if(!rows.hasNext()||!main.isEnabled()){deliveringKeys.remove(id);return;}
        var row=rows.next();
        schedulePlayer(p,()->{
            if(p.getInventory().firstEmpty()<0){deliveringKeys.remove(id);return;}
            final org.bukkit.inventory.ItemStack item;
            try{item=org.bukkit.inventory.ItemStack.deserializeBytes(java.util.Base64.getDecoder().decode(row.payload()));}
            catch(RuntimeException error){main.getLogger().severe("Invalid key refund payload: "+row.id()+" "+error);deliveringKeys.remove(id);return;}
            db.changeKeyRefund(row.id(),"KEY_REFUND_READY","KEY_REFUND_DELIVERING").whenComplete((ok,error)->{
                if(error!=null||!Boolean.TRUE.equals(ok)){deliveringKeys.remove(id);return;}
                Runnable unclaim=()->db.changeKeyRefund(row.id(),"KEY_REFUND_DELIVERING","KEY_REFUND_READY").whenComplete((v,e)->deliveringKeys.remove(id));
                schedulePlayer(p,()->{
                    int slot=p.getInventory().firstEmpty();if(slot<0){unclaim.run();return;}
                    try{p.getInventory().setItem(slot,item);}
                    catch(RuntimeException ex){main.getLogger().severe("Key refund delivery needs reconciliation: "+row.id()+" "+ex);deliveringKeys.remove(id);return;}
                    db.changeKeyRefund(row.id(),"KEY_REFUND_DELIVERING","KEY_REFUND_DELIVERED").whenComplete((done,failure)->{
                        if(failure!=null||!Boolean.TRUE.equals(done)){main.getLogger().severe("Key refund delivery needs reconciliation: "+row.id());deliveringKeys.remove(id);return;}
                        main.getLanguageHandler().send(p,"Cubelet.KeyRefunded");deliverNext(p,rows);
                    });
                },unclaim,()->{main.getLogger().severe("Key refund delivery needs reconciliation: "+row.id());deliveringKeys.remove(id);});
            });
        },()->deliveringKeys.remove(id));
    }
    private void schedulePlayer(Player p,Runnable action,Runnable retired){schedulePlayer(p,action,retired,retired);}
    private void schedulePlayer(Player p,Runnable action,Runnable retired,Runnable failed){
        var claimed=new java.util.concurrent.atomic.AtomicBoolean();
        Runnable onceRetired=()->{
            if(!claimed.compareAndSet(false,true))return;
            // Entity retirement is invoked under Folia's critical locks. Defer
            // continuation so it cannot perform a nested scheduler/world operation.
            java.util.concurrent.CompletableFuture.runAsync(retired).exceptionally(error->{main.getLogger().warning("Opening retirement: "+error);return null;});
        };
        try{if(p.getScheduler().run(main,t->{if(claimed.compareAndSet(false,true)){
            try{action.run();}catch(RuntimeException error){main.getLogger().severe("Opening continuation failed: "+error);failed.run();}
        }},onceRetired)==null)onceRetired.run();}
        catch(RuntimeException error){onceRetired.run();}
    }
    private void startAnimation(Player p,CubeletMachine box,CubeletType type,boolean key,java.util.UUID operation,Runnable refund){
        // The player owner alone reads permissions, profile choice and location.
        final String selected;
        final CubeletOpener opener;
        try{
            if(box==null||type==null||!Bukkit.isOwnedByCurrentRegion(p)||main.getPluginHandler().isReloading()||!p.getWorld().equals(box.getOriginalLocation().getWorld())||p.getLocation().distanceSquared(box.getOriginalLocation())>64){refund.run();return;}
            opener=new CubeletOpener(p.getUniqueId(),p.getName());
            String choice=type.getAnimation();
            if(main.isSetting("AnimationsByPlayer")&&!key){
                Profile profile=main.getPlayerDataHandler().getData(p);if(profile==null){refund.run();return;}
                choice=profile.getAnimation();
                if("random".equalsIgnoreCase(choice))choice=main.getAnimationHandler().getRandomAnimation(p).getId();
                var setting=main.getAnimationHandler().getAnimationSetting(choice);
                if(setting==null||!main.getAnimationHandler().haveAnimationPermission(p,setting))choice=AnimationHandler.DEFAULT_ANIMATION;
            }else if("random".equalsIgnoreCase(choice))choice=main.getAnimationHandler().getRandomAnimation().getId();
            selected=choice;
        }catch(RuntimeException ex){main.getLogger().warning("Could not prepare animation: "+ex);refund.run();return;}
        Runnable start=()->{
            if(!main.isEnabled()||main.getPluginHandler().isReloading()||!main.getCubeletBoxHandler().getMachines().containsValue(box)){refund.run();return;}
            synchronized(box){
                if(!box.isWaiting()||main.getCubeletBoxHandler().getMachineByLocation(box.getOriginalLocation())!=box){refund.run();main.getLanguageHandler().send(p,"Admin.MachineBusy");return;}
                Animation animation=null;
                try{
                    box.setPlayerOpening(opener);
                    main.getHologramImplementation().clearLines(box);
                    animation=main.getAnimationHandler().getAnimation(selected);
                    if(animation==null)throw new IllegalStateException("No animation selected");
                    animation.setCubeletBox(box);animation.setCubeletType(type);animation.setOpenOperation(operation);animation.setOpenRefund(refund);animation.start();
                }catch(RuntimeException error){
                    try{if(animation!=null)animation.cancelFailedStart();}catch(RuntimeException cleanup){main.getLogger().warning("Animation cleanup: "+cleanup);}
                    box.resetLocation();box.setPlayerOpening(null);box.setLastReward(null);box.setLastDuplicationPoints(0);box.setState(me.davidml16.acubelets.enums.CubeletBoxState.EMPTY);
                    try{main.getHologramImplementation().reloadHologram(box);}catch(RuntimeException cleanup){main.getLogger().warning("Hologram cleanup: "+cleanup);}
                    main.getLogger().warning("Could not start animation: "+error);refund.run();return;
                }
            }
            me.davidml16.acubelets.utils.RegionTasks.entity(main,p,()->main.getHologramImplementation().reloadHolograms(p));
        };
        try{if(Bukkit.isOwnedByCurrentRegion(box.getOriginalLocation()))start.run();else Bukkit.getRegionScheduler().execute(main,box.getOriginalLocation(),start);}
        catch(RuntimeException error){main.getLogger().warning("Could not schedule animation: "+error);refund.run();}
    }
}
