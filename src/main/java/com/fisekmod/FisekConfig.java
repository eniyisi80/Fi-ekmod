package com.fisekmod;

public class FisekConfig {
    private static boolean enabled = false;
    private static int delayLevel = 1;
    private static int tickDelay = 0;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; }
    public static void toggle() { enabled = !enabled; }

    public static int getDelayLevel() { return delayLevel; }
    public static int getTickDelay() { return tickDelay; }

    public static void setDelay(int level) {
        delayLevel = level;
        if (level == 1) tickDelay = 0;
        else if (level == 2) tickDelay = 2;
        else if (level == 3) tickDelay = 5;
        else tickDelay = Math.max(0, level);
    }

    public static String getDelayDescription() {
        if (delayLevel == 1) return "\u00a7a1 (En \u0130yi - 0 Tick / Ultra H\u0131zl\u0131)";
        if (delayLevel == 2) return "\u00a7e2 (Orta - 2 Tick / Dengeli)";
        if (delayLevel == 3) return "\u00a7c3 (En D\u00fc\u015f\u00fck - 5 Tick / Yava\u015f)";
        return "\u00a7b" + delayLevel + " (" + tickDelay + " Tick)";
    }
}
