package com.elementalsmp.abilities;

import com.elementalsmp.ElementalSMP;
import com.elementalsmp.data.DataManager;
import com.elementalsmp.data.PlayerData;
import com.elementalsmp.elements.Element;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SmallFireball;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AbilityManager {
    private final ElementalSMP plugin;
    private final DataManager dataManager;

    public AbilityManager(ElementalSMP plugin, DataManager dataManager) { this.plugin = plugin; this.dataManager = dataManager; }

    public void cast(Player player, String id) {
        if (!player.hasPermission("elemental.use")) { player.sendMessage("§cYou do not have permission to use abilities."); return; }
        Ability ability = AbilityCatalog.byId(id);
        PlayerData data = dataManager.get(player);
        if (ability == null) { player.sendMessage("§cUnknown ability."); return; }
        if (data.getElement() == null) { player.sendMessage(plugin.message("no-element")); return; }
        if (ability.getElement() != data.getElement()) { player.sendMessage(plugin.message("wrong-element").replace("{element}", ability.getElement().getDisplayName())); return; }
        if (data.getTr() < ability.getTr()) { player.sendMessage(plugin.message("locked").replace("{tr}", String.valueOf(ability.getTr()))); return; }
        long remaining = data.getCooldowns().getOrDefault(id, 0L) - System.currentTimeMillis();
        if (remaining > 0) { player.sendMessage(plugin.message("cooldown").replace("{seconds}", String.format("%.1f", remaining / 1000.0))); return; }
        execute(player, ability);
        double seconds = plugin.getConfig().getDouble("abilities." + id + ".cooldown", Math.min(45, 5 + ability.getTr() * 2));
        data.getCooldowns().put(id, System.currentTimeMillis() + (long) (seconds * 1000));
        plugin.getProgressionManager().abilityUsed(player);
    }

    public long cooldown(PlayerData data, String id) { return Math.max(0, data.getCooldowns().getOrDefault(id, 0L) - System.currentTimeMillis()); }

    private void execute(Player p, Ability a) {
        switch (a.getId()) {
            case "flame_shot" -> projectile(p, a, Particle.FLAME, true, 1.0);
            case "fire_dash" -> dash(p, Particle.FLAME, 1.45, true);
            case "flame_wall" -> wall(p, Particle.FLAME, 5, 1.1, true);
            case "burning_ground" -> ground(p, Particle.FLAME, 5, 1.3, true);
            case "fire_chain" -> chain(p, Particle.FLAME, 4, 3.0, true);
            case "inferno_strike" -> strike(p, Particle.FLAME, 6, 2.0, true);
            case "meteor_flame" -> meteor(p, Particle.FLAME, 7, 5, true);
            case "dragon_breath" -> breath(p, Particle.FLAME, 9, true);
            case "inferno_storm" -> storm(p, Particle.FLAME, 8, 7, true);
            case "fire_apocalypse" -> apocalypse(p, Particle.FLAME, 11, true);
            case "water_shot" -> projectile(p, a, Particle.SPLASH, false, 0.9);
            case "water_dash" -> dash(p, Particle.SPLASH, 1.25, false);
            case "healing_wave" -> healWave(p, 5, 5.0);
            case "water_prison" -> control(p, Particle.BUBBLE, 4, 5, 2, 2);
            case "water_blade" -> blade(p, Particle.SPLASH, 7, 3.5, false);
            case "tsunami_strike" -> knockWave(p, Particle.SPLASH, 7, 5.5, 1.5);
            case "whirlpool" -> pull(p, Particle.BUBBLE, 7, 5, 2.0);
            case "ocean_shield" -> effect(p, PotionEffectType.RESISTANCE, 240, 1, Particle.BUBBLE);
            case "sea_storm" -> storm(p, Particle.SPLASH, 9, 9, false);
            case "ocean_apocalypse" -> apocalypse(p, Particle.SPLASH, 13, false);
            case "wind_shot" -> projectile(p, a, Particle.CLOUD, false, 1.2);
            case "air_dash" -> dash(p, Particle.CLOUD, 1.8, false);
            case "wind_push" -> knockWave(p, Particle.CLOUD, 6, 2.5, 2.8);
            case "air_blade" -> blade(p, Particle.SWEEP_ATTACK, 9, 3.0, false);
            case "wind_cage" -> control(p, Particle.CLOUD, 5, 5, 3, 3);
            case "tornado" -> lift(p, Particle.CLOUD, 6, 5, 2.0);
            case "sky_jump" -> skyJump(p);
            case "cyclone" -> pull(p, Particle.CLOUD, 8, 6, -1.5);
            case "storm_field" -> field(p, Particle.CLOUD, 10, 7, 2.2);
            case "heavens_storm" -> apocalypse(p, Particle.CLOUD, 12, false);
            case "stone_shot" -> projectile(p, a, Particle.BLOCK, false, 0.8);
            case "earth_dash" -> dash(p, Particle.BLOCK, 1.15, false);
            case "stone_wall" -> effect(p, PotionEffectType.RESISTANCE, 180, 1, Particle.BLOCK);
            case "earth_spike" -> strike(p, Particle.BLOCK, 5, 4.5, false);
            case "rock_armor" -> effect(p, PotionEffectType.RESISTANCE, 300, 2, Particle.BLOCK);
            case "ground_slam" -> knockWave(p, Particle.BLOCK, 7, 5, 1.0);
            case "earthquake" -> field(p, Particle.BLOCK, 9, 8, 0.8);
            case "mountain_fist" -> strike(p, Particle.BLOCK, 8, 9, false);
            case "titan_armor" -> titanArmor(p);
            case "earth_cataclysm" -> apocalypse(p, Particle.BLOCK, 14, false);
            case "spark_shot" -> projectile(p, a, Particle.ELECTRIC_SPARK, false, 1.1);
            case "lightning_dash" -> lightningDash(p);
            case "thunder_strike" -> thunder(p, 8, 1);
            case "chain_lightning" -> chain(p, Particle.ELECTRIC_SPARK, 5, 5.0, false);
            case "thunder_cage" -> control(p, Particle.ELECTRIC_SPARK, 5, 6, 2, 2);
            case "storm_spear" -> thunder(p, 12, 2);
            case "thunder_rain" -> rain(p, 7, 6);
            case "lightning_storm" -> storm(p, Particle.ELECTRIC_SPARK, 11, 10, false);
            case "godspeed" -> godspeed(p);
            case "thunder_apocalypse" -> lightningApocalypse(p);
        }
    }

    private double damage(Ability a, double fallback) { return plugin.getConfig().getDouble("abilities." + a.getId() + ".damage", fallback); }
    private LivingEntity target(Player p, int range) { Entity entity = p.getTargetEntity(range); return entity instanceof LivingEntity living && entity != p ? living : null; }
    private List<LivingEntity> nearby(Player p, double radius) { return p.getNearbyEntities(radius, radius, radius).stream().filter(e -> e instanceof LivingEntity && e != p).map(e -> (LivingEntity) e).sorted(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(p.getLocation()))).toList(); }
    private void particle(Player p, Particle type, Location location, int count) { if (type == Particle.BLOCK) p.getWorld().spawnParticle(type, location, count, Material.DIRT.createBlockData()); else p.getWorld().spawnParticle(type, location, count); }
    private void projectile(Player p, Ability a, Particle type, boolean ignite, double speed) { LivingEntity target = target(p, 24); Vector direction = target == null ? p.getEyeLocation().getDirection() : target.getEyeLocation().toVector().subtract(p.getEyeLocation().toVector()).normalize(); Location start = p.getEyeLocation().add(direction); p.getWorld().spawnParticle(type, start, 18); p.getWorld().playSound(p.getLocation(), Sound.ENTITY_EVOKER_CAST_SPELL, 1, 1.5f); if (target != null) { target.damage(damage(a, 4), p); if (ignite) target.setFireTicks(80); target.setVelocity(direction.multiply(speed)); } }
    private void dash(Player p, Particle type, double multiplier, boolean ignite) { Vector direction = p.getLocation().getDirection().normalize().multiply(multiplier); direction.setY(Math.max(0.25, direction.getY() + 0.25)); p.setVelocity(direction); for (int i = 0; i < 8; i++) particle(p, type, p.getLocation().add(0, 0.3, 0), 8); if (ignite) p.setFireTicks(30); }
    private void wall(Player p, Particle type, double radius, double fallback, boolean ignite) { for (LivingEntity entity : nearby(p, radius)) { if (entity.getLocation().distance(p.getLocation()) < radius && entity.getLocation().getDirection().dot(p.getLocation().getDirection()) > -0.2) { entity.damage(fallback, p); if (ignite) entity.setFireTicks(100); } particle(p, type, entity.getLocation().add(0, 1, 0), 14); } }
    private void ground(Player p, Particle type, double radius, double fallback, boolean ignite) { for (LivingEntity entity : nearby(p, radius)) { entity.damage(fallback, p); if (ignite) entity.setFireTicks(120); particle(p, type, entity.getLocation(), 20); } p.getWorld().playSound(p.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.5f); }
    private void chain(Player p, Particle type, int count, double fallback, boolean ignite) { int used = 0; for (LivingEntity entity : nearby(p, 10)) { if (used++ >= count) break; entity.damage(fallback, p); if (ignite) entity.setFireTicks(80); particle(p, type, entity.getLocation().add(0, 1, 0), 25); } }
    private void strike(Player p, Particle type, double radius, double fallback, boolean ignite) { LivingEntity target = target(p, 20); Location point = target == null ? p.getLocation().add(p.getLocation().getDirection().multiply(5)) : target.getLocation(); for (LivingEntity entity : point.getNearbyLivingEntities(radius / 3, radius / 3, radius / 3)) { if (entity != p) { entity.damage(fallback, p); if (ignite) entity.setFireTicks(120); } } particle(p, type, point, 50); }
    private void meteor(Player p, Particle type, double fallback, double radius, boolean ignite) { Location point = p.getLocation().add(p.getLocation().getDirection().multiply(10)); for (int i = 0; i < 8; i++) particle(p, type, point.clone().add(0, i, 0), 20); for (LivingEntity entity : point.getNearbyLivingEntities(radius, radius, radius)) { if (entity != p) { entity.damage(fallback, p); if (ignite) entity.setFireTicks(160); } } }
    private void breath(Player p, Particle type, double fallback, boolean ignite) { Vector d = p.getLocation().getDirection(); for (int i = 1; i <= 9; i++) { Location point = p.getEyeLocation().add(d.clone().multiply(i)); particle(p, type, point, 18); for (LivingEntity entity : point.getNearbyLivingEntities(1.3, 1.3, 1.3)) if (entity != p) { entity.damage(fallback / 3, p); if (ignite) entity.setFireTicks(80); } } }
    private void storm(Player p, Particle type, double radius, double fallback, boolean ignite) { for (int i = 0; i < 4; i++) { double angle = i * Math.PI / 2; Location point = p.getLocation().add(Math.cos(angle) * radius / 2, 1, Math.sin(angle) * radius / 2); particle(p, type, point, 35); for (LivingEntity entity : point.getNearbyLivingEntities(2, 2, 2)) { if (entity != p) { entity.damage(fallback / 2, p); if (ignite) entity.setFireTicks(100); } } } }
    private void apocalypse(Player p, Particle type, double radius, boolean ignite) { ground(p, type, radius, radius / 1.8, ignite); p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.8f, 1.2f); }
    private void healWave(Player p, double radius, double amount) { for (LivingEntity entity : p.getLocation().getNearbyLivingEntities(radius, radius, radius)) { if (entity instanceof Player ally) ally.setHealth(Math.min(ally.getMaxHealth(), ally.getHealth() + amount)); particle(p, Particle.HEART, entity.getLocation().add(0, 1, 0), 8); } }
    private void control(Player p, Particle type, double radius, double fallback, int seconds, int amplifier) { for (LivingEntity entity : nearby(p, radius)) { entity.damage(fallback, p); entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, seconds * 20, amplifier)); particle(p, type, entity.getLocation().add(0, 1, 0), 24); } }
    private void blade(Player p, Particle type, double range, double fallback, boolean ignite) { Vector d = p.getLocation().getDirection(); for (int i = 1; i <= range; i++) { Location point = p.getEyeLocation().add(d.clone().multiply(i)); particle(p, type, point, 12); for (LivingEntity entity : point.getNearbyLivingEntities(1, 1, 1)) if (entity != p) { entity.damage(fallback, p); if (ignite) entity.setFireTicks(60); } } }
    private void knockWave(Player p, Particle type, double radius, double fallback, double force) { for (LivingEntity entity : nearby(p, radius)) { Vector v = entity.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(force); v.setY(Math.max(0.35, force / 2)); entity.setVelocity(v); entity.damage(fallback, p); particle(p, type, entity.getLocation(), 18); } }
    private void pull(Player p, Particle type, double radius, double fallback, double force) { for (LivingEntity entity : nearby(p, radius)) { Vector v = p.getLocation().toVector().subtract(entity.getLocation().toVector()).normalize().multiply(force); v.setY(0.2); entity.setVelocity(v); entity.damage(fallback, p); particle(p, type, entity.getLocation(), 18); } }
    private void lift(Player p, Particle type, double radius, double fallback, double force) { for (LivingEntity entity : nearby(p, radius)) { Vector v = entity.getVelocity(); v.setY(force); entity.setVelocity(v); entity.damage(fallback, p); particle(p, type, entity.getLocation(), 20); } }
    private void effect(Player p, PotionEffectType type, int duration, int amplifier, Particle particle) { p.addPotionEffect(new PotionEffect(type, duration, amplifier)); particle(p, particle, p.getLocation().add(0, 1, 0), 35); }
    private void field(Player p, Particle type, double radius, double fallback, double force) { for (int i = 0; i < 16; i++) { double angle = i * Math.PI / 8; Location point = p.getLocation().add(Math.cos(angle) * radius / 2, 0.2, Math.sin(angle) * radius / 2); particle(p, type, point, 12); } for (LivingEntity entity : nearby(p, radius)) { entity.damage(fallback, p); Vector v = entity.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(force); v.setY(Math.max(0, force / 3)); entity.setVelocity(v); } }
    private void skyJump(Player p) { p.setVelocity(new Vector(0, 2.0, 0)); p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 160, 1)); particle(p, Particle.CLOUD, p.getLocation(), 60); }
    private void titanArmor(Player p) { effect(p, PotionEffectType.RESISTANCE, 400, 3, Particle.BLOCK); p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 400, 2)); }
    private void lightningDash(Player p) { Location target = p.getLocation().add(p.getLocation().getDirection().normalize().multiply(8)); p.getWorld().strikeLightningEffect(target); p.teleport(target); particle(p, Particle.ELECTRIC_SPARK, target, 50); }
    private void thunder(Player p, double fallback, int power) { LivingEntity target = target(p, 30); Location point = target == null ? p.getLocation().add(p.getLocation().getDirection().multiply(8)) : target.getLocation(); p.getWorld().strikeLightningEffect(point); if (target != null) target.damage(fallback, p); particle(p, Particle.ELECTRIC_SPARK, point, 45); }
    private void rain(Player p, double radius, double fallback) { List<LivingEntity> targets = nearby(p, radius); for (int i = 0; i < Math.min(7, targets.size()); i++) { LivingEntity target = targets.get(i); p.getWorld().strikeLightningEffect(target.getLocation()); target.damage(fallback, p); } }
    private void godspeed(Player p) { p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 300, 3)); p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 300, 2)); particle(p, Particle.ELECTRIC_SPARK, p.getLocation(), 70); }
    private void lightningApocalypse(Player p) { for (LivingEntity entity : nearby(p, 14)) { p.getWorld().strikeLightningEffect(entity.getLocation()); entity.damage(14, p); } particle(p, Particle.ELECTRIC_SPARK, p.getLocation(), 120); }
}