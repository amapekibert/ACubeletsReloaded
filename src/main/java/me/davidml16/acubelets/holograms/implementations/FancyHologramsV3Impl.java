package me.davidml16.acubelets.holograms.implementations;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.holograms.HologramHandler;
import me.davidml16.acubelets.holograms.HologramImplementation;
import me.davidml16.acubelets.localization.Text;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.utils.RepeatingTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Per-viewer nonpersistent packet holograms for FancyHolograms v3+
 * ({@code com.fancyinnovations.fancyholograms.api.*}), accessed reflectively so
 * the plugin builds cleanly without a v3 compile-time dependency and supports
 * both FancyHolograms v2 and v3 at runtime.
 */
public final class FancyHologramsV3Impl implements HologramImplementation {

    private final Main main;
    private final HologramHandler handler;
    private final Map<CubeletMachine, Map<UUID, Entry>> entries = new ConcurrentHashMap<>();
    private final Map<CubeletMachine, Visual> visuals = new ConcurrentHashMap<>();
    private final Map<Viewer, Long> revisions = new ConcurrentHashMap<>();
    private final AtomicLong revision = new AtomicLong();

    private final Method fancyGet;
    private final Method getRegistry;
    private final Method getHologramFactory;
    private final Method getController;
    private final Method registryRegister;
    private final Method registryUnregister;
    private final Method controllerRefresh;
    private final Method hologramGetData;
    private final Method dataSetLocation;
    private final Method dataSetPersistent;
    private final Method dataSetVisibility;
    private final Method dataSetVisibilityDistance;
    private final Method textDataSetText;
    private final Method itemDataSetItemStack;
    private final Method manualAddDistantViewer;
    private final Method manualRemove;
    private final Constructor<?> textDataCtor;
    private final Constructor<?> itemDataCtor;
    private final Object visibilityManual;

    private record Entry(Object text, Object icon) {}
    private record Viewer(CubeletMachine box, UUID uuid) {}
    private record Visual(Function<Player, List<String>> lines, ItemStack icon, boolean openerOnly) {}

    public FancyHologramsV3Impl(Main main, HologramHandler handler) {
        this.main = main;
        this.handler = handler;
        try {
            Class<?> apiClass = Class.forName("com.fancyinnovations.fancyholograms.api.FancyHolograms");
            Class<?> registryClass = Class.forName("com.fancyinnovations.fancyholograms.api.HologramRegistry");
            Class<?> controllerClass = Class.forName("com.fancyinnovations.fancyholograms.api.HologramController");
            Class<?> hologramClass = Class.forName("com.fancyinnovations.fancyholograms.api.hologram.Hologram");
            Class<?> dataClass = Class.forName("com.fancyinnovations.fancyholograms.api.data.HologramData");
            Class<?> textDataClass = Class.forName("com.fancyinnovations.fancyholograms.api.data.TextHologramData");
            Class<?> itemDataClass = Class.forName("com.fancyinnovations.fancyholograms.api.data.ItemHologramData");
            Class<?> visibilityClass = Class.forName("com.fancyinnovations.fancyholograms.api.data.property.Visibility");
            Class<?> manualClass = Class.forName("com.fancyinnovations.fancyholograms.api.data.property.Visibility$ManualVisibility");

            this.fancyGet = apiClass.getMethod("get");
            this.getRegistry = apiClass.getMethod("getRegistry");
            this.getHologramFactory = apiClass.getMethod("getHologramFactory");
            this.getController = apiClass.getMethod("getController");

            this.registryRegister = registryClass.getMethod("register", hologramClass);
            this.registryUnregister = registryClass.getMethod("unregister", hologramClass);
            this.controllerRefresh = controllerClass.getMethod("refreshHologram", hologramClass, Player.class);
            this.hologramGetData = hologramClass.getMethod("getData");

            this.dataSetLocation = dataClass.getMethod("setLocation", Location.class);
            this.dataSetPersistent = dataClass.getMethod("setPersistent", boolean.class);
            this.dataSetVisibility = dataClass.getMethod("setVisibility", visibilityClass);
            this.dataSetVisibilityDistance = dataClass.getMethod("setVisibilityDistance", int.class);

            this.textDataSetText = textDataClass.getMethod("setText", List.class);
            this.itemDataSetItemStack = itemDataClass.getMethod("setItemStack", ItemStack.class);

            this.manualAddDistantViewer = manualClass.getMethod("addDistantViewer", hologramClass, UUID.class);
            this.manualRemove = manualClass.getMethod("remove", hologramClass);

            this.textDataCtor = textDataClass.getConstructor(String.class, Location.class);
            this.itemDataCtor = itemDataClass.getConstructor(String.class, Location.class);
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object manual = Enum.valueOf((Class<Enum>) visibilityClass, "MANUAL");
            this.visibilityManual = manual;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Incompatible FancyHolograms v3 API", e);
        }
    }

    private void manager(Runnable task) {
        if (!AnimationMotion.isFolia() && Bukkit.isPrimaryThread()) task.run();
        else if (Bukkit.isGlobalTickThread() || !main.isEnabled()) task.run();
        else if (main.isEnabled()) RegionTasks.global(main, task);
    }

    private void request(Player player, CubeletMachine box, Supplier<List<String>> lines, ItemStack icon) {
        UUID uuid = player.getUniqueId();
        Viewer key = new Viewer(box, uuid);
        long rev = revision.incrementAndGet();
        revisions.put(key, rev);
        Location position = box.getLocation();
        double height = box.getBlockHeight();
        ItemStack copy = icon == null ? null : icon.clone();
        RegionTasks.entity(main, player, () -> {
            if (!Objects.equals(revisions.get(key), rev)) return;
            boolean visible = main.getCubeletBoxHandler().getMachineByLocation(box.getOriginalLocation()) == box
                    && player.getWorld().equals(position.getWorld())
                    && player.getLocation().distanceSquared(position) <= handler.getVisibilityDistance();
            List<String> result = visible
                    ? lines.get().stream().map(l -> Text.resolvedMarkup(player, l)).toList()
                    : List.of();
            manager(() -> {
                if (!Objects.equals(revisions.get(key), rev)) return;
                if (visible) render(uuid, box, position, height, result, copy);
                else {
                    var map = entries.get(box);
                    if (map != null) remove(map.remove(uuid));
                }
            });
        });
    }

    private void remove(Object h) {
        if (h == null) return;
        try {
            manualRemove.invoke(null, h);
            Object api = fancyGet.invoke(null);
            Object registry = getRegistry.invoke(api);
            registryUnregister.invoke(registry, h);
        } catch (ReflectiveOperationException e) {
            main.getLogger().warning("FancyHolograms v3 remove failed: " + e);
        }
    }

    private void remove(Entry e) {
        if (e != null) {
            remove(e.text());
            remove(e.icon());
        }
    }

    @SuppressWarnings("unchecked")
    private void render(UUID viewer, CubeletMachine box, Location position, double height, List<String> lines, ItemStack icon) {
        var map = entries.computeIfAbsent(box, b -> new ConcurrentHashMap<>());
        var old = map.get(viewer);
        try {
            Object api = fancyGet.invoke(null);
            Object registry = getRegistry.invoke(api);
            Function<Object, Object> factory = (Function<Object, Object>) getHologramFactory.invoke(api);
            Object controller = getController.invoke(api);
            Player onlineViewer = Bukkit.getPlayer(viewer);

            var loc = position.clone().add(.5, height + .45 + Math.max(0, lines.size() - 1) * .13, .5);
            var text = lines.stream().filter(l -> !l.contains("%reward_icon%")).toList();
            Object h;
            if (old == null) {
                Object data = textDataCtor.newInstance("acubelets_" + UUID.randomUUID(), loc);
                dataSetPersistent.invoke(data, false);
                dataSetVisibility.invoke(data, visibilityManual);
                dataSetVisibilityDistance.invoke(data, main.getConfig().getInt("Holograms.VisibilityDistance"));
                textDataSetText.invoke(data, new ArrayList<>(text));
                h = factory.apply(data);
                manualAddDistantViewer.invoke(null, h, viewer);
                registryRegister.invoke(registry, h);
            } else {
                h = old.text();
                Object data = hologramGetData.invoke(h);
                dataSetLocation.invoke(data, loc);
                textDataSetText.invoke(data, new ArrayList<>(text));
                if (onlineViewer != null) controllerRefresh.invoke(controller, h, onlineViewer);
            }

            Object item = old == null ? null : old.icon();
            if (icon != null && lines.stream().anyMatch(l -> l.contains("%reward_icon%"))) {
                var iconLocation = position.clone().add(.5, height + .35, .5);
                if (item == null) {
                    Object data = itemDataCtor.newInstance("acubelets_icon_" + UUID.randomUUID(), iconLocation);
                    itemDataSetItemStack.invoke(data, icon.clone());
                    dataSetPersistent.invoke(data, false);
                    dataSetVisibility.invoke(data, visibilityManual);
                    dataSetVisibilityDistance.invoke(data, main.getConfig().getInt("Holograms.VisibilityDistance"));
                    item = factory.apply(data);
                    manualAddDistantViewer.invoke(null, item, viewer);
                    registryRegister.invoke(registry, item);
                } else {
                    Object data = hologramGetData.invoke(item);
                    dataSetLocation.invoke(data, iconLocation);
                    itemDataSetItemStack.invoke(data, icon.clone());
                    if (onlineViewer != null) controllerRefresh.invoke(controller, item, onlineViewer);
                }
            } else if (item != null) {
                remove(item);
                item = null;
            }
            map.put(viewer, new Entry(h, item));
        } catch (ReflectiveOperationException e) {
            main.getLogger().warning("FancyHolograms v3 render failed: " + e);
        }
    }

    @Override public void loadHolograms() { for (Player p : Bukkit.getOnlinePlayers()) loadHolograms(p); }
    @Override public void loadHolograms(Player p) { for (var b : main.getCubeletBoxHandler().getMachines().values()) loadHolograms(p, b); }
    @Override public void loadHolograms(CubeletMachine b) { for (Player p : Bukkit.getOnlinePlayers()) loadHolograms(p, b); }
    @Override public void loadHolograms(Player p, CubeletMachine b) { reloadHologram(p, b); }

    @Override
    public void removeHolograms() {
        visuals.clear();
        revisions.clear();
        manager(() -> {
            for (var map : entries.values()) map.values().forEach(this::remove);
            entries.clear();
        });
    }

    @Override
    public void removeHolograms(Player p) {
        UUID uuid = p.getUniqueId();
        revisions.keySet().removeIf(k -> k.uuid().equals(uuid));
        manager(() -> {
            for (var map : entries.values()) remove(map.remove(uuid));
        });
    }

    @Override
    public void removeHolograms(CubeletMachine b) {
        visuals.remove(b);
        revisions.keySet().removeIf(k -> k.box() == b);
        manager(() -> {
            var map = entries.remove(b);
            if (map != null) map.values().forEach(this::remove);
        });
    }

    @Override
    public void reloadHolograms() {
        handler.setActualColor(handler.getColorAnimation().nextColor());
        for (Player p : Bukkit.getOnlinePlayers()) reloadHolograms(p);
    }

    @Override
    public void reloadHolograms(Player p) {
        for (var b : main.getCubeletBoxHandler().getMachines().values()) reloadHologram(p, b);
    }

    @Override
    public void reloadHologram(CubeletMachine b) {
        if (b.isWaiting()) visuals.remove(b);
        for (Player p : Bukkit.getOnlinePlayers()) reloadHologram(p, b);
    }

    @Override
    public void reloadHologram(Player p, CubeletMachine b) {
        var visual = visuals.get(b);
        var opener = b.getPlayerOpening();
        if (b.isWaiting()) request(p, b, () -> handler.getLines(p), null);
        else if (visual != null && (!visual.openerOnly() || (opener != null && opener.getUuid().equals(p.getUniqueId()))))
            request(p, b, () -> visual.lines().apply(p), visual.icon());
        else {
            UUID uuid = p.getUniqueId();
            Viewer key = new Viewer(b, uuid);
            long rev = revision.incrementAndGet();
            revisions.put(key, rev);
            manager(() -> {
                if (!Objects.equals(revisions.get(key), rev)) return;
                var map = entries.get(b);
                if (map != null) remove(map.remove(uuid));
                revisions.remove(key, rev);
            });
        }
    }

    @Override public void clearLines(CubeletMachine b) { removeHolograms(b); }
    @Override public void clearHolograms(CubeletMachine b) { removeHolograms(b); }
    @Override public void moveHologram(CubeletMachine b) { reloadHologram(b); }

    @Override
    public void rewardHologram(CubeletMachine b, Reward r) {
        var opener = b.getPlayerOpening();
        if (opener == null) return;
        visuals.put(b, new Visual(p -> handler.getLinesReward(p, opener, r), r.getIcon().clone(), false));
        reloadHologram(b);
    }

    @Override
    public void showTextAndIcon(CubeletMachine b, Function<Player, List<String>> lines, ItemStack item) {
        visuals.put(b, new Visual(lines, item == null ? null : item.clone(), false));
        reloadHologram(b);
    }

    @Override public void moveHologramShowTextAndIcon(CubeletMachine b, List<String> lines) { reloadHologram(b); }

    @Override
    public RepeatingTask duplicationRewardHologram(CubeletMachine b, Reward r) {
        return new RepeatingTask(main, b.getOriginalLocation(), 0, 1) {
            int points;

            @Override
            public void run() {
                int max = b.getLastDuplicationPoints();
                points = Math.min(max, points + Math.max(1, max / 40));
                int value = points;
                visuals.put(b, new Visual(p -> handler.getLinesRewardDuplicated(p, r, value), r.getIcon().clone(), !main.isSetting("HDVisibleToAllPlayers")));
                reloadHologram(b);
            }
        };
    }
}
