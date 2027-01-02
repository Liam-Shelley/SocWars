package com.soc.util;

import com.soc.SocWars;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public interface ModDamageTypes {
    RegistryKey<DamageType> LIFETHIEF = register("lifethief");
    RegistryKey<DamageType> NETHERWRONG_SWORD = register("netherwrong_sword");
    RegistryKey<DamageType> GALLIUM = register("gallium");
    RegistryKey<DamageType> CATASTROPHE_BOW = register("catastrophe_bow");
    RegistryKey<DamageType> CATASTROPHE_BOW_BACKFIRE = register("catastrophe_bow_backfire");
    RegistryKey<DamageType> EXPON = register("expon");
    RegistryKey<DamageType> FULL_METAL_SWORD = register("full_metal_sword");
    RegistryKey<DamageType> SPHERE_EXPLOSION = register("sphere_explosion");
    RegistryKey<DamageType> HOLY_HAND_GRENADE = register("holy_hand_grenade");
    RegistryKey<DamageType> GLASS_ARMOUR = register("glass_armour");
    RegistryKey<DamageType> SNIPER_RIFLE = register("sniper_rifle");
    RegistryKey<DamageType> DEATH_NOTE = register("death_note");
    RegistryKey<DamageType> ONE_HIT_WONDER = register("one_hit_wonder");
    RegistryKey<DamageType> UNSWORD = register("unsword");
    RegistryKey<DamageType> DECOY = register("decoy");
    RegistryKey<DamageType> CALTROP = register("caltrop");
    RegistryKey<DamageType> BURNING_CALTROP = register("burning_caltrop");
    RegistryKey<DamageType> RED_SHELL = register("red_shell");
    RegistryKey<DamageType> BLUE_SHELL = register("blue_shell");
    RegistryKey<DamageType> CACTUS_ARMOUR = register("cactus_armour");
    RegistryKey<DamageType> NUCLEAR_BOMB = register("nuclear_bomb");

    static RegistryKey<DamageType> register(String id) {
        return RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(SocWars.MOD_ID, id));
    }
}

