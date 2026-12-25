package top.mrxiaom.sweet.taskplugin.listeners;

import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import top.mrxiaom.pluginbase.func.AutoRegister;
import top.mrxiaom.sweet.taskplugin.SweetTask;
import top.mrxiaom.sweet.taskplugin.func.entry.LoadedTask;
import top.mrxiaom.sweet.taskplugin.listeners.wrapper.TaskWrapper;
import top.mrxiaom.sweet.taskplugin.tasks.ITask;
import top.mrxiaom.sweet.taskplugin.tasks.TaskTrade;
import top.mrxiaom.sweet.taskplugin.utils.wrapper.IVillagerProfs;

import java.util.List;
import java.util.Map;

import static top.mrxiaom.sweet.taskplugin.utils.Utils.getListOrEmpty;

@AutoRegister
public class TradeListener extends AbstractListener<Villager, IVillagerProfs> {
    public TradeListener(SweetTask plugin) {
        super(plugin);
    }

    @Override
    protected void handleLoadTask(Map<IVillagerProfs, List<TaskWrapper>> map, LoadedTask task, ITask subTask, int index) {
        if (subTask instanceof TaskTrade) {
            TaskWrapper wrapper = new TaskWrapper(task, subTask, index);
            for (IVillagerProfs profession : ((TaskTrade) subTask).professions) {
                List<TaskWrapper> list = getListOrEmpty(map, profession);
                list.add(wrapper);
            }
        }
    }

    @Override
    protected boolean isNotMatch(IVillagerProfs matcher, Villager entry) {
        return !matcher.isTheSameProfession(entry);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerShearEntity(VillagerAcquireTradeEvent e) {
        if (e.isCancelled()) return;
        AbstractVillager entity = e.getEntity();
        HumanEntity trader = entity.getTrader();
        if (trader instanceof Player && entity instanceof Villager) {
            Player player = (Player) trader;
            Villager villager = (Villager) entity;
            plus(player, villager, 1);
        }
    }
}
