package com.soc.util;

import com.soc.SocWars;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public interface ModDamageTypeTags {
	TagKey<DamageType> CALTROPS = fromString("caltrops");
	TagKey<DamageType> SHOW_PLAYER_ATTACKER = fromString("show_player_attacker");
	
	private static TagKey<DamageType> fromString(String id) {
		return TagKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(SocWars.MOD_ID, id));
	}

	static void initialise() {}
}
