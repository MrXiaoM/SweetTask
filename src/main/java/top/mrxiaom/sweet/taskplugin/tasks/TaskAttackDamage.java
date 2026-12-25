package top.mrxiaom.sweet.taskplugin.tasks;

import top.mrxiaom.pluginbase.utils.Util;

public class TaskAttackDamage implements ITask {
    public static final String TYPE = "attack_damage";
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
            return new TaskAttackDamage(damage, actionTips);
        });
    }
    public final int damage;
    public final String actionTips;

    public TaskAttackDamage(int damage, String actionTips) {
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
