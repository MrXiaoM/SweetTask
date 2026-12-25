package top.mrxiaom.sweet.taskplugin.matchers.potion;

import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.mrxiaom.sweet.taskplugin.matchers.PotionMatcher;

public class VanillaPotionMatcher implements PotionMatcher {
    public static final Provider PROVIDER = new Provider() {
        @Override
        public @Nullable PotionMatcher parse(@NotNull String input) {
            PotionEffectType type = PotionEffectType.getByName(input.toUpperCase());
            if (type != null) {
                new VanillaPotionMatcher(type);
            }
            return null;
        }
        @Override
        public int getPriority() {
            return 2000;
        }
    };
    private final PotionEffectType type;
    public VanillaPotionMatcher(PotionEffectType type) {
        this.type = type;
    }

    @Override
    public boolean match(PotionEffectType type) {
        return this.type.equals(type);
    }
}
