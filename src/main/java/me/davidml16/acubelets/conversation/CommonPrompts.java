package me.davidml16.acubelets.conversation;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.apache.commons.lang3.math.NumberUtils;
import org.bukkit.ChatColor;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.bukkit.entity.Player;

public interface CommonPrompts  {

    public static class CommonStringPrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private boolean allowSpaces;
        private Main main;

        public CommonStringPrompt(Main main, Prompt param1Prompt, boolean param1Boolean, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.allowSpaces = param1Boolean;
            this.text = param1String1;
            this.storeValue = param1String2;
        }

        public CommonStringPrompt(Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this(null, param1Prompt, true, param1String1, param1String2);
        }

        public String getPromptText(ConversationContext param1ConversationContext) {
            return this.text.get();
        }

        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.trim().equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }
            if (!this.allowSpaces && param1String.contains(" ")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Ff7683e5b8203"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            param1ConversationContext.setSessionData(this.storeValue, param1String);
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
            return this.parentPrompt;
        }
    }

    public static class DuplicateRangeStringPrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private boolean allowSpaces;
        private Main main;

        public DuplicateRangeStringPrompt(Main main, Prompt param1Prompt, boolean param1Boolean, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.allowSpaces = param1Boolean;
            this.text = param1String1;
            this.storeValue = param1String2;
        }

        public DuplicateRangeStringPrompt(Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this(null, param1Prompt, true, param1String1, param1String2);
        }

        public String getPromptText(ConversationContext param1ConversationContext) {
            return this.text.get();
        }

        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.trim().equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }
            if (!this.allowSpaces && param1String.contains(" ")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Ff7683e5b8203"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }
            if (!param1String.contains("-") || param1String.split("-").length != 2) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F60f0a7a1d23a"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            param1ConversationContext.setSessionData(this.storeValue, param1String);
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
            return this.parentPrompt;
        }
    }

    public static class UncoloredStringPrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private boolean allowSpaces;
        private Main main;

        public UncoloredStringPrompt(Main main, Prompt param1Prompt, boolean param1Boolean, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.allowSpaces = param1Boolean;
            this.text = param1String1;
            this.storeValue = param1String2;
        }

        public UncoloredStringPrompt(Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this(null, param1Prompt, true, param1String1, param1String2);
        }

        public String getPromptText(ConversationContext param1ConversationContext) {
            return this.text.get();
        }

        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.trim().equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }
            if (!this.allowSpaces && param1String.contains(" ")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Ff7683e5b8203"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }
            if (param1String.contains("&") || param1String.contains("§")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fa7099c833fc1"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            param1ConversationContext.setSessionData(this.storeValue, param1String);
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
            return this.parentPrompt;
        }
    }

    public static class SkullStringPrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private boolean allowSpaces;
        private Main main;

        public SkullStringPrompt(Main main, Prompt param1Prompt, boolean param1Boolean, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.allowSpaces = param1Boolean;
            this.text = param1String1;
            this.storeValue = param1String2;
        }

        public SkullStringPrompt(Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this(null, param1Prompt, true, param1String1, param1String2);
        }

        public String getPromptText(ConversationContext param1ConversationContext) {
            return this.text.get();
        }

        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.trim().equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }
            if (!this.allowSpaces && param1String.contains(" ")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Ff7683e5b8203"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            param1ConversationContext.setSessionData(this.storeValue, param1String);
            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),
                    ChatColor.GREEN + me.davidml16.acubelets.localization.Text.ui("F7f1583a314e5") +
                        ChatColor.YELLOW + param1ConversationContext.getSessionData("method"));
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
            return this.parentPrompt;
        }
    }

    public static class MineSkinStringPrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private boolean allowSpaces;
        private Main main;

        public MineSkinStringPrompt(Main main, Prompt param1Prompt, boolean param1Boolean, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.allowSpaces = param1Boolean;
            this.text = param1String1;
            this.storeValue = param1String2;
        }

        public MineSkinStringPrompt(Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this(null, param1Prompt, true, param1String1, param1String2);
        }

        public String getPromptText(ConversationContext param1ConversationContext) {
            return this.text.get();
        }

        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.trim().equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }
            if (!this.allowSpaces && param1String.contains(" ")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Ff7683e5b8203"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            if (!param1String.contains("minesk.in")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F81286cef82b7"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            param1ConversationContext.setSessionData(this.storeValue, param1String);
            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),
                    ChatColor.GREEN + me.davidml16.acubelets.localization.Text.ui("F7f1583a314e5") +
                            ChatColor.YELLOW + param1ConversationContext.getSessionData("method"));
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
            return this.parentPrompt;
        }
    }

    public static class NumericRangePrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private double minValue;
        private double maxValue;
        private boolean hasRange;
        private Main main;

        public NumericRangePrompt(Main main, Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2, double param1Float1, double param1Float2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.text = param1String1;
            this.storeValue = param1String2;
            this.minValue = param1Float1;
            this.maxValue = param1Float2;
            this.hasRange = true;
        }

        public NumericRangePrompt(Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.parentPrompt = param1Prompt;
            this.text = param1String1;
            this.storeValue = param1String2;
            this.hasRange = false;
        }

        public String getPromptText(ConversationContext param1ConversationContext) { return this.text.get(); }


        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }
            if (!NumberUtils.isNumber(param1String)) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F34e5087a7820"));
                return this;
            }

            double f = Double.parseDouble(param1String);

            if (this.hasRange && (f < this.minValue || f > this.maxValue)) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("NumberRange").replace("%min%",String.valueOf(this.minValue)).replace("%max%",String.valueOf(this.maxValue)));
                return this;
            }

            param1ConversationContext.setSessionData(this.storeValue, f);
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
            return this.parentPrompt;
        }
    }

    public static class NumericIntegerRangePrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private int minValue;
        private int maxValue;
        private boolean hasRange;
        private Main main;

        public NumericIntegerRangePrompt(Main main, Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2, int param1Float1, int param1Float2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.text = param1String1;
            this.storeValue = param1String2;
            this.minValue = param1Float1;
            this.maxValue = param1Float2;
            this.hasRange = true;
        }

        public NumericIntegerRangePrompt(Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.parentPrompt = param1Prompt;
            this.text = param1String1;
            this.storeValue = param1String2;
            this.hasRange = false;
        }

        public String getPromptText(ConversationContext param1ConversationContext) { return this.text.get(); }


        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }
            if (!NumberUtils.isNumber(param1String)) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F34e5087a7820"));
                return this;
            }

            int f = Integer.parseInt(param1String);

            if (this.hasRange && (f < this.minValue || f > this.maxValue)) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("NumberRange").replace("%min%",String.valueOf(this.minValue)).replace("%max%",String.valueOf(this.maxValue)));
                return this;
            }

            param1ConversationContext.setSessionData(this.storeValue, f);
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
            return this.parentPrompt;
        }
    }

    public static class BooleanPrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private Main main;

        public BooleanPrompt(Main main, Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.text = param1String1;
            this.storeValue = param1String2;
        }

        public String getPromptText(ConversationContext param1ConversationContext) {
            return this.text.get();
        }

        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.trim().equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }

            if (param1String.contains(" ")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Ff7683e5b8203"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            if (param1String.equalsIgnoreCase("true") || param1String.equalsIgnoreCase("false")) {
                param1ConversationContext.setSessionData(this.storeValue, Boolean.parseBoolean(param1String.toLowerCase()));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
                return parentPrompt;
            }

            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F97073cd91756"));
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
            return this;
        }
    }

    public static class IntegerPrompt extends StringPrompt {
        private Prompt parentPrompt;
        private final java.util.function.Supplier<String> text;
        private String storeValue;
        private Main main;

        public IntegerPrompt(Main main, Prompt param1Prompt, java.util.function.Supplier<String> param1String1, String param1String2) {
            this.main = main;
            this.parentPrompt = param1Prompt;
            this.text = param1String1;
            this.storeValue = param1String2;
        }

        public String getPromptText(ConversationContext param1ConversationContext) {
            return this.text.get();
        }

        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.trim().equalsIgnoreCase("cancel")) {
                return this.parentPrompt;
            }

            if (param1String.contains(" ")) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Ff7683e5b8203"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            int integer = 0;

            try {
                integer = Integer.parseInt(param1String);
            } catch(NumberFormatException e) {
                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("F7ed3647aaf31"));
                Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                        ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                return this;
            }

            param1ConversationContext.setSessionData(this.storeValue, integer);
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.CLICK, 10, 2);
            return parentPrompt;
        }
    }

    public static class ConfirmExitPrompt extends StringPrompt {
        private Prompt parent;
        private Main main;

        public ConfirmExitPrompt(Main main, Prompt param1Prompt) {
            this.main = main;
            this.parent = param1Prompt;
        }


        public String getPromptText(ConversationContext param1ConversationContext) {
            String str = ChatColor.GREEN + "  1 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("F90a95a8b70d4") + ChatColor.RED + "  2 " + ChatColor.GRAY + me.davidml16.acubelets.localization.Text.ui("NoChoice");

            return ChatColor.YELLOW + me.davidml16.acubelets.localization.Text.ui("F697a58e256c6") + str;
        }


        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            if (param1String.equals("1") || param1String.equalsIgnoreCase("Yes")) {

                me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),"\n" + Utils.translate(main.getLanguageHandler().getPrefix()
                        + me.davidml16.acubelets.localization.Text.ui("F4f8e3fd36f76")));

                Main.get().getConversationHandler().removeConversation((Player) param1ConversationContext.getSessionData("player"));
                return Prompt.END_OF_CONVERSATION;
            }
            if (param1String.equals("2") || param1String.equalsIgnoreCase("No")) {
                return this.parent;
            }
            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),ChatColor.RED + me.davidml16.acubelets.localization.Text.ui("Fb7c74f1d5df1"));
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
            return this;
        }
    }

    public static class ErrorPrompt extends StringPrompt {
        private Prompt parent;
        private final java.util.function.Supplier<String> text;
        private Main main;

        public ErrorPrompt(Main main, Prompt param1Prompt, java.util.function.Supplier<String> param1String1) {
            this.main = main;
            this.parent = param1Prompt;
            this.text = param1String1;
        }

        public String getPromptText(ConversationContext param1ConversationContext) {
            Sounds.playSound((Player) param1ConversationContext.getSessionData("player"),
                    ((Player) param1ConversationContext.getSessionData("player")).getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
            return text.get();
        }


        public Prompt acceptInput(ConversationContext param1ConversationContext, String param1String) {
            me.davidml16.acubelets.localization.Text.send((Player)param1ConversationContext.getSessionData("player"),text.get());
            return parent;
        }
    }

}