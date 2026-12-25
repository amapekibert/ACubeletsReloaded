package me.davidml16.acubelets.utils.economy;

import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.AsyncEconomy;
import org.bukkit.Bukkit;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Only use the modern provider's native async API; never wrap arbitrary legacy providers in worker threads. */
public final class UnlockedEconomy {
    private static final String PLUGIN="ACubelets";
    private final AsyncEconomy provider;
    private final String providerKey;
    private UnlockedEconomy(AsyncEconomy provider,String providerKey){this.provider=provider;this.providerKey=providerKey;}
    public String providerKey(){return providerKey;}
    public static UnlockedEconomy setup(){
        var direct=Bukkit.getServicesManager().getRegistration(AsyncEconomy.class);
        if(direct!=null)return new UnlockedEconomy(direct.getProvider(),direct.getPlugin().getName()+":"+direct.getProvider().getClass().getName());
        var registered=Bukkit.getServicesManager().getRegistration(Economy.class);
        if(registered==null)return null;
        Economy economy=registered.getProvider();
        return economy.async().map(async->new UnlockedEconomy(async,registered.getPlugin().getName()+":"+economy.getClass().getName())).orElse(null);
    }
    public CompletableFuture<BigDecimal> balance(UUID player){return provider.balance(PLUGIN,player);}
    public CompletableFuture<Boolean> withdraw(UUID player,BigDecimal amount){
        if(amount.signum()<0)return CompletableFuture.completedFuture(false);
        return provider.withdraw(PLUGIN,player,amount).thenApply(r->validate(r,amount));
    }
    public CompletableFuture<Boolean> deposit(UUID player,BigDecimal amount){
        if(amount.signum()<0)return CompletableFuture.completedFuture(false);
        return provider.deposit(PLUGIN,player,amount).thenApply(r->validate(r,amount));
    }
    private static boolean validate(net.milkbowl.vault2.economy.EconomyResponse response,BigDecimal requested){
        if(response==null||response.type==null||response.amount==null)throw new IllegalStateException("Missing economy response fields");
        if(response.transactionSuccess()){
            if(response.amount.abs().compareTo(requested)!=0)throw new IllegalStateException("Provider returned a different transaction amount: "+response.amount+" expected="+requested);
            return true;
        }
        if(response.amount.signum()!=0)throw new IllegalStateException("Provider reported failure with a nonzero modified amount: "+response.amount);
        return false;
    }
}
