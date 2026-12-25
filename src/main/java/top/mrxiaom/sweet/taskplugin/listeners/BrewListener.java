package top.mrxiaom.sweet.taskplugin.listeners;

import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.mrxiaom.pluginbase.func.AutoRegister;
import top.mrxiaom.sweet.taskplugin.SweetTask;
import top.mrxiaom.sweet.taskplugin.func.entry.LoadedTask;
import top.mrxiaom.sweet.taskplugin.listeners.wrapper.TaskWrapper;
import top.mrxiaom.sweet.taskplugin.matchers.PotionMatcher;
import top.mrxiaom.sweet.taskplugin.tasks.ITask;
import top.mrxiaom.sweet.taskplugin.tasks.TaskBrew;

import java.util.List;
import java.util.Map;

import static top.mrxiaom.sweet.taskplugin.utils.Utils.getListOrEmpty;

@AutoRegister
public class BrewListener extends AbstractListener<PotionEffectType, PotionMatcher> {
    private final boolean hasBasePotionData;
    public BrewListener(SweetTask plugin) {
        super(plugin);
        boolean hasBasePotionData = false;
        try {
            PotionMeta.class.getDeclaredMethod("getBasePotionData");
            hasBasePotionData = true;
        } catch (Throwable ignored) {
        }
        this.hasBasePotionData = hasBasePotionData;
    }

    @Override
    protected void handleLoadTask(Map<PotionMatcher, List<TaskWrapper>> map, LoadedTask task, ITask subTask, int index) {
        if (subTask instanceof TaskBrew) {
            TaskWrapper wrapper = new TaskWrapper(task, subTask, index);
            for (PotionMatcher item : ((TaskBrew) subTask).potions) {
                List<TaskWrapper> list = getListOrEmpty(map, item);
                list.add(wrapper);
            }
        }
    }

    @Override
    protected boolean isNotMatch(PotionMatcher matcher, PotionEffectType entry) {
        return !matcher.match(entry);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBrew(BrewEvent e) {
        if (e.isCancelled()) return;
        BrewerInventory inventory = e.getContents();
        List<HumanEntity> viewers = inventory.getViewers();
        if (viewers.isEmpty()) return;
        HumanEntity viewer = viewers.get(0);
        if (viewer instanceof Player) {
            Player player = (Player) viewer;
            List<ItemStack> results = e.getResults();
            for (int i = 0; i < results.size(); i++) {
                ItemStack oldItem = inventory.getItem(i);
                ItemStack newItem = results.get(i);
                Material oldType = material(oldItem);
                Material newType = material(newItem);
                PotionEffectType oldPotion = getPotion(oldItem);
                PotionEffectType newPotion = getPotion(newItem);
                onBrewItem(player, inventory, oldItem, oldType, oldPotion, newItem, newType, newPotion);
            }
        }
    }

    private void onBrewItem(
            @NotNull Player player, @NotNull BrewerInventory brewer,
            @Nullable ItemStack oldItem, @NotNull Material oldType, @Nullable PotionEffectType oldEffect,
            @Nullable ItemStack newItem, @NotNull Material newType, @Nullable PotionEffectType newEffect
    ) {
        if (newItem == null || newItem.isSimilar(oldItem) || newEffect == null) return;

        if (oldType.equals(Material.POTION) && newEffect.equals(oldEffect)) {
            // TODO: 支持监听普通药水变为喷溅型、滞留型药水
        }
        if (oldEffect == null) {
            plus(player, newEffect, 1);
        }
    }

    private PotionEffectType getPotion(ItemStack item) {
        if (item == null || item.getType().equals(Material.AIR)) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof PotionMeta) {
            PotionMeta potion = (PotionMeta) meta;
            if (hasBasePotionData) {
                PotionData data = potion.getBasePotionData();
                return data.getType().getEffectType();
            } else {
                if (potion.hasCustomEffects()) {
                    List<PotionEffect> effects = potion.getCustomEffects();
                    if (!effects.isEmpty()) {
                        return effects.get(0).getType();
                    }
                }
            }
        }
        return null;
    }

    private static Material material(ItemStack item) {
        return item == null ? Material.AIR : item.getType();
    }
}
