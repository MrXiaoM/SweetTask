package top.mrxiaom.sweet.taskplugin.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import top.mrxiaom.pluginbase.func.AutoRegister;
import top.mrxiaom.sweet.taskplugin.SweetTask;
import top.mrxiaom.sweet.taskplugin.func.entry.LoadedTask;
import top.mrxiaom.sweet.taskplugin.listeners.wrapper.TaskWrapper;
import top.mrxiaom.sweet.taskplugin.tasks.ITask;
import top.mrxiaom.sweet.taskplugin.tasks.TaskBlocking;

import java.util.List;
import java.util.Map;

import static top.mrxiaom.sweet.taskplugin.utils.Utils.getListOrEmpty;

@AutoRegister
public class BlockingListener extends AbstractListener<Player, String> {
    public BlockingListener(SweetTask plugin) {
        super(plugin);
    }

    @Override
    protected void handleLoadTask(Map<String, List<TaskWrapper>> map, LoadedTask task, ITask subTask, int index) {
        if (subTask instanceof TaskBlocking) {
            TaskWrapper wrapper = new TaskWrapper(task, subTask, index);
            List<TaskWrapper> list = getListOrEmpty(map, "whatever");
            list.add(wrapper);
        }
    }

    @Override
    protected boolean isNotMatch(String matcher, Player entry) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDamaged(EntityDamageByEntityEvent e) {
        if (e.isCancelled()) return;
        Entity entity = e.getDamager();
        if (entity instanceof Player) {
            Player player = (Player) entity;
            int damage = (int) Math.round(Math.abs(e.getDamage(EntityDamageEvent.DamageModifier.BLOCKING)));
            if (damage > 0) {
                plus(player, player, damage);
            }
        }
    }
}
