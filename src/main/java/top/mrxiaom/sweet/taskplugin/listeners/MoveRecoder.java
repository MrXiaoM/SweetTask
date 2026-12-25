package top.mrxiaom.sweet.taskplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;
import top.mrxiaom.pluginbase.func.AutoRegister;
import top.mrxiaom.sweet.taskplugin.SweetTask;
import top.mrxiaom.sweet.taskplugin.func.entry.LoadedTask;
import top.mrxiaom.sweet.taskplugin.listeners.wrapper.TaskWrapper;
import top.mrxiaom.sweet.taskplugin.tasks.ITask;
import top.mrxiaom.sweet.taskplugin.tasks.TaskAttackDamage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static top.mrxiaom.sweet.taskplugin.utils.Utils.getListOrEmpty;

@AutoRegister
public class MoveRecoder extends AbstractListener<Player, String> {
    private final Map<UUID, Integer> playerWalkedMap = new HashMap<>();
    public MoveRecoder(SweetTask plugin) {
        super(plugin);
        try {
            OfflinePlayer.class.getDeclaredMethod("getStatistic", Statistic.class);
            plugin.getScheduler().runTaskTimerAsync(this::onTimerTick, 10 * 20L, 10 * 20L);
        } catch (Throwable t) {
            warn("当前服务端版本不支持获取统计信息，move 任务将无法使用");
        }
    }

    @Override
    protected void handleLoadTask(Map<String, List<TaskWrapper>> map, LoadedTask task, ITask subTask, int index) {
        if (subTask instanceof TaskAttackDamage) {
            TaskWrapper wrapper = new TaskWrapper(task, subTask, index);
            List<TaskWrapper> list = getListOrEmpty(map, "whatever");
            list.add(wrapper);
        }
    }

    @Override
    protected boolean isNotMatch(String matcher, Player entry) {
        return false;
    }

    public void onTimerTick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();
            Integer oldValue = playerWalkedMap.get(uuid);
            int newValue = player.getStatistic(Statistic.WALK_ONE_CM);
            if (oldValue != null) {
                int walkedMeters = (int) Math.round((newValue - oldValue) / 100.0);
                if (walkedMeters > 0) {
                    plus(player, player, walkedMeters);
                }
            }
            playerWalkedMap.put(uuid, newValue);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        playerWalkedMap.remove(e.getPlayer().getUniqueId());
    }
}
