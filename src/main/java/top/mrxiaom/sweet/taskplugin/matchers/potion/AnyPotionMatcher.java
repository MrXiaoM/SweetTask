package top.mrxiaom.sweet.taskplugin.matchers.potion;

import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.mrxiaom.sweet.taskplugin.matchers.PotionMatcher;

public class AnyPotionMatcher implements PotionMatcher {
    public static final AnyPotionMatcher INSTANCE = new AnyPotionMatcher();
    public static final Provider PROVIDER = new Provider() {
        @Override
        public @Nullable PotionMatcher parse(@NotNull String input) {
            if (input.equalsIgnoreCase("any")) {
                return INSTANCE;
            }
            return null;
        }
        @Override
        public int getPriority() {
            return 0;
        }
    };
    private AnyPotionMatcher() {}
    @Override
    public boolean match(PotionEffectType type) {
        return true;
    }
}
