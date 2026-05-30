package me.longka.neltraproop;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class NeltraProOp extends JavaPlugin {

    private static NeltraProOp instance;
    private OpManager opManager;
    private LoginManager loginManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        opManager    = new OpManager(this);
        loginManager = new LoginManager(this);

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        getLogger().info("=================================");
        getLogger().info(" NeltraProOp v1.0.0 enabled!");
        getLogger().info(" AntiOp + OP Password Protection");
        getLogger().info(" Dev For LongKa");
        getLogger().info("=================================");
    }

    @Override
    public void onDisable() {
        loginManager.cancelAll();
        getLogger().info("NeltraProOp disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase();

        switch (name) {

            case "neltraproop": {
                if (!sender.isOp() && !sender.hasPermission("neltraproop.admin")) {
                    sender.sendMessage("§cBạn không có quyền dùng lệnh này!");
                    return true;
                }
                if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                    reloadConfig();
                    opManager.load();
                    sender.sendMessage("§a[NeltraProOp] §fĐã reload config!");
                    sender.sendMessage("§7Dev For LongKa");
                    return true;
                }
                if (args.length > 0 && args[0].equalsIgnoreCase("info")) {
                    sender.sendMessage("§6[NeltraProOp] §fAntiOp + OP Password | Folia 1.21.1");
                    sender.sendMessage("§7Dev For LongKa");
                    return true;
                }
                sender.sendMessage("§6[NeltraProOp] §fUsage: /neltraproop <reload|info>");
                return true;
            }

            case "pas": {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("§c[NeltraProOp] Chỉ dùng trong game!");
                    return true;
                }
                if (!p.isOp()) {
                    p.sendMessage("§c[NeltraProOp] Bạn không phải OP.");
                    return true;
                }
                if (!opManager.isAllowed(p.getName())) {
                    p.sendMessage("§c[NeltraProOp] Bạn không có trong danh sách!");
                    return true;
                }
                if (loginManager.isAuthenticated(p.getUniqueId())) {
                    p.sendMessage("§a[NeltraProOp] Bạn đã xác thực rồi!");
                    return true;
                }
                if (args.length < 1) {
                    p.sendMessage("§c[NeltraProOp] Dùng: §f/pas <mật khẩu>");
                    return true;
                }
                if (args[0].equals(opManager.getPassword(p.getName()))) {
                    loginManager.authenticate(p.getUniqueId());
                    p.sendMessage("§a[NeltraProOp] §fXác thực §athành công§f! Chào §e" + p.getName() + "§f.");
                } else {
                    p.sendMessage("§c[NeltraProOp] §fMật khẩu §csai§f! Thử lại.");
                }
                return true;
            }

            case "login":
            case "register": {
                if (!(sender instanceof Player p)) return true;
                if (p.isOp() && opManager.isAllowed(p.getName())
                        && !loginManager.isAuthenticated(p.getUniqueId())) {
                    p.sendMessage("§6[NeltraProOp] §fOP phải dùng §a/pas §e<mật khẩu>§f.");
                }
                return true;
            }
        }
        return false;
    }

    public static NeltraProOp getInstance() { return instance; }
    public OpManager getOpManager()         { return opManager; }
    public LoginManager getLoginManager()   { return loginManager; }
}
