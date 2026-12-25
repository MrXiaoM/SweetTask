package top.mrxiaom.sweet.taskplugin.tasks;

import top.mrxiaom.pluginbase.utils.Util;

public class TaskBlocking implements ITask {
    public static final String TYPE = "blocking";
    @Override
    public String type() {
        return TYPE;
    }
    public static void register() {
        ITask.registerParser(TYPE, (args, actionTips, warn) -> {
            Integer damage = Util.parseInt(args[1]).orElse(null);
            if (damage == null) {
                warn.accept("未输入伤害值");
                return null;
            }
            return new TaskBlocking(damage, actionTips);
        });
    }
    public final int damage;
    public final String actionTips;

    public TaskBlocking(int damage, String actionTips) {
        this.damage = damage;
        this.actionTips = actionTips;
    }

    @Override
    public String actionTips() {
        return actionTips;
    }

    @Override
    public int getTargetValue() {
        return damage;
    }
}
