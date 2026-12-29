package top.mrxiaom.sweet.taskplugin;
        
import de.tr7zw.changeme.nbtapi.utils.MinecraftVersion;
import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.mrxiaom.pluginbase.BukkitPlugin;
import top.mrxiaom.pluginbase.actions.ActionProviders;
import top.mrxiaom.pluginbase.api.IRegistry;
import top.mrxiaom.pluginbase.data.SimpleRegistry;
import top.mrxiaom.pluginbase.func.LanguageManager;
import top.mrxiaom.pluginbase.func.gui.LoadedIcon;
import top.mrxiaom.pluginbase.paper.PaperFactory;
import top.mrxiaom.pluginbase.resolver.DefaultLibraryResolver;
import top.mrxiaom.pluginbase.utils.ClassLoaderWrapper;
import top.mrxiaom.pluginbase.utils.ConfigUtils;
import top.mrxiaom.pluginbase.utils.Util;
import top.mrxiaom.pluginbase.utils.depend.PAPI;
import top.mrxiaom.pluginbase.utils.inventory.InventoryFactory;
import top.mrxiaom.pluginbase.utils.item.ItemEditor;
import top.mrxiaom.sweet.taskplugin.actions.ActionBack;
import top.mrxiaom.sweet.taskplugin.actions.ActionOpenGui;
import top.mrxiaom.sweet.taskplugin.database.TaskProcessDatabase;
import top.mrxiaom.sweet.taskplugin.economy.IEconomy;
import top.mrxiaom.sweet.taskplugin.economy.PlayerPointsEconomy;
import top.mrxiaom.sweet.taskplugin.economy.VaultEconomy;
import top.mrxiaom.sweet.taskplugin.icons.*;
import top.mrxiaom.sweet.taskplugin.matchers.*;
import top.mrxiaom.sweet.taskplugin.matchers.block.AnyBlockMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.block.CraftEngineBlockMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.block.VanillaAgeableBlockMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.block.VanillaBlockMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.enchant.AnyEnchantMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.enchant.VanillaEnchantMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.entity.AnyEntityMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.entity.MythicEntityMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.entity.VanillaEntityMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.item.*;
import top.mrxiaom.sweet.taskplugin.matchers.potion.AnyPotionMatcher;
import top.mrxiaom.sweet.taskplugin.matchers.potion.VanillaPotionMatcher;
import top.mrxiaom.sweet.taskplugin.mythic.IMythic;
import top.mrxiaom.sweet.taskplugin.mythic.Mythic4;
import top.mrxiaom.sweet.taskplugin.mythic.Mythic5;
import top.mrxiaom.sweet.taskplugin.tasks.*;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class SweetTask extends BukkitPlugin {
    public static boolean DEBUG = BuildConstants.IS_DEVELOPMENT_BUILD;
    public static SweetTask getInstance() {
        return (SweetTask) BukkitPlugin.getInstance();
    }

    public SweetTask() throws Exception {
        super(options()
                .bungee(true)
                .adventure(true)
                .database(true)
                .reconnectDatabaseWhenReloadConfig(false)
                .scanIgnore("top.mrxiaom.sweet.taskplugin.libs")
        );

        try {
            //noinspection ResultOfMethodCallIgnored
            getDescription().getLibraries();
        } catch (LinkageError ignored) {
            getLogger().info("正在检查依赖库状态");
            File librariesDir = ClassLoaderWrapper.isSupportLibraryLoader
                    ? new File("libraries")
                    : new File(this.getDataFolder(), "libraries");
            DefaultLibraryResolver resolver = new DefaultLibraryResolver(getLogger(), librariesDir);

            YamlConfiguration overrideLibraries = ConfigUtils.load(resolve("./.override-libraries.yml"));
            for (String key : overrideLibraries.getKeys(false)) {
                resolver.getStartsReplacer().put(key, overrideLibraries.getString(key));
            }
            resolver.addResolvedLibrary(BuildConstants.RESOLVED_LIBRARIES);

            List<URL> libraries = resolver.doResolve();
            getLogger().info("正在添加 " + libraries.size() + " 个依赖库到类加载器");
            for (URL library : libraries) {
                this.classLoader.addURL(library);
            }
        }
    }

    @Override
    public @NotNull ItemEditor initItemEditor() {
        return PaperFactory.createItemEditor();
    }

    @Override
    public @NotNull InventoryFactory initInventoryFactory() {
        return PaperFactory.createInventoryFactory();
    }

    private final Map<String, IEconomy> economies = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final IRegistry<ItemMatcher.Provider> itemMatchers = new SimpleRegistry<>();
    private final IRegistry<PotionMatcher.Provider> potionMatchers = new SimpleRegistry<>();
    private final IRegistry<BlockMatcher.Provider> blockMatchers = new SimpleRegistry<>();
    private final IRegistry<EntityMatcher.Provider> entityMatchers = new SimpleRegistry<>();
    private final IRegistry<EnchantMatcher.Provider> enchantMatchers = new SimpleRegistry<>();
    private final IRegistry<PluginIcon.Provider> pluginIcons = new SimpleRegistry<>();
    private TaskProcessDatabase taskProcessDatabase;
    private IMythic mythic;

    public IMythic getMythic() {
        return mythic;
    }

    @Nullable
    public IEconomy getEconomy(String name) {
        return economies.get(name);
    }

    public TaskProcessDatabase getDatabase() {
        return taskProcessDatabase;
    }

    public IRegistry<ItemMatcher.Provider> itemMatchers() {
        return itemMatchers;
    }

    public IRegistry<PotionMatcher.Provider> potionMatchers() {
        return potionMatchers;
    }

    public IRegistry<EnchantMatcher.Provider> enchantMatchers() {
        return enchantMatchers;
    }

    public IRegistry<BlockMatcher.Provider> blockMatchers() {
        return blockMatchers;
    }

    public IRegistry<EntityMatcher.Provider> entityMatchers() {
        return entityMatchers;
    }

    public IRegistry<PluginIcon.Provider> pluginIcons() {
        return pluginIcons;
    }

    @Override
    protected void beforeLoad() {
        MinecraftVersion.replaceLogger(getLogger());
        MinecraftVersion.disableUpdateCheck();
        MinecraftVersion.disableBStats();
        MinecraftVersion.getVersion();
        if (DEBUG) {
            info("调试模式已开启");
        }
    }

    @Override
    protected void beforeEnable() {
        Plugin mythicPlugin = Bukkit.getPluginManager().getPlugin("MythicMobs");
        if (mythicPlugin != null) {
            String v = mythicPlugin.getDescription().getVersion();
            if (v.startsWith("5.")) {
                mythic = new Mythic5();
                info("支持 MythicMobs " + v);
            } else if (v.startsWith("4.")) {
                mythic = new Mythic4();
                Integer subVersion = Util.parseInt(v.substring(2).split("\\.")[0]).orElse(null);
                if (subVersion != null && subVersion < 10) {
                    warn("你的 MythicMobs 版本 " + v + " 似乎低于 4.10.0，使用过低的版本会导致物品无法被识别");
                    warn("请升级你的 MythicMobs 版本，或者不嫌麻烦的话，你可以为每个物品配置添加以下配置 (NBT)");
                    warn("###########################");
                    warn("物品ID:");
                    warn("  NBT:");
                    warn("    MYTHIC_TYPE: 物品ID");
                    warn("###########################");
                } else {
                    info("支持 MythicMobs " + v);
                }
            } else {
                warn("不支持的 MythicMobs 版本 " + v);
            }
        }
        ActionProviders.registerActionProvider(ActionOpenGui.PROVIDER);
        ActionProviders.registerActionProvider(ActionBack.PROVIDER);

        LanguageManager.inst()
                .setLangFile("messages.yml")
                .register(Messages.class)
                .register(Messages.Command.class)
                .register(Messages.Menu.class)
                .reload();

        registerBuiltInItemMatchers();
        registerBuiltInPotionMatchers();
        registerBuiltInBlockMatchers();
        registerBuiltInEntityMatchers();
        registerBuiltInPluginIcons();
        registerBuiltInTasks();

        loadEconomyProviders();

        options.registerDatabase(
                taskProcessDatabase = new TaskProcessDatabase(this)
        );
    }

    @Override
    protected void afterEnable() {
        if (PAPI.isEnabled()) {
            new Placeholders(this).register();
        }
        info("SweetTask 加载完毕");
        if (BuildConstants.IS_DEVELOPMENT_BUILD) {
            warn("你正在使用开发版本的 SweetTask，遇到漏洞请通过 Github 反馈!");
            warn("https://github.com/MrXiaoM/SweetTask/issues");
        }
    }

    @Override
    protected void beforeReloadConfig(FileConfiguration config) {
        if (!BuildConstants.IS_DEVELOPMENT_BUILD) {
            DEBUG = config.getBoolean("debug", false);
            if (DEBUG) {
                info("调试模式已开启");
            }
        }
    }

    private void registerBuiltInTasks() {
        TaskBreakBlock.register();
        TaskBreed.register();
        TaskPlaceBlock.register();
        TaskConsume.register();
        TaskCrafting.register();
        TaskFishing.register();
        TaskShear.register();
        TaskSubmitItem.register();
        TaskTame.register();
        TaskKill.register();
        TaskPlaceholder.register();
        TaskPlain.register();
        TaskCustom.register();
        TaskGainExp.register();
        TaskGainLevel.register();
        TaskDeath.register();
        TaskAttackDamage.register();
        TaskDamaged.register();
        TaskBlocking.register();
        TaskTrade.register();
        TaskItemBroken.register();
        TaskMove.register();
        TaskCook.register();
        TaskBrew.register();
        if (has("CustomFishing")) {
            TaskCustomFishing.register();
        }
    }

    private void registerBuiltInItemMatchers() {
        itemMatchers.register(AnyItemMatcher.PROVIDER);
        itemMatchers.register(VanillaItemMatcher.PROVIDER);

        if (has("CraftEngine")) {
            itemMatchers.register(CraftEngineItemMatcher.PROVIDER);
        }
        if (has("ItemsAdder")) {
            itemMatchers.register(ItemsAdderItemMatcher.PROVIDER);
        }
        if (has("MMOItems")) {
            itemMatchers.register(MMOItemsItemMatcher.PROVIDER);
        }
        if (has("MythicMobs") && mythic != null) {
            itemMatchers.register(MythicItemMatcher.PROVIDER);
        }
        if (has("NeigeItems")) {
            itemMatchers.register(NeigeItemsItemMatcher.PROVIDER);
        }
        if (has("SX-Item")) {
            itemMatchers.register(SXItemMatcher.PROVIDER);
        }
    }

    private void registerBuiltInPotionMatchers() {
        potionMatchers.register(AnyPotionMatcher.PROVIDER);
        potionMatchers.register(VanillaPotionMatcher.PROVIDER);
    }

    private void registerBuiltInBlockMatchers() {
        blockMatchers.register(AnyBlockMatcher.PROVIDER);
        blockMatchers.register(VanillaBlockMatcher.PROVIDER);
        blockMatchers.register(VanillaAgeableBlockMatcher.PROVIDER);

        if (has("CraftEngine")) {
            blockMatchers.register(CraftEngineBlockMatcher.PROVIDER);
        }
    }

    private void registerBuiltInEntityMatchers() {
        entityMatchers.register(AnyEntityMatcher.PROVIDER);
        entityMatchers.register(VanillaEntityMatcher.PROVIDER);

        if (has("MythicMobs") && mythic != null) {
            entityMatchers.register(MythicEntityMatcher.PROVIDER);
        }
    }

    private void registerBuiltInEnchantMatchers() {
        enchantMatchers.register(AnyEnchantMatcher.PROVIDER);
        enchantMatchers.register(VanillaEnchantMatcher.PROVIDER);
    }

    private void registerBuiltInPluginIcons() {
        LoadedIcon.material().register((input) -> {
            for (PluginIcon.Provider provider : pluginIcons.all()) {
                PluginIcon icon = provider.load(this, input);
                if (icon != null) {
                    return new PluginBaseMaterial(icon);
                }
            }
            return null;
        });
        pluginIcons.register(VanillaIcon.PROVIDER);
        pluginIcons.register(HeadBase64Icon.PROVIDER);
        pluginIcons.register(PluginBaseIcon.PROVIDER);

        if (has("CraftEngine")) {
            pluginIcons.register(CraftEngineIcon.PROVIDER);
        }
        if (has("ItemsAdder")) {
            pluginIcons.register(ItemsAdderIcon.PROVIDER);
        }
        if (has("MythicMobs") && mythic != null) {
            pluginIcons.register(MythicIcon.PROVIDER);
        }
        if (has("NeigeItems")) {
            pluginIcons.register(NeigeItemsIcon.PROVIDER);
        }
        if (has("SX-Item")) {
            pluginIcons.register(SXItemIcon.PROVIDER);
        }
    }

    private static boolean has(String pluginName) {
        return Bukkit.getPluginManager().isPluginEnabled(pluginName);
    }

    @SuppressWarnings("SameParameterValue")
    private static <T> T service(Class<T> type) {
        RegisteredServiceProvider<T> provider = Bukkit.getServicesManager().getRegistration(type);
        if (provider != null) {
            return provider.getProvider();
        }
        return null;
    }

    private void loadEconomyProviders() {
        economies.clear();
        if (has("Vault")) {
            Economy impl = service(Economy.class);
            economies.put("Vault", new VaultEconomy(impl));
        }
        if (has("PlayerPoints")) {
            try {
                PlayerPointsAPI impl = PlayerPoints.getInstance().getAPI();
                PlayerPointsEconomy economy = new PlayerPointsEconomy(impl);
                economies.put("PlayerPoints", economy);
                economies.put("PLAYER_POINTS", economy);
            } catch (LinkageError ignored) {
                warn("PlayerPoints 版本太老了，无法挂钩到点券经济");
                warn("建议使用: https://modrinth.com/plugin/playerpoints");
            }
        }
    }
}
