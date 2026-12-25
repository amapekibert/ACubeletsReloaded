package me.davidml16.acubelets.utils;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.rewards.Reward;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

public class MessageUtils {

    public enum DefaultFontInfo {

        A('A', 5),
        a('a', 5),
        B('B', 5),
        b('b', 5),
        C('C', 5),
        c('c', 5),
        D('D', 5),
        d('d', 5),
        E('E', 5),
        e('e', 5),
        F('F', 5),
        f('f', 4),
        G('G', 5),
        g('g', 5),
        H('H', 5),
        h('h', 5),
        I('I', 3),
        i('i', 1),
        J('J', 5),
        j('j', 5),
        K('K', 5),
        k('k', 4),
        L('L', 5),
        l('l', 1),
        M('M', 5),
        m('m', 5),
        N('N', 5),
        n('n', 5),
        O('O', 5),
        o('o', 5),
        P('P', 5),
        p('p', 5),
        Q('Q', 5),
        q('q', 5),
        R('R', 5),
        r('r', 5),
        S('S', 5),
        s('s', 5),
        T('T', 5),
        t('t', 4),
        U('U', 5),
        u('u', 5),
        V('V', 5),
        v('v', 5),
        W('W', 5),
        w('w', 5),
        X('X', 5),
        x('x', 5),
        Y('Y', 5),
        y('y', 5),
        Z('Z', 5),
        z('z', 5),
        NUM_1('1', 5),
        NUM_2('2', 5),
        NUM_3('3', 5),
        NUM_4('4', 5),
        NUM_5('5', 5),
        NUM_6('6', 5),
        NUM_7('7', 5),
        NUM_8('8', 5),
        NUM_9('9', 5),
        NUM_0('0', 5),
        EXCLAMATION_POINT('!', 1),
        AT_SYMBOL('@', 6),
        NUM_SIGN('#', 5),
        DOLLAR_SIGN('$', 5),
        PERCENT('%', 5),
        UP_ARROW('^', 5),
        AMPERSAND('&', 5),
        ASTERISK('*', 5),
        LEFT_PARENTHESIS('(', 4),
        RIGHT_PERENTHESIS(')', 4),
        MINUS('-', 5),
        UNDERSCORE('_', 5),
        PLUS_SIGN('+', 5),
        EQUALS_SIGN('=', 5),
        LEFT_CURL_BRACE('{', 4),
        RIGHT_CURL_BRACE('}', 4),
        LEFT_BRACKET('[', 3),
        RIGHT_BRACKET(']', 3),
        COLON(':', 1),
        SEMI_COLON(';', 1),
        DOUBLE_QUOTE('"', 3),
        SINGLE_QUOTE('\'', 1),
        LEFT_ARROW('<', 4),
        RIGHT_ARROW('>', 4),
        QUESTION_MARK('?', 5),
        SLASH('/', 5),
        BACK_SLASH('\\', 5),
        LINE('|', 1),
        TILDE('~', 5),
        TICK('`', 2),
        PERIOD('.', 1),
        COMMA(',', 1),
        SPACE(' ', 3),
        DEFAULT('a', 4);

        private char character;
        private int length;

        DefaultFontInfo(char character, int length) {
            this.character = character;
            this.length = length;
        }

        public char getCharacter() {
            return this.character;
        }

        public int getLength() {
            return this.length;
        }

        public int getBoldLength() {
            if (this == DefaultFontInfo.SPACE) return this.getLength();
            return this.length + 1;
        }

        public static DefaultFontInfo getDefaultFontInfo(char c) {
            for (DefaultFontInfo dFI : DefaultFontInfo.values()) {
                if (dFI.getCharacter() == c) return dFI;
            }
            return DefaultFontInfo.DEFAULT;
        }
    }

    private final static int CENTER_PX = 154;

    public static String centeredMessage(String message){
        String[] lines=message.split("\n",40);
        StringBuilder result=new StringBuilder();
        for(String line:lines){
            int width=0;
            for(char c:me.davidml16.acubelets.localization.Text.plain(line).toCharArray())width+=DefaultFontInfo.getDefaultFontInfo(c).getLength()+1;
            result.append(" ".repeat(Math.max(0,(CENTER_PX-width/2)/4))).append(line).append("<reset>\n");
        }
        return result.toString();
    }

    public static void sendLootMessage(CubeletMachine cubeletMachine, CubeletType cubeletType, Reward reward) {
        Player target = Bukkit.getPlayer(cubeletMachine.getPlayerOpening().getUuid());
        boolean duplicated = Main.get().isSetting("Rewards.Duplication.Enabled") && Main.get().getCubeletRewardHandler().isDuplicated(cubeletMachine, reward);
        int points = cubeletMachine.getLastDuplicationPoints();
        sendLootMessage(cubeletMachine.getPlayerOpening().getUuid(),cubeletType,reward,duplicated,points);
    }
    public static void sendLootMessage(java.util.UUID player,CubeletType cubeletType,Reward reward,boolean duplicated,int points){
        Player target=Bukkit.getPlayer(player);
        RegionTasks.entity(Main.get(),target,()->{
            if(duplicated)duplicateLootMessage(target,cubeletType,reward,points);
            else newLootMessage(target,cubeletType,reward);
        });
    }

    private static void newLootMessage(Player target, CubeletType cubeletType, Reward reward) {
        List<String> lines = Main.get().getLanguageHandler().getMessageList(target,"Cubelet.Reward.New");

        if(lines.isEmpty()) return;

        for (String line : lines) {
            if (line.contains("%center%")) {
                line = line.replaceAll("%center%", "");
                me.davidml16.acubelets.localization.Text.send(target,MessageUtils.centeredMessage(Utils.translate(line
                        .replaceAll("%cubelet_type%", Matcher.quoteReplacement(cubeletType.getName(target)))
                        .replaceAll("%reward_name%", Matcher.quoteReplacement(reward.getName(target)))
                        .replaceAll("%reward_rarity%", Matcher.quoteReplacement(reward.getRarityName(target)))
                )));
            } else {
                me.davidml16.acubelets.localization.Text.send(target,Utils.translate(line
                        .replaceAll("%cubelet_type%", Matcher.quoteReplacement(cubeletType.getName(target)))
                        .replaceAll("%reward_name%", Matcher.quoteReplacement(reward.getName(target)))
                        .replaceAll("%reward_rarity%", Matcher.quoteReplacement(reward.getRarityName(target)))
                ));
            }
        }
    }

    private static void duplicateLootMessage(Player target, CubeletType cubeletType, Reward reward, int duplicatePoints) {
        if(duplicatePoints <= 0) {
            newLootMessage(target, cubeletType, reward);
            return;
        }

        List<String> lines = Main.get().getLanguageHandler().getMessageList(target,"Cubelet.Reward.Duplicate");

        if(lines.isEmpty()) return;

        for (String line : lines) {
            if (line.contains("%center%")) {
                line = line.replaceAll("%center%", "");
                me.davidml16.acubelets.localization.Text.send(target,MessageUtils.centeredMessage(Utils.translate(line
                        .replaceAll("%cubelet_type%", Matcher.quoteReplacement(cubeletType.getName(target)))
                        .replaceAll("%reward_name%", Matcher.quoteReplacement(reward.getName(target)))
                        .replaceAll("%reward_rarity%", Matcher.quoteReplacement(reward.getRarityName(target)))
                        .replaceAll("%points%", ""+duplicatePoints)
                )));
            } else {
                me.davidml16.acubelets.localization.Text.send(target,Utils.translate(line
                        .replaceAll("%cubelet_type%", Matcher.quoteReplacement(cubeletType.getName(target)))
                        .replaceAll("%reward_name%", Matcher.quoteReplacement(reward.getName(target)))
                        .replaceAll("%reward_rarity%", Matcher.quoteReplacement(reward.getRarityName(target)))
                        .replaceAll("%points%", ""+duplicatePoints)
                ));
            }
        }
    }

    public static void sendShopMessage(Player player) {
        if (player != null) {
            if(Main.get().isSetting("NoCubelets.ExecuteCommand")) {
                switch (Main.get().getSetting("NoCubelets.Executor")) {
                    case "player":
                        player.chat("/" + Main.get().getSetting("NoCubelets.Command"));
                        break;
                    case "console":
                        String command = Main.get().getSetting("NoCubelets.Command").replace("%player%", player.getName());
                        RegionTasks.global(Main.get(), () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
                        break;
                }
            } else {
                List<String> lines = Main.get().getLanguageHandler().getMessageList(player,"Cubelet.NoCubelets");
                if(lines.isEmpty()) return;
                for (String line : lines) {
                    if (line.contains("%center%")) {
                        line = line.replaceAll("%center%", "");
                        me.davidml16.acubelets.localization.Text.send(player,MessageUtils.centeredMessage(Utils.translate(line)));
                    } else {
                        me.davidml16.acubelets.localization.Text.send(player,Utils.translate(line));
                    }
                }
            }
        }
    }

    public static void sendBroadcastMessage(Main main, CubeletMachine cubeletMachine, CubeletType cubeletType, Reward reward) {

        sendBroadcastMessage(main,cubeletMachine.getPlayerOpening().getName(),cubeletType,reward);
    }
    public static void sendBroadcastMessage(Main main,String opener,CubeletType cubeletType,Reward reward){
        for(Player viewer:Bukkit.getOnlinePlayers()) {
            RegionTasks.entity(main,viewer,()->{
                for(String line:main.getLanguageHandler().getMessageList(viewer,"Cubelet.Reward.Broadcast")) {
                    String msg=line.replace("%player%",opener).replace("%reward%",Utils.getColorByText(reward.getRarityName(viewer))+reward.getName(viewer)).replace("%cubelet%",cubeletType.getName(viewer));
                    if(msg.contains("%center%"))msg=centeredMessage(msg.replace("%center%",""));
                    me.davidml16.acubelets.localization.Text.send(viewer,Utils.translate(msg));
                }
            });
        }
    }
}
