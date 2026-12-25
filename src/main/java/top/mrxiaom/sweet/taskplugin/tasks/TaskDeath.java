package top.mrxiaom.sweet.taskplugin.tasks;

import top.mrxiaom.pluginbase.utils.Util;

public class TaskDeath implements ITask {
    public static final String TYPE = "death";
    @Override
    public String type() {
        return TYPE;
    }
    public static void register() {
        ITask.registerParser(TYPE, (args, actionTips, warn) -> {
            Integer times = Util.parseInt(args[1]).orElse(null);
            if (times == null) {
                warn.accept("未输入死亡次数");
                return null;
            }
            return new TaskDeath(times, actionTips);
        });
    }
    public final int times;
    public final String actionTips;

    public TaskDeath(int times, String actionTips) {
        this.times = times;
        this.actionTips = actionTips;
    }

    @Override
    public String actionTips() {
        return actionTips;
    }

    @Override
    public int getTargetValue() {
        return times;
    }
}
