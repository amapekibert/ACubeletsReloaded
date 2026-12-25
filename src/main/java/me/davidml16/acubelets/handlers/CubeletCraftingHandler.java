package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.enums.CraftType;
import me.davidml16.acubelets.objects.CraftIngredient;
import me.davidml16.acubelets.objects.CraftParent;
import me.davidml16.acubelets.objects.Profile;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CubeletCraftingHandler {

    private File file;
    private YamlConfiguration config;

    private final List<CraftParent> crafts;

    private final int inventorySizeRows = 6;
    private final int inventorySize = 6 * 9;

    private Main main;

    public CubeletCraftingHandler(Main main) {
        this.main = main;
        this.crafts = new java.util.concurrent.CopyOnWriteArrayList<>();
    }

    public File getFile() {
        return file;
    }

    public YamlConfiguration getConfig() {
        return config;
    }

    public List<CraftParent> getCrafts() {
        return crafts;
    }

    public int getInventorySize() {
        return inventorySize;
    }

    public int getInventorySizeRows() {
        return inventorySizeRows;
    }

    public CraftParent getCraftById(String id) {
        for (CraftParent craftParent : crafts) {
            if(craftParent.getCubeletType().equalsIgnoreCase(id))
                return craftParent;
        }
        return null;
    }

    public synchronized void saveConfig() {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void loadCrafting() {
        crafts.clear();

        file = new File(main.getDataFolder(), "cubelet-crafting.yml");
        config = YamlConfiguration.loadConfiguration(file);
        if(!file.exists()) {
            try {
                file.createNewFile();
                config.set("cubelet-crafting.crafts", new ArrayList<>());
                saveConfig();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        if(!config.contains("cubelet-crafting.settings.rows"))
            config.set("cubelet-crafting.settings.rows", 4);

        if(!config.contains("cubelet-crafting.crafts"))
            config.set("cubelet-crafting.crafts", new ArrayList<>());

        saveConfig();

        Main.log.sendMessage(Utils.translate("  &eLoading crafts:"));

        if(config.contains("cubelet-crafting.crafts")) {
            if (config.getConfigurationSection("cubelet-crafting.crafts") != null) {
                for (String cubeletType : config.getConfigurationSection("cubelet-crafting.crafts").getKeys(false)) {
                    if(!main.getCubeletTypesHandler().getTypes().containsKey(cubeletType)) continue;

                    int slot = config.getInt("cubelet-crafting.crafts." + cubeletType + ".slot");
                    if(slot > (inventorySize - 10) || slot < 0) continue;

                    List<CraftIngredient> ingredients = new ArrayList<>();
                    var section=config.getConfigurationSection("cubelet-crafting.crafts."+cubeletType+".ingredients");
                    boolean valid=true;
                    if(section!=null)for(String ingredientId:section.getKeys(false)){
                        String path=ingredientId+".";
                        String type=section.getString(path+"type","").toLowerCase(java.util.Locale.ROOT);
                        int amount=section.getInt(path+"amount",0);
                        if(amount<=0){valid=false;break;}
                        switch(type){
                            case "money" -> ingredients.add(new CraftIngredient(cubeletType,CraftType.MONEY,amount));
                            case "points" -> ingredients.add(new CraftIngredient(cubeletType,CraftType.POINTS,amount));
                            case "cubelet" -> {
                                String name=section.getString(path+"name");
                                if(name==null||!main.getCubeletTypesHandler().getTypes().containsKey(name)){valid=false;break;}
                                ingredients.add(new CraftIngredient(cubeletType,CraftType.CUBELET,name,amount));
                            }
                            default -> valid=false;
                        }
                        if(!valid)break;
                    }
                    if(!valid){main.getLogger().warning("Invalid crafting ingredients for "+cubeletType+"; recipe disabled");continue;}

                    crafts.add(new CraftParent(cubeletType, slot, ingredients));
                }
            }
        }

        if(crafts.size() == 0)
            Main.log.sendMessage(Utils.translate("    &cNo Cubelet crafts has been loaded!"));
        else
            Main.log.sendMessage(Utils.translate("    &b" + crafts.size() + " &aCubelet crafts loaded!"));
        Main.log.sendMessage(Utils.translate(""));

    }

    public synchronized void saveCrafting() {
        config.set("cubelet-crafting.crafts", new ArrayList<>());

        for(CraftParent original : crafts) {
            CraftParent craftParent=original.snapshot();
            config.set("cubelet-crafting.crafts." + craftParent.getCubeletType() + ".slot", craftParent.getSlot());
            config.set("cubelet-crafting.crafts." + craftParent.getCubeletType() + ".ingredients", new ArrayList<>());

            int i = 1;
            for(CraftIngredient craftIngredient : craftParent.getIngrediens()) {
                config.set("cubelet-crafting.crafts." + craftParent.getCubeletType() + ".ingredients." + i + ".type", craftIngredient.getCraftType().toString().toLowerCase());
                if(craftIngredient.getCraftType() == CraftType.CUBELET)
                    config.set("cubelet-crafting.crafts." + craftParent.getCubeletType() + ".ingredients." + i + ".name", craftIngredient.getName());
                config.set("cubelet-crafting.crafts." + craftParent.getCubeletType() + ".ingredients." + i + ".amount", craftIngredient.getAmount());

                i++;
            }
        }

        saveConfig();
    }

    public boolean haveIngredient(Player player, CraftIngredient ingredient) {
        if(ingredient==null||ingredient.getAmount()<=0)return false;
        Profile profile=main.getPlayerDataHandler().getData(player);
        if(profile==null)return false;
        return switch(ingredient.getCraftType()){
            case CUBELET -> profile.getCubelets().stream().filter(c->c.getType().equalsIgnoreCase(ingredient.getName())&&(c.getExpire()==-1||c.getExpire()>System.currentTimeMillis())).count()>=ingredient.getAmount();
            case POINTS -> profile.getLootPoints()>=ingredient.getAmount();
            case MONEY -> main.getEconomyHandler().getBalance(player)>=ingredient.getAmount();
        };
    }

    public boolean haveIngredients(Player player, CraftParent craft) {
        if(craft==null)return false;
        var snapshot=craft.snapshot();
        if(!haveNonMoneyIngredients(player,snapshot))return false;
        long money=snapshot.getIngrediens().stream().filter(i->i.getCraftType()==CraftType.MONEY).mapToLong(CraftIngredient::getAmount).sum();
        return money==0||main.getEconomyHandler().getBalance(player)>=money;
    }

    private final java.util.Set<java.util.UUID> pending=java.util.concurrent.ConcurrentHashMap.newKeySet();
    public boolean haveNonMoneyIngredients(Player player,CraftParent craft){
        java.util.Map<String,Long> counts=new java.util.HashMap<>();long points=0;
        Profile profile=main.getPlayerDataHandler().getData(player);
        if(profile==null||craft.getIngrediens().isEmpty())return false;
        for(CraftIngredient i:craft.getIngrediens()){
            if(i.getAmount()<=0)return false;
            if(i.getCraftType()==CraftType.CUBELET)counts.merge(i.getName().toLowerCase(java.util.Locale.ROOT),(long)i.getAmount(),Long::sum);
            else if(i.getCraftType()==CraftType.POINTS)points+=i.getAmount();
        }
        if(profile.getLootPoints()<points)return false;
        return counts.entrySet().stream().allMatch(e->profile.getCubelets().stream().filter(c->c.getType().equalsIgnoreCase(e.getKey())&&(c.getExpire()==-1||c.getExpire()>System.currentTimeMillis())).count()>=e.getValue());
    }
    public boolean hasPending(){return !pending.isEmpty();}
    public boolean isPending(java.util.UUID id){return pending.contains(id);}
    private record Reservation(Profile profile,java.util.List<me.davidml16.acubelets.objects.Cubelet> cases,long points,me.davidml16.acubelets.objects.Cubelet result){}
    private Reservation reserve(Player player,CraftParent craft){
        Profile profile=main.getPlayerDataHandler().getData(player);if(profile==null)return null;
        var type=main.getCubeletTypesHandler().getTypeBydId(craft.getCubeletType());if(type==null)return null;
        synchronized(profile){
            if(!haveNonMoneyIngredients(player,craft))return null;
            var available=new java.util.ArrayList<>(profile.getCubelets());
            var chosen=new java.util.ArrayList<me.davidml16.acubelets.objects.Cubelet>();long points=0;
            for(CraftIngredient i:craft.getIngrediens()){
                if(i.getCraftType()==CraftType.POINTS)points+=i.getAmount();
                if(i.getCraftType()==CraftType.CUBELET){
                    for(int k=0;k<i.getAmount();k++){
                        var c=available.stream().filter(x->x.getType().equalsIgnoreCase(i.getName())&&(x.getExpire()==-1||x.getExpire()>System.currentTimeMillis())).findFirst().orElse(null);
                        if(c==null)return null;available.remove(c);chosen.add(c);
                    }
                }
            }
            if(profile.getLootPoints()<points)return null;
            return new Reservation(profile,java.util.List.copyOf(chosen),points,new me.davidml16.acubelets.objects.Cubelet(type));
        }
    }
    public void craft(Player player,CraftParent craft,java.util.function.Consumer<Boolean> callback){
        var id=player.getUniqueId();if(craft==null||main.getPluginHandler().isReloading()||main.getCubeletOpenHandler().isPending(id)||!pending.add(id)){callback.accept(false);return;}
        // A running transaction must use exactly the same ingredients and price,
        // even when an administrator edits the recipe from another region.
        var snapshot=craft.snapshot();
        var r=reserve(player,snapshot);if(r==null){pending.remove(id);callback.accept(false);return;}
        var cost=snapshot.getIngrediens().stream().filter(i->i.getCraftType()==CraftType.MONEY).map(i->java.math.BigDecimal.valueOf(i.getAmount())).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
        var db=main.getDatabaseHandler();var economy=main.getEconomyHandler();var op=java.util.UUID.randomUUID();
        java.util.function.Consumer<Boolean> finish=ok->{pending.remove(id);if(main.isEnabled())me.davidml16.acubelets.utils.RegionTasks.entity(main,player,()->{main.getHologramImplementation().reloadHolograms(player);callback.accept(ok);});};
        java.util.function.BiConsumer<String,String> review=(expected,reason)->{
            main.getLogger().severe("Craft "+op+" requires reconciliation: "+reason);
            db.craftState(op,expected,"WITHDRAWING".equals(expected)?"DEBIT_UNKNOWN":"REFUND_UNKNOWN",reason).whenComplete((v,e)->finish.accept(false));
        };
        Runnable refund=()->db.transitionCraft(op,"PAID","REFUNDING").whenComplete((claimed,error)->{
            if(error!=null||!Boolean.TRUE.equals(claimed)){finish.accept(false);return;}
            economy.refund(player,cost).whenComplete((ok,e)->{
                if(e!=null){review.accept("REFUNDING","Refund outcome uncertain: "+e);return;}
                if(!Boolean.TRUE.equals(ok)){db.craftState(op,"REFUNDING","REFUND_DUE","Provider rejected refund").whenComplete((v,err)->finish.accept(false));return;}
                db.craftState(op,"REFUNDING","REFUNDED",null).whenComplete((v,err)->{if(err!=null)main.getLogger().severe("Refund succeeded but journal update failed: "+op);finish.accept(false);});
            });
        });
        Runnable commit=()->db.commitCraft(op,id,r.cases(),r.points(),r.result()).whenComplete((ok,error)->{
            if(error!=null){main.getLogger().severe("Craft "+op+" SQL outcome needs reconciliation: "+error);finish.accept(false);return;}
            if(!Boolean.TRUE.equals(ok)){refund.run();return;}
            finish.accept(true);
        });
        db.beginCraft(op,id,cost,economy.providerKey()).whenComplete((v,error)->{
            if(error!=null){finish.accept(false);return;}
            if(cost.signum()==0){commit.run();return;}
            economy.withdraw(player,cost).whenComplete((paid,e)->{
                if(e!=null){review.accept("WITHDRAWING","Withdrawal outcome uncertain: "+e);return;}
                if(!Boolean.TRUE.equals(paid)){db.craftState(op,"WITHDRAWING","DECLINED",null).whenComplete((x,err)->finish.accept(false));return;}
                db.craftState(op,"WITHDRAWING","PAID",null).whenComplete((x,err)->{
                    if(err!=null){main.getLogger().severe("Craft payment succeeded but journal update failed: "+op);finish.accept(false);return;}
                    commit.run();
                });
            });
        });
    }
}
