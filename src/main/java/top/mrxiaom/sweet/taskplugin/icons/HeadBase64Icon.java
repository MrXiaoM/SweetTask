package top.mrxiaom.sweet.taskplugin.icons;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.mrxiaom.pluginbase.utils.SkullsUtil;
import top.mrxiaom.sweet.taskplugin.SweetTask;

public class HeadBase64Icon implements PluginIcon {
    public static final Provider PROVIDER = new Provider() {
        @Nullable
        @Override
        public PluginIcon load(@NotNull SweetTask plugin, @NotNull ConfigurationSection config, @NotNull String key) {
            String str = config.getString(key, null);
            if (str != null) {
                return load(plugin, str);
            }
            return null;
        }
        @Nullable
        @Override
        public PluginIcon load(@NotNull SweetTask plugin, @NotNull String input) {
            if (input.startsWith("head-base64:")) {
                SkullsUtil.Skull skull = SkullsUtil.getOrCreateSkull(input.substring(12));
                return new HeadBase64Icon(skull);
            }
            return null;
        }
    };
    private final SkullsUtil.Skull skull;
    public HeadBase64Icon(SkullsUtil.Skull skull) {
        this.skull = skull;
    }

    @Nullable
    @Override
    public ItemStack create(@Nullable Player player) {
        ItemStack item = SkullsUtil.createHeadItem();
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof SkullMeta) {
            if (skull != null) {
                skull.setSkull((SkullMeta) meta);
                item.setItemMeta(meta);
            }
        }
        return item;
    }
}
