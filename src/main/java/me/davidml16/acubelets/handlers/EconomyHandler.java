package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.utils.economy.*;
import me.davidml16.acubelets.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.*;

public class EconomyHandler {
    private ACEconomy economy;
    private volatile UnlockedEconomy unlocked;
    private volatile String recoveryProviderKey;
    private final java.util.Set<UUID> recovering=ConcurrentHashMap.newKeySet();
    private final java.util.Set<UUID> providerWarnings=ConcurrentHashMap.newKeySet();
    public boolean isRecovering(UUID id){return recovering.contains(id);}
    private record Quote(BigDecimal balance,long time,Object token){}
    private final ConcurrentMap<UUID,Quote> quotes=new ConcurrentHashMap<>();
    private final java.util.Set<UUID> loading=ConcurrentHashMap.newKeySet();
    public void load(){
        if(!Bukkit.getPluginManager().isPluginEnabled("Vault")&&!Bukkit.getPluginManager().isPluginEnabled("VaultUnlocked"))return;
        try{unlocked=UnlockedEconomy.setup();}catch(LinkageError e){Main.get().getLogger().info("Native VaultUnlocked async API not available");}
        recoveryProviderKey=unlocked==null?null:unlocked.providerKey()+":"+Main.get().getConfig().getString("EconomyRecoveryNamespace","default");
        if(unlocked==null&&!me.davidml16.acubelets.animations.AnimationMotion.isFolia())economy=new ACVault().setup();
    }
    public void forget(UUID player){quotes.remove(player);}
    public boolean isLoaded(){return unlocked!=null||economy!=null;}
    public boolean isNativeAsync(){return unlocked!=null;}
    public String providerKey(){return recoveryProviderKey;}
    public CompletableFuture<BigDecimal> refresh(Player player){
        UUID id=player.getUniqueId();
        if(unlocked==null)return CompletableFuture.completedFuture(BigDecimal.valueOf(economy==null?0:economy.getBalance(player)));
        Object token=new Object();
        quotes.compute(id,(key,old)->new Quote(old==null?BigDecimal.ZERO:old.balance(),old==null?0:old.time(),token));
        return safe(()->unlocked.balance(id)).thenApply(value->{
            quotes.computeIfPresent(id,(key,old)->old.token()==token?new Quote(value,System.nanoTime(),token):old);
            return value;
        });
    }
    /** Cached balance for cosmetic GUI state. Actual affordability is decided by the withdrawal response. */
    public double getBalance(Player player){
        if(unlocked==null)return economy==null?0:economy.getBalance(player);
        UUID id=player.getUniqueId();Quote q=quotes.get(id);
        if((q==null||q.time()==0||System.nanoTime()-q.time()>TimeUnit.SECONDS.toNanos(2))&&loading.add(id)){
            refresh(player).whenComplete((value,error)->loading.remove(id));
        }
        return q==null?0:q.balance().doubleValue();
    }
    public CompletableFuture<Boolean> withdraw(Player player,BigDecimal amount){
        if(amount.signum()<0)return CompletableFuture.completedFuture(false);
        if(amount.signum()==0)return CompletableFuture.completedFuture(true);
        if(unlocked!=null){UUID id=player.getUniqueId();quotes.remove(id);return safe(()->unlocked.withdraw(id,amount)).whenComplete((ok,e)->quotes.remove(id));}
        return legacyTransaction(player,amount,false);
    }
    public CompletableFuture<Boolean> refund(Player player,BigDecimal amount){
        if(amount.signum()<0)return CompletableFuture.completedFuture(false);
        if(amount.signum()==0)return CompletableFuture.completedFuture(true);
        if(unlocked!=null){UUID id=player.getUniqueId();quotes.remove(id);return safe(()->unlocked.deposit(id,amount)).whenComplete((ok,e)->quotes.remove(id));}
        return legacyTransaction(player,amount,true);
    }
    /** Recover a known debit that was not committed to the case database. */
    public void recoverPaidCrafts(){recoverPaidCrafts(false);}
    public void recoverPaidCrafts(boolean startup){
        var main=Main.get();if(!main.isEnabled()||main.getPluginHandler().isReloading())return;var db=main.getDatabaseHandler();
        (startup?db.recoverZeroCostCrafts():CompletableFuture.<Void>completedFuture(null)).thenCompose(v->db.paidCrafts()).thenAccept(rows->{for(var row:rows){
            if(row.cost().signum()!=0&&unlocked==null){if(providerWarnings.add(row.operation()))main.getLogger().warning("Cannot automatically refund craft "+row.operation()+": native async provider unavailable");continue;}
            if(row.cost().signum()!=0&&!java.util.Objects.equals(row.providerKey(),providerKey())){if(providerWarnings.add(row.operation()))main.getLogger().warning("Craft "+row.operation()+" belongs to a different or unrecorded economy provider; verify provider before refund");continue;}
            providerWarnings.remove(row.operation());
            if(main.getCubeletCraftingHandler().isPending(row.player())||!recovering.add(row.operation()))continue;
            db.transitionCraft(row.operation(),row.state(),"REFUNDING").thenCompose(claimed->{
                if(!claimed)return CompletableFuture.completedFuture(false);
                CompletableFuture<Boolean> payment=row.cost().signum()==0?CompletableFuture.completedFuture(true):safe(()->unlocked.deposit(row.player(),row.cost()));
                return payment.handle((ok,error)->db.craftState(row.operation(),"REFUNDING",error!=null?"REFUND_UNKNOWN":Boolean.TRUE.equals(ok)?"REFUNDED":"REFUND_DUE",error!=null?error.toString():Boolean.TRUE.equals(ok)?null:"Provider rejected refund").thenApply(v->true)).thenCompose(f->f);
            }).whenComplete((ok,error)->{recovering.remove(row.operation());if(error!=null)main.getLogger().severe("Recovered craft requires reconciliation "+row.operation()+": "+error);});
        }}).exceptionally(error->{main.getLogger().severe("Craft recovery failed: "+error);return null;});
    }
    private static <T> CompletableFuture<T> safe(java.util.function.Supplier<CompletableFuture<T>> call){try{return java.util.Objects.requireNonNull(call.get());}catch(RuntimeException e){return CompletableFuture.failedFuture(e);}}
    private CompletableFuture<Boolean> legacyTransaction(Player player,BigDecimal amount,boolean deposit){
        if(!(economy instanceof ACVault vault))return CompletableFuture.completedFuture(false);
        CompletableFuture<Boolean> result=new CompletableFuture<>();
        Runnable action=()->{try{result.complete(deposit?vault.deposit(player,amount.doubleValue()):vault.withdraw(player,amount.doubleValue()));}catch(RuntimeException e){result.completeExceptionally(e);}};
        if(Bukkit.isPrimaryThread())action.run();else if(Main.get().isEnabled())Bukkit.getGlobalRegionScheduler().run(Main.get(),t->action.run());else result.completeExceptionally(new IllegalStateException("Plugin disabled"));
        return result;
    }
    // Compatibility for existing callers; new code must consume transaction results.
    public void addBalance(Player player,double amount){refund(player,BigDecimal.valueOf(amount));}
    public void removeBalance(Player player,double amount){withdraw(player,BigDecimal.valueOf(amount));}
}
