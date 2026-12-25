package top.mrxiaom.sweet.taskplugin.utils.wrapper;

import org.bukkit.entity.Villager;
import top.mrxiaom.pluginbase.utils.Util;

public interface IVillagerProfs {
    IVillagerProfs ANY = villager -> true;

    boolean isTheSameProfession(Villager villager);

    static IVillagerProfs of(String input) {
        if (input.equalsIgnoreCase("ANY")) {
            return ANY;
        }
        try {
            Villager.Profession profession = Util.valueOrNull(Villager.Profession.class, input);
            return new VillagerProfession(profession);
        } catch (Throwable ignored) {
        }
        return ANY;
    }
}
