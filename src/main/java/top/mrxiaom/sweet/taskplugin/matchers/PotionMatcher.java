package top.mrxiaom.sweet.taskplugin.matchers;

import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.mrxiaom.pluginbase.api.WithPriority;
import top.mrxiaom.sweet.taskplugin.SweetTask;

public interface PotionMatcher {

    boolean match(PotionEffectType type);

    @Nullable
    static PotionMatcher of(String s) {
        for (Provider provider : SweetTask.getInstance().potionMatchers().all()) {
            PotionMatcher matcher = provider.parse(s);
            if (matcher != null) {
                return matcher;
            }
        }
        return null;
    }

    interface Provider extends WithPriority {
        @Nullable PotionMatcher parse(@NotNull String input);
    }
}
