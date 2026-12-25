package top.mrxiaom.sweet.taskplugin.tasks;

import top.mrxiaom.pluginbase.utils.Util;

public class TaskMove implements ITask {
    public static final String TYPE = "move";
    @Override
    public String type() {
        return TYPE;
    }
    public static void register() {
        ITask.registerParser(TYPE, (args, actionTips, warn) -> {
            Integer moveDistance = Util.parseInt(args[1]).orElse(null);
            if (moveDistance == null) {
                warn.accept("未输入移动距离");
                return null;
            }
            return new TaskMove(moveDistance, actionTips);
        });
    }
    public final int moveDistance;
    public final String actionTips;

    public TaskMove(int moveDistance, String actionTips) {
        this.moveDistance = moveDistance;
        this.actionTips = actionTips;
    }

    @Override
    public String actionTips() {
        return actionTips;
    }

    @Override
    public int getTargetValue() {
        return moveDistance;
    }
}
