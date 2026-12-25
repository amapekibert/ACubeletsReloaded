package me.davidml16.acubelets;

import com.cryptomorin.xseries.XMaterial;
import lombok.Getter;
import lombok.Setter;
import me.davidml16.acubelets.animations.Animation;
import me.davidml16.acubelets.animations.AnimationHandler;
import me.davidml16.acubelets.api.CubeletsAPI;
import me.davidml16.acubelets.api.PointsAPI;
import me.davidml16.acubelets.database.DatabaseHandler;
import me.davidml16.acubelets.events.*;
import me.davidml16.acubelets.handlers.*;
import me.davidml16.acubelets.holograms.HologramHandler;
import me.davidml16.acubelets.holograms.HologramImplementation;
import me.davidml16.acubelets.tasks.*;
import me.davidml16.acubelets.utils.ConfigUpdater;
import me.davidml16.acubelets.utils.FireworkUtil;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class Main extends JavaPlugin {

    public static ConsoleCommandSender log;
    private static Main main;
    @Getter
    private final List<String> templates = Collections.singletonList("example");
    @Getter
    private MetricsLite metrics;
    private CubeletsAPI cubeletsAPI;
    private PointsAPI pointsAPI;
    private me.davidml16.acubelets.localization.LocalePackets localePackets;
    @Getter
    private HologramTask hologramTask;
    private DataSaveTask dataSaveTask;
    private io.papermc.paper.threadedregions.scheduler.ScheduledTask rewardRecoveryTask;
    @Getter
    private LiveGuiTask liveGuiTask;
    private DataCacheTask dataCacheTask;
    @Getter
    private MachineEffectsTask machineEffectsTask;
    @Getter
    private LanguageHandler languageHandler;
    @Getter
    private DatabaseHandler databaseHandler;
    @Getter
    private PlayerDataHandler playerDataHandler;
    @Getter
    private CubeletTypesHandler cubeletTypesHandler;
    @Getter
    private CubeletRarityHandler cubeletRarityHandler;
    @Getter
    private CubeletRewardHandler cubeletRewardHandler;
    private CubeletMachineHandler cubeletMachineHandler;
    @Getter
    private HologramHandler hologramHandler;
    @Getter
    private CubeletOpenHandler cubeletOpenHandler;
    @Getter
    private AnimationHandler animationHandler;
    @Getter
    private CubeletCraftingHandler cubeletCraftingHandler;
    @Getter
    private EconomyHandler economyHandler;
    @Getter
    private LayoutHandler layoutHandler;
    @Getter
    private ConversationHandler conversationHandler;
    @Getter
    private TransactionHandler transactionHandler;
    @Getter
    private MenuHandler menuHandler;
    @Getter
    private FireworkUtil fireworkUtil;
    @Getter
    private PluginHandler pluginHandler;
    @Getter
    @Setter
    private volatile int playerCount;
    private Map<String, Object> settings;

    public static Main get() {
        return main;
    }

    @Override
    public void onEnable() {
        main = this;
        log = Bukkit.getConsoleSender();
        metrics = new MetricsLite(this, 7349);

        settings = Collections.synchronizedMap(new HashMap<>());

        saveDefaultConfig();
        try {
            ConfigUpdater.update(this, "config.yml", new File(main.getDataFolder(), "config.yml"), Collections.emptyList());
        } catch (IOException e) {
            e.printStackTrace();
        }
        reloadConfig();

        if (!XMaterial.supports(1, 16)) {
            getLogger().severe("***   Plugin only supports 1.16+ versions.");
            getLogger().severe("***   If you are using 1.8+ versions, please use the latest plugin version 2.1.8.");
            getLogger().severe("***   Or if you are using 1.13+ versions, please use the latest plugin version 2.4.7.");
            setEnabled(false);
            return;
        }





        registerSettings();

        pluginHandler = new PluginHandler(this);

        transactionHandler = new TransactionHandler(this);

        languageHandler = new LanguageHandler(this, getConfig().getString("Language","en"));
        languageHandler.pushMessages();

        databaseHandler = new DatabaseHandler(this);
        databaseHandler.openConnection();
        databaseHandler.loadTables();

        animationHandler = new AnimationHandler(this);
        animationHandler.loadAnimations();

        cubeletMachineHandler = new CubeletMachineHandler(this);
        cubeletMachineHandler.loadMachines();
        cubeletMachineHandler.setClickType(getConfig().getString("CubeletMachine.ClickType"));

        cubeletTypesHandler = new CubeletTypesHandler(this);
        cubeletTypesHandler.loadTypes();

        cubeletRarityHandler = new CubeletRarityHandler(this);
        cubeletRarityHandler.loadRarities();

        cubeletRewardHandler = new CubeletRewardHandler(this);
        cubeletRewardHandler.loadRewards();

        cubeletTypesHandler.printLog();

        economyHandler = new EconomyHandler();
        economyHandler.load();

        cubeletCraftingHandler = new CubeletCraftingHandler(this);
        cubeletCraftingHandler.loadCrafting();

        playerDataHandler = new PlayerDataHandler(this);
        databaseHandler.recoverOpens();
        databaseHandler.reportUnfinishedCrafts();

        hologramHandler = new HologramHandler(this);

        if (hologramHandler.getImplementation() == null) {
            getLogger().severe("*** HolographicDisplays, DecentHolograms or FancyHolograms is not installed or not enabled. ***");
            getLogger().severe("*** Now the plugin will be disabled. ***");
            setEnabled(false);
            return;
        }

        int distance = getConfig().getInt("Holograms.VisibilityDistance");
        hologramHandler.setVisibilityDistance(distance * distance);

        hologramHandler.getColorAnimation().setColors(getConfig().getStringList("Holograms.ColorAnimation"));

        hologramTask = new HologramTask(this);

        dataSaveTask = new DataSaveTask(this);

        dataCacheTask = new DataCacheTask(this);

        machineEffectsTask = new MachineEffectsTask(this);

        cubeletOpenHandler = new CubeletOpenHandler(this);
        economyHandler.recoverPaidCrafts(true);

        liveGuiTask = new LiveGuiTask(this);

        layoutHandler = new LayoutHandler(this);

        menuHandler = new MenuHandler(this);

        menuHandler.setClickType(getConfig().getString("Rewards.Preview.ClickType"));

        conversationHandler = new ConversationHandler(this);

        fireworkUtil = new FireworkUtil(this);

        cubeletsAPI = new CubeletsAPI(this);
        pointsAPI = new PointsAPI(this);

        registerCommands();
        registerEvents();
        localePackets = new me.davidml16.acubelets.localization.LocalePackets(this);
        localePackets.register();
        hologramHandler.getImplementation().loadHolograms();
        playerDataHandler.loadAllPlayerData();
        hologramTask.start();
        dataSaveTask.start();
        dataCacheTask.start();
        machineEffectsTask.start();
        rewardRecoveryTask=me.davidml16.acubelets.utils.RegionTasks.globalTimer(this,()->{cubeletRewardHandler.recoverSafeRewards();economyHandler.recoverPaidCrafts();},20,600);
        if (isSetting("LiveGuiUpdates")) liveGuiTask.start();

        playerCount = getServer().getOnlinePlayers().size();

        String authors = String.join(", ", getPluginMeta().getAuthors());

        PluginMeta pdf = getPluginMeta();
        log.sendMessage(Utils.translate("  &eACubelets Enabled!"));
        log.sendMessage(Utils.translate("    &aVersion: &b" + pdf.getVersion()));
        log.sendMessage(Utils.translate("    &aAuthor: &b" + authors));
        log.sendMessage("");

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new PlaceholderHook(this).register();
            settings.put("placeholderapi", true);
        } else {
            settings.put("placeholderapi", false);
        }

    }

    @Override
    public void onDisable() {

        PluginMeta pdf = getPluginMeta();
        String authors = String.join(", ", pdf.getAuthors());
        log.sendMessage("");
        log.sendMessage(Utils.translate("  &eACubelets Disabled!"));
        log.sendMessage(Utils.translate("    &aVersion: &b" + pdf.getVersion()));
        log.sendMessage(Utils.translate("    &aAuthor: &b" + authors));
        log.sendMessage("");

        if (rewardRecoveryTask != null) rewardRecoveryTask.cancel();
        if (cubeletRewardHandler != null) cubeletRewardHandler.stopEffects();
        if (localePackets != null) localePackets.close();
        if (conversationHandler != null) conversationHandler.close();
        if (playerDataHandler != null) playerDataHandler.saveAllPlayerDataAsync();
        if (liveGuiTask != null) liveGuiTask.stop();
        if (dataCacheTask != null) dataCacheTask.stop();
        if (animationHandler != null) {
            for (Animation task : new ArrayList<>(animationHandler.getTasks())) {
                try { task.abortShutdown(); } catch (RuntimeException e) { getLogger().warning("Animation shutdown failed: " + e); }
            }
            animationHandler.getTasks().clear();
            for (var entity : animationHandler.getEntities()) {
                if (entity != null) me.davidml16.acubelets.animations.AnimationMotion.remove(entity);
            }
            animationHandler.getEntities().clear();
        }
        me.davidml16.acubelets.animations.AnimationBlocks.clearOverlays();
        if (hologramHandler != null && hologramHandler.getImplementation() != null)
            hologramHandler.getImplementation().removeHolograms();

        if (hologramTask != null) hologramTask.stop();
        if (dataSaveTask != null) dataSaveTask.stop();
        if (machineEffectsTask != null) machineEffectsTask.stop();
        if (databaseHandler != null) databaseHandler.drainAndStop();
    }

    public void registerSettings() {
        settings.put("Crafting", getConfig().getBoolean("Crafting"));

        settings.put("Rewards.Broadcast", getConfig().getBoolean("Rewards.Broadcast"));

        settings.put("LoginReminder", getConfig().getBoolean("LoginReminder"));

        settings.put("CubeletsCommand", getConfig().getBoolean("NoCubelets.ExecuteCommand"));
        settings.put("NoCubelets.ExecuteCommand", getConfig().getBoolean("NoCubelets.ExecuteCommand"));
        settings.put("NoCubelets.Command", getConfig().getString("NoCubelets.Command"));
        settings.put("NoCubelets.Executor", getConfig().getString("NoCubelets.Executor"));

        settings.put("Rewards.Duplication.Enabled", getConfig().getBoolean("Rewards.Duplication.Enabled"));
        settings.put("Rewards.Duplication.PointsCommand", getConfig().getString("Rewards.Duplication.PointsCommand"));
        settings.put("Rewards.PermissionCommand", getConfig().getString("Rewards.PermissionCommand"));

        settings.put("NoGuiMode", getConfig().getBoolean("NoGuiMode"));

        settings.put("AnimationsByPlayer", getConfig().getBoolean("AnimationsByPlayer"));

        settings.put("SerializeBase64", getConfig().getBoolean("SerializeBase64"));
        settings.put("Rewards.AutoSorting", getConfig().getBoolean("Rewards.AutoSorting"));
        settings.put("UseKeys", getConfig().getBoolean("UseKeys"));

        settings.put("HDVisibleToAllPlayers", getConfig().getBoolean("Holograms.Duplication.VisibleToAllPlayers"));

        settings.put("LiveGuiUpdates", getConfig().getBoolean("LiveGuiUpdates"));

        settings.put("Rewards.Preview.Enabled", getConfig().getBoolean("Rewards.Preview.Enabled"));

        settings.put("GiftCubeletsCommand", getConfig().getBoolean("GiftCubeletsCommand"));

        settings.put("GiftMenuSpareHeadType", getConfig().getString("GiftMenuSpareHeadType"));
        settings.put("GiftMenuSpareHeadValue", getConfig().getString("GiftMenuSpareHeadValue"));
    }

    public boolean isSetting(String key) {
        return settings.containsKey(key) && (boolean) settings.get(key);
    }

    public String getSetting(String key) {
        return settings.containsKey(key) ? (String) settings.get(key) : "";
    }

    public DatabaseHandler getDatabase() {
        return databaseHandler;
    }

    public CubeletMachineHandler getCubeletBoxHandler() {
        return cubeletMachineHandler;
    }

    public HologramImplementation getHologramImplementation() {
        return hologramHandler.getImplementation();
    }

    public boolean playerHasPermission(Player p, String permission) {
        return p.hasPermission(permission) || p.isOp();
    }

    private void registerCommands() {
        String cubelets = getConfig().getString("Commands.Cubelets", "cubelets").toLowerCase(Locale.ROOT);
        String points = getConfig().getString("Commands.Points", "points").toLowerCase(Locale.ROOT);
        Command cubeletCommand = new me.davidml16.acubelets.commands.cubelets.CoreCommand(cubelets);
        Command pointsCommand = new me.davidml16.acubelets.commands.points.CoreCommand(points);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(cubelets, languageHandler.getMessage("AdminUI.CubeletsCommandDescription"), adaptCommand(cubeletCommand));
            event.registrar().register(points, languageHandler.getMessage("AdminUI.PointsCommandDescription"), adaptCommand(pointsCommand));
        });
    }

    private BasicCommand adaptCommand(Command command) {
        return new BasicCommand() {
            @Override
            public void execute(CommandSourceStack source, String[] args) {
                var sender=source.getSender();
                if(pluginHandler.isReloading()){getLanguageHandler().send(sender,"Admin.ReloadBusy");return;}
                me.davidml16.acubelets.localization.Text.withViewer(sender,()->command.execute(sender,command.getName(),args));
            }
            @Override
            public Collection<String> suggest(CommandSourceStack source, String[] args) {
                List<String> result = command.tabComplete(source.getSender(), command.getName(),
                        args.length == 0 ? new String[]{""} : args);
                return result == null ? List.of() : result;
            }
        };
    }

    private void registerEvents() {
        Bukkit.getPluginManager().registerEvents(new Event_Interact(this), this);
        Bukkit.getPluginManager().registerEvents(new Event_JoinQuit(this), this);
        Bukkit.getPluginManager().registerEvents(new me.davidml16.acubelets.localization.GroundKeyLocalization(this),this);
        Bukkit.getPluginManager().registerEvents(new Event_Damage(), this);
        Bukkit.getPluginManager().registerEvents(new Event_Menus(this), this);
        Bukkit.getPluginManager().registerEvents(new Event_Block(this), this);
    }

}
