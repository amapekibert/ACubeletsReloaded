package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.effects.MachineEffectModel;
import me.davidml16.acubelets.effects.SimpleParticle;
import me.davidml16.acubelets.enums.Rotation;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.utils.StringUtils;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.block.Action;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

public class CubeletMachineHandler {

    private final ConcurrentHashMap<Location, CubeletMachine> machines;
    private final Main main;
    private File file;
    private YamlConfiguration config;
    private volatile String cubeletMachineClickType;
    private final java.util.List<java.util.Map<String,Object>> unloaded=new java.util.ArrayList<>();

    public CubeletMachineHandler(Main main) {
        this.main = main;
        this.machines = new ConcurrentHashMap<Location, CubeletMachine>();
    }

    public ConcurrentHashMap<Location, CubeletMachine> getMachines() {
        return machines;
    }

    public File getFile() {
        return file;
    }

    public YamlConfiguration getConfig() {
        return config;
    }

    public CubeletMachine getMachineByLocation(Location loc) {
        return machines.get(loc);
    }

    public synchronized void createMachine(Location loc, double blockHeight) {
        CubeletMachine machine = new CubeletMachine(loc, blockHeight, blockHeight, Rotation.SOUTH);
        machines.put(loc, machine);
        main.getHologramImplementation().loadHolograms(machine);

        saveMachines();
    }

    public boolean removeMachine(Location loc) {
        CubeletMachine machine = machines.get(loc);
        if(machine==null)return false;
        synchronized(machine){
            if(!machine.isWaiting()||!machines.remove(loc,machine))return false;
            main.getHologramImplementation().removeHolograms(machine);
            main.getHologramImplementation().clearHolograms(machine);
        }
        saveMachines();return true;
    }

    public synchronized void saveMachines() {
        config.set("machines", new ArrayList<>());

        int i = 1;
        for (CubeletMachine bx : machines.values()) {
            config.set("machines." + i + ".location.world", bx.getOriginalLocation().getWorld().getName());
            config.set("machines." + i + ".location.x", bx.getOriginalLocation().getBlockX());
            config.set("machines." + i + ".location.y", bx.getOriginalLocation().getBlockY());
            config.set("machines." + i + ".location.z", bx.getOriginalLocation().getBlockZ());
            config.set("machines." + i + ".rotation", bx.getRotation().toString());
            config.set("machines." + i + ".blockHeight", bx.getBlockHeight());
            config.set("machines." + i + ".permanentBlockHeight", bx.getPermanentBlockHeight());
            config.set("machines." + i + ".idleEffect.type", bx.getBlockEffectModel().name());
            config.set("machines." + i + ".idleEffect.particle", bx.getBlockEffectParticle().particle().name());
            i++;
        }

        for(var entry:unloaded){for(var value:entry.entrySet())config.set("machines."+i+"."+value.getKey(),value.getValue());i++;}
        saveConfig();
    }

    public synchronized void saveConfig() {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void loadMachines() {
        machines.clear();unloaded.clear();
        file=new File(main.getDataFolder(),"machines.yml");
        config=YamlConfiguration.loadConfiguration(file);
        if(!file.exists()){config.set("machines",new ArrayList<>());saveConfig();}
        var section=config.getConfigurationSection("machines");
        if(section!=null)for(String id:section.getKeys(false)){
            var row=section.getConfigurationSection(id);if(row==null)continue;
            String worldName=row.getString("location.world","");World world=Bukkit.getWorld(worldName);
            if(world==null){rememberUnloaded(config,id);main.getLogger().warning("Machine world not loaded: "+worldName+"; configuration preserved");continue;}
            var loc=new Location(world,row.getInt("location.x"),row.getInt("location.y"),row.getInt("location.z"));
            double height=row.getDouble("blockHeight",.875);
            var machine=new CubeletMachine(loc,height,row.getDouble("permanentBlockHeight",height),StringUtils.getEnum(row.getString("rotation","SOUTH"),Rotation.class).orElse(Rotation.SOUTH));
            machine.setBlockEffectModel(StringUtils.getEnum(row.getString("idleEffect.type","NONE"),MachineEffectModel.class).orElse(MachineEffectModel.NONE));
            var particle=StringUtils.getEnum(row.getString("idleEffect.particle","FLAME"),Particle.class).orElse(Particle.FLAME);
            machine.setBlockEffectParticle(SimpleParticle.of(particle).parseData(""));machines.put(loc,machine);
        }
        main.getLogger().info("Loaded "+machines.size()+" case machines; "+unloaded.size()+" waiting for world load.");
    }

    private void rememberUnloaded(YamlConfiguration cfg,String i){
        var section=cfg.getConfigurationSection("machines."+i);if(section==null)return;
        var values=new java.util.LinkedHashMap<String,Object>();section.getValues(true).forEach((k,v)->{if(!(v instanceof org.bukkit.configuration.ConfigurationSection))values.put(k,v);});unloaded.add(values);
    }
    public synchronized void worldLoaded(World world){
        var it=unloaded.iterator();while(it.hasNext()){
            var row=it.next();if(!world.getName().equals(row.get("location.world")))continue;
            var cfg=new YamlConfiguration();row.forEach(cfg::set);
            var loc=new Location(world,cfg.getInt("location.x"),cfg.getInt("location.y"),cfg.getInt("location.z"));
            var rotation=StringUtils.getEnum(cfg.getString("rotation","SOUTH"),Rotation.class).orElse(Rotation.SOUTH);
            double height=cfg.getDouble("blockHeight",.875);
            var machine=new CubeletMachine(loc,height,cfg.getDouble("permanentBlockHeight",height),rotation);
            machine.setBlockEffectModel(StringUtils.getEnum(cfg.getString("idleEffect.type","NONE"),MachineEffectModel.class).orElse(MachineEffectModel.NONE));
            var particle=StringUtils.getEnum(cfg.getString("idleEffect.particle","FLAME"),Particle.class).orElse(Particle.FLAME);
            machine.setBlockEffectParticle(SimpleParticle.of(particle).parseData(""));
            machines.put(loc,machine);it.remove();main.getHologramImplementation().loadHolograms(machine);
        }
    }

    public void setClickType(String clickType) {
        if (Arrays.asList("LEFT", "RIGHT", "BOTH").contains(clickType))
            this.cubeletMachineClickType = clickType.toUpperCase();
        else this.cubeletMachineClickType = "BOTH";
    }

    public boolean isClickType(Action action) {
        if (cubeletMachineClickType.equalsIgnoreCase("BOTH"))
            return (action == Action.LEFT_CLICK_BLOCK || action == Action.RIGHT_CLICK_BLOCK);
        else if (cubeletMachineClickType.equalsIgnoreCase("LEFT")) return (action == Action.LEFT_CLICK_BLOCK);
        else if (cubeletMachineClickType.equalsIgnoreCase("RIGHT")) return (action == Action.RIGHT_CLICK_BLOCK);
        return false;
    }

}
