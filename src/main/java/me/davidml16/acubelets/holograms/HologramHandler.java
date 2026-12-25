package me.davidml16.acubelets.holograms;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.holograms.implementations.DecentHologramsImpl;
import me.davidml16.acubelets.holograms.implementations.HolographicDisplaysImpl;
import me.davidml16.acubelets.objects.ColorAnimation;
import me.davidml16.acubelets.objects.CubeletOpener;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

public class HologramHandler {

    private Main main;

    private HologramImplementation implementation;

    private ColorAnimation colorAnimation;
    private volatile String actualColor;

    private volatile int visibilityDistance = 75;

    public HologramHandler(Main main) {

        this.main = main;
        this.colorAnimation = new ColorAnimation();
        this.actualColor = "<red>";

        // Legacy hologram providers assume a primary thread. Use the native PacketEvents
        // renderer on Folia so per-viewer holograms are not dropped by external providers.
        boolean folia=me.davidml16.acubelets.animations.AnimationMotion.isFolia();
        if(!folia && main.getServer().getPluginManager().isPluginEnabled("HolographicDisplays")) implementation=new HolographicDisplaysImpl(main,this);
        else if(!folia && main.getServer().getPluginManager().isPluginEnabled("DecentHolograms")) implementation=new DecentHologramsImpl(main,this);
        else if(!folia && main.getServer().getPluginManager().isPluginEnabled("FancyHolograms")) implementation=selectFancyHolograms(main);
        else implementation=new me.davidml16.acubelets.holograms.implementations.PacketHologramsImpl(main,this);

    }

    private HologramImplementation selectFancyHolograms(Main main) {
        try {
            Class.forName("com.fancyinnovations.fancyholograms.api.FancyHolograms");
            return new me.davidml16.acubelets.holograms.implementations.FancyHologramsV3Impl(main, this);
        } catch (ClassNotFoundException ignored) {
        }
        try {
            Class.forName("de.oliver.fancyholograms.api.FancyHologramsPlugin");
            return new me.davidml16.acubelets.holograms.implementations.FancyHologramsImpl(main, this);
        } catch (ClassNotFoundException | LinkageError ignored) {
        }
        return new me.davidml16.acubelets.holograms.implementations.PacketHologramsImpl(main, this);
    }

    public HologramImplementation getImplementation() {
        return implementation;
    }

    public ColorAnimation getColorAnimation() {
        return colorAnimation;
    }

    public void setColorAnimation(ColorAnimation colorAnimation) {
        this.colorAnimation = colorAnimation;
    }

    public String getActualColor() {
        return actualColor;
    }

    public void setActualColor(String actualColor) {
        this.actualColor = actualColor;
    }

    public int getVisibilityDistance() {
        return visibilityDistance;
    }

    public void setVisibilityDistance(int visibilityDistance) {
        this.visibilityDistance = visibilityDistance;
    }

    public List<String> getLines(Player p) {
        List<String> lines = new ArrayList<String>();

        int available = 0;
        var profile=main.getPlayerDataHandler().getData(p);
        if(profile!=null)available=(int)profile.getCubelets().stream().filter(c->c.getExpire()<0||c.getExpire()>System.currentTimeMillis()).count();

        if(available > 0) {
            for(String line : main.getLanguageHandler().getMessageList(p,"Holograms.CubeletAvailable")) {
                lines.add(Utils.translate(line
                        .replaceAll("%blink%", actualColor)
                        .replaceAll("%cubelets_available%", String.valueOf(available))
                ));
            }
        } else {
            for(String line : main.getLanguageHandler().getMessageList(p,"Holograms.NoCubeletAvailable")) {
                lines.add(Utils.translate(line
                        .replaceAll("%blink%", actualColor)
                        .replaceAll("%cubelets_available%", String.valueOf(available))
                ));
            }
        };
        return lines;
    }

    public List<String> getLinesReward(Player p, CubeletOpener opening, Reward reward) {
        List<String> lines = new ArrayList<String>();

        if (p.getUniqueId().equals(opening.getUuid())) {
            for(String line : main.getLanguageHandler().getMessageList(p,"Holograms.Reward.New.Me")) {
                lines.add(Utils.translate(line
                        .replaceAll("%player%", opening.getName())
                        .replaceAll("%reward_name%", Matcher.quoteReplacement(reward.getName(p)))
                        .replaceAll("%cubelet_type%", Matcher.quoteReplacement(Utils.removeColors(reward.getParentCubelet().getName(p))))
                        .replaceAll("%reward_rarity%",  Matcher.quoteReplacement(reward.getRarityName(p)))
                ));
            }
        } else {
            for(String line : main.getLanguageHandler().getMessageList(p,"Holograms.Reward.New.Other")) {
                lines.add(Utils.translate(line
                        .replaceAll("%player%", opening.getName())
                        .replaceAll("%reward_name%", Matcher.quoteReplacement(reward.getName(p)))
                        .replaceAll("%cubelet_type%", Matcher.quoteReplacement(Utils.removeColors(reward.getParentCubelet().getName(p))))
                        .replaceAll("%reward_rarity%",  Matcher.quoteReplacement(reward.getRarityName(p)))
                ));
            }
        }

        return lines;
    }

    public List<String> getLinesRewardDuplicated(Reward reward, int duplicatePoints) { return getLinesRewardDuplicated(null,reward,duplicatePoints); }
    public List<String> getLinesRewardDuplicated(Player p, Reward reward, int duplicatePoints) {
        List<String> lines = new ArrayList<String>();

        for(String line : main.getLanguageHandler().getMessageList(p,"Holograms.Reward.Duplicate")) {
            lines.add(Utils.translate(line
                    .replaceAll("%points%", ""+duplicatePoints)
                    .replaceAll("%reward_name%", Matcher.quoteReplacement(reward.getName(p)))
                    .replaceAll("%cubelet_type%", Matcher.quoteReplacement(Utils.removeColors(reward.getParentCubelet().getName(p))))
                    .replaceAll("%reward_rarity%",  Matcher.quoteReplacement(reward.getRarityName(p)))
            ));
        }

        return lines;
    }

}
