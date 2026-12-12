package com.serilum.moveminecarts.config;

import com.serilum.collective.config.DuskConfig;
import com.serilum.moveminecarts.util.Reference;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ConfigHandler extends DuskConfig {
	public static HashMap<String, List<String>> configMetaData = new HashMap<>();

	@Entry public static boolean onlyCarryStorageMinecartsWithEmptyHand = true;
	@Entry public static boolean carriedMinecartFollowsLookPitch = true;

	public static void initConfig() {
		configMetaData.put("onlyCarryStorageMinecartsWithEmptyHand", Arrays.asList(
			"Whether minecarts with storage, like chest and hopper minecarts, are only picked up with an empty hand. With an item in hand, crouch-clicking opens the storage."
		));
		configMetaData.put("carriedMinecartFollowsLookPitch", Arrays.asList(
			"Whether the carried minecart moves up and down with where the player looks, instead of staying at eye height."
		));

		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}
