package me.aris.arishead;

import me.arcaniax.hdb.api.HeadDatabaseAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collections;

public class Nami extends JavaPlugin implements Listener, CommandExecutor {

    private HeadDatabaseAPI hdbApi;

    @Override
    public void onEnable() {
        this.hdbApi = new HeadDatabaseAPI();
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("arishead") != null) {
            getCommand("arishead").setExecutor(this);
        }
        
        Bukkit.getScheduler().runTaskLater(this, this::registerRecipe, 60L);
    }

    private ItemStack getThamBoRoHead() {
        try {
            ItemStack head = hdbApi.getItemHead("55654");
            if (head != null) {
                ItemMeta meta = head.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("§6Thịt Tham Bơ Rơ");
                    meta.setLore(Collections.singletonList("§7Hương vị đặc biệt, sức mạnh táo vàng!"));
                    head.setItemMeta(meta);
                }
                return head;
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void registerRecipe() {
        ItemStack item = getThamBoRoHead();
        if (item != null) {
            NamespacedKey key = new NamespacedKey(this, "thamboro_recipe");
            ShapelessRecipe recipe = new ShapelessRecipe(key, item);
            recipe.addIngredient(2, Material.BEEF);
            recipe.addIngredient(1, Material.APPLE);
            Bukkit.addRecipe(recipe);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            Player target = Bukkit.getPlayer(args[1]);
            if (target != null) {
                ItemStack item = getThamBoRoHead();
                if (item != null) {
                    target.getInventory().addItem(item);
                    sender.sendMessage("§a[ArisHead] Đã đưa vật phẩm cho " + target.getName());
                    return true;
                }
            }
        }
        return false;
    }

    @EventHandler
    public void onEat(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName() && 
            item.getItemMeta().getDisplayName().equals("§6Thịt Tham Bơ Rơ")) {
            Player player = event.getPlayer();
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 1));
            player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 2400, 0));
        }
    }
  }
