package top.mrxiaom.sweet.taskplugin.utils.wrapper;

import org.bukkit.entity.Villager;

public class VillagerProfession implements IVillagerProfs {
    private final Villager.Profession profession;
    public VillagerProfession(Villager.Profession profession) {
        this.profession = profession;
    }

    public Villager.Profession profession() {
        return profession;
    }

    @Override
    public boolean isTheSameProfession(Villager villager) {
        return profession.equals(villager.getProfession());
    }
}
